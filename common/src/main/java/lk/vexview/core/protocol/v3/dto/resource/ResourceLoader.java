package lk.vexview.core.protocol.v3.dto.resource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Loads [local] and http(s) resources, caching them by weight.
 */
public final class ResourceLoader implements AutoCloseable {
    private final Path gameDir;
    private final ResourcePolicy policy;
    private final Executor executor;
    private final boolean ownsExecutor;
    private HttpClient httpClient;
    private final ResourceMetrics metrics = new ResourceMetrics();
    private final ResourceCache<String, byte[]> cache;
    private final ConcurrentHashMap<String, CompletableFuture<byte[]>> inFlight = new ConcurrentHashMap<>();
    private final AtomicReference<String> activeThread = new AtomicReference<>();
    private final AtomicBoolean closed = new AtomicBoolean();

    public ResourceLoader(Path gameDir, ResourcePolicy policy, Executor executor, boolean ownsExecutor) {
        this.gameDir = Objects.requireNonNull(gameDir, "gameDir").toAbsolutePath().normalize();
        this.policy = Objects.requireNonNull(policy, "policy");
        this.executor = Objects.requireNonNull(executor, "executor");
        this.ownsExecutor = ownsExecutor;
        this.cache = new ResourceCache<>(128, policy.maxDownloadBytes(), bytes -> {
        }, this.metrics);
    }

    public CompletableFuture<byte[]> fetch(String reference) {
        Objects.requireNonNull(reference, "reference");
        if (this.closed.get()) {
            return failed(new IllegalStateException("resource loader is closed"));
        }
        String key;
        try {
            key = key(reference);
        } catch (IllegalArgumentException e) {
            return failed(e);
        }
        Optional<byte[]> cached = this.cache.get(key);
        if (cached.isPresent()) {
            return CompletableFuture.completedFuture(cached.get().clone());
        }
        var request = this.inFlight.computeIfAbsent(key, cacheKey -> CompletableFuture.supplyAsync(() -> {
            long start = System.nanoTime();
            this.metrics.inFlight();
            this.activeThread.set(Thread.currentThread().getName());
            try {
                byte[] data = load(reference);
                this.policy.checkBytes(data.length);
                this.metrics.addBytes(data.length);
                this.metrics.decoded();
                this.cache.put(cacheKey, data.clone(), data.length);
                return data;
            } catch (IllegalArgumentException e) {
                this.metrics.rejected();
                throw new CompletionException(e);
            } catch (Exception e) {
                this.metrics.failed();
                throw new CompletionException(e);
            } finally {
                this.metrics.done(System.nanoTime() - start);
            }
        }, this.executor));
        // Install cleanup after publication, including when a fast local read already completed.
        request.whenComplete((bytes, error) -> this.inFlight.remove(key, request));
        return request;
    }

    private String key(String reference) {
        if (reference.startsWith("[local]")) {
            return "local:" + reference; // Validate the path on the I/O worker before opening it.
        }
        try {
            URI uri = URI.create(reference);
            if (uri.getUserInfo() != null) {
                return "remote:" + uri.normalize().toASCIIString();
            }
            String scheme = uri.getScheme() == null ? null : uri.getScheme().toLowerCase(Locale.ROOT);
            String host = uri.getHost() == null ? null : uri.getHost().toLowerCase(Locale.ROOT);
            if (scheme == null || host == null) {
                return "remote:" + uri.normalize().toASCIIString();
            }
            int port = uri.getPort();
            if ("https".equals(scheme) && port == 443 || "http".equals(scheme) && port == 80) {
                port = -1;
            }
            return "remote:" + new URI(scheme, null, host, port, uri.getPath(), uri.getQuery(), null).normalize().toASCIIString();
        } catch (Exception e) {
            throw new IllegalArgumentException("invalid resource reference", e);
        }
    }

    @Override
    public void close() {
        if (!this.closed.compareAndSet(false, true)) {
            return;
        }
        this.inFlight.values().forEach(future -> future.cancel(true));
        this.inFlight.clear();
        this.cache.clear();
        if (this.ownsExecutor && this.executor instanceof ExecutorService service) {
            service.shutdownNow();
        }
    }

    // TLS initialization is expensive and local textures never need an HTTP client.
    private synchronized HttpClient client() {
        if (closed.get()) throw new IllegalStateException("resource loader is closed");
        if (httpClient == null) {
            httpClient = HttpClient.newBuilder().connectTimeout(policy.connectTimeout())
                    .followRedirects(HttpClient.Redirect.NEVER).build();
        }
        return httpClient;
    }

    private byte[] load(String reference) throws Exception {
        if (reference.startsWith("[local]")) {
            Path path = ResourcePolicy.resolveLocal(this.gameDir, reference);
            try (InputStream in = Files.newInputStream(path)) {
                return readAll(in);
            }
        }
        URI uri = URI.create(reference);
        if (!this.policy.allows(uri)) {
            throw new IllegalArgumentException("remote resource rejected by policy");
        }
        int hops = 0;
        while (true) {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(this.policy.readTimeout())
                .header("User-Agent", "VexView-Remake/1.0.1")
                    .GET().build();
            HttpResponse<InputStream> response = client().send(request, HttpResponse.BodyHandlers.ofInputStream());
            InputStream body = response.body();
            try {
                int status = response.statusCode();
                if (status >= 300 && status < 400) {
                    String location = response.headers().firstValue("Location")
                            .orElseThrow(() -> new IOException("redirect without Location"));
                    URI next = uri.resolve(location);
                    if (!this.policy.allows(next, hops + 1) || !this.policy.allows(next)) {
                        throw new IllegalArgumentException("redirect rejected by policy");
                    }
                    uri = next;
                } else {
                    if (status < 200 || status >= 300) {
                        throw new IOException("resource HTTP status " + status);
                    }
                    long contentLength = response.headers().firstValueAsLong("Content-Length").orElse(-1L);
                    if (contentLength >= 0L) {
                        this.policy.checkBytes(contentLength);
                    }
                    return readAll(body);
                }
            } finally {
                body.close();
            }
            hops++;
        }
    }

    private byte[] readAll(InputStream in) throws IOException {
        int max = Math.toIntExact(Math.min(this.policy.maxDownloadBytes(), 0x7FFFFFFEL));
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.min(max, 8192));
        byte[] buf = new byte[8192];
        int total = 0;
        int bytesRead;
        while ((bytesRead = in.read(buf)) != -1) {
            if (bytesRead > max - total) {
                throw new IllegalArgumentException("resource exceeds maxDownloadBytes");
            }
            out.write(buf, 0, bytesRead);
            total += bytesRead;
        }
        return out.toByteArray();
    }

    private static <T> CompletableFuture<T> failed(Throwable error) {
        CompletableFuture<T> future = new CompletableFuture<>();
        future.completeExceptionally(error);
        return future;
    }
}
