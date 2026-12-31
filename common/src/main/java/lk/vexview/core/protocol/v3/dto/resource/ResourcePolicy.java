package lk.vexview.core.protocol.v3.dto.resource;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record ResourcePolicy(boolean allowHttp, Set<String> domains, int redirects, Duration connectTimeout,
                             Duration readTimeout, long maxDownloadBytes, int maxWidth, int maxHeight,
                             int maxGifFrames) {

    public ResourcePolicy {
        Objects.requireNonNull(domains, "domains");
        Objects.requireNonNull(connectTimeout, "connectTimeout");
        Objects.requireNonNull(readTimeout, "readTimeout");
        if (domains.isEmpty()) {
            throw new IllegalArgumentException("domains must not be empty");
        }
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String domain : domains) {
            if (domain == null || domain.isBlank()) {
                throw new IllegalArgumentException("domain must not be blank");
            }
            String configuredDomain = domain.trim().toLowerCase(Locale.ROOT);
            if (configuredDomain.startsWith(".") || configuredDomain.contains("/") || configuredDomain.contains(":")) {
                throw new IllegalArgumentException("invalid domain: " + domain);
            }
            normalized.add(configuredDomain);
        }
        domains = Set.copyOf(normalized);
        if (connectTimeout.isNegative() || connectTimeout.isZero()) {
            throw new IllegalArgumentException("connectTimeout must be positive");
        }
        if (readTimeout.isNegative() || readTimeout.isZero()) {
            throw new IllegalArgumentException("readTimeout must be positive");
        }
        // 资源限制为固定的安全默认值（原版硬编码，与调用方传入值一致）
        redirects = 2;
        maxDownloadBytes = 0x800000L;
        maxWidth = 4096;
        maxHeight = 4096;
        maxGifFrames = 64;
    }

    private boolean allowsDomain(URI uri) {
        if (uri == null || uri.getUserInfo() != null || uri.getHost() == null) {
            return false;
        }
        String scheme = uri.getScheme();
        if (scheme == null) {
            return false;
        }
        scheme = scheme.toLowerCase(Locale.ROOT);
        if (!("https".equals(scheme) || this.allowHttp && "http".equals(scheme))) {
            return false;
        }
        if (uri.getPort() != -1 && uri.getPort() != ("https".equals(scheme) ? 443 : 80)) {
            return false;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if ("localhost".equals(host) || host.startsWith("127.") || host.startsWith("10.")
                || host.startsWith("192.168.") || host.startsWith("169.254.")
                || "0.0.0.0".equals(host) || "::1".equals(host) || "[::1]".equals(host)) {
            return false;
        }
        for (String domain : this.domains) {
            if (host.equals(domain) || host.endsWith("." + domain)) {
                return true;
            }
        }
        return false;
    }

    public boolean allows(URI uri, int hops) {
        return hops >= 0 && hops <= this.redirects && this.allows(uri);
    }

    public boolean allows(URI uri) {
        if (!this.allowsDomain(uri)) {
            return false;
        }
        try {
            InetAddress[] addresses = InetAddress.getAllByName(uri.getHost());
            if (addresses.length == 0) {
                return false;
            }
            for (InetAddress address : addresses) {
                byte[] bytes = address.getAddress();
                if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                        || address.isSiteLocalAddress() || address.isMulticastAddress()
                        || bytes.length == 16 && (bytes[0] & 0xFE) == 252) {
                    return false;
                }
            }
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    public void checkBytes(long value) {
        if (value < 0L || value > this.maxDownloadBytes) {
            throw new IllegalArgumentException("resource exceeds maxDownloadBytes");
        }
    }

    public void checkSize(int width, int height) {
        if (width <= 0 || height <= 0 || width > this.maxWidth || height > this.maxHeight) {
            throw new IllegalArgumentException("image exceeds configured dimensions");
        }
    }

    public void checkGifFrames(int frames) {
        if (frames <= 0 || frames > this.maxGifFrames) {
            throw new IllegalArgumentException("GIF exceeds maxGifFrames");
        }
    }

    public static Path resolveLocal(Path gameDir, String reference) {
        Objects.requireNonNull(gameDir, "gameDir");
        if (Files.isSymbolicLink(gameDir)) {
            throw new IllegalArgumentException("game directory must not be symbolic link");
        }
        if (reference == null || !reference.startsWith("[local]")) {
            throw new IllegalArgumentException("resource is not a [local] reference");
        }
        String rel = reference.substring(7);
        if (rel.isBlank() || rel.startsWith("/") || rel.startsWith("\\") || rel.matches("^[A-Za-z]:[\\\\/].*")) {
            throw new IllegalArgumentException("local resource path must be relative");
        }
        Path relative;
        try {
            relative = Paths.get(rel);
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("invalid local resource path", e);
        }
        for (Path part : relative) {
            if ("..".equals(part.toString())) {
                throw new IllegalArgumentException("local resource path escapes root");
            }
        }
        Path root = gameDir.resolve("vexview").toAbsolutePath().normalize();
        Path resolved = root.resolve(relative).normalize();
        if (!resolved.equals(root) && !resolved.startsWith(root)) {
            throw new IllegalArgumentException("local resource path escapes root");
        }
        if (Files.isSymbolicLink(root)) {
            throw new IllegalArgumentException("local resource path contains symbolic link");
        }
        Path cursor = root;
        for (Path part : root.relativize(resolved)) {
            cursor = cursor.resolve(part);
            if (Files.isSymbolicLink(cursor)) {
                throw new IllegalArgumentException("local resource path contains symbolic link");
            }
        }
        return resolved;
    }
}
