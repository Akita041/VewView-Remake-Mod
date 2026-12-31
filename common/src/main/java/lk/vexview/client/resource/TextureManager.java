package lk.vexview.client.resource;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import javax.imageio.ImageIO;
import lk.vexview.core.protocol.v3.dto.resource.ResourceCache;
import lk.vexview.core.protocol.v3.dto.resource.ResourceLoader;
import lk.vexview.core.protocol.v3.dto.resource.ResourceMetrics;
import lk.vexview.core.protocol.v3.dto.resource.ResourcePolicy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class TextureManager {
    private static final AtomicLong COUNTER = new AtomicLong();
    private static final Object LOCK = new Object();
    private static final ResourceMetrics METRICS = new ResourceMetrics();
    private static volatile ResourcePolicy policy;
    private static volatile ResourceLoader loader;
    private static volatile ExecutorService executor;
    private static ResourceCache<String, ResourceLocation> cache;
    private static final Map<String, Long> retryAfter = new java.util.LinkedHashMap<>() {
        protected boolean removeEldestEntry(Map.Entry<String, Long> entry) { return size() > 256; }
    };
    private static final Map<String, CompletableFuture<Void>> IN_FLIGHT = new HashMap<>();
    private static final Set<BufferedImage> PENDING_IMAGES = new HashSet<>();

    private TextureManager() {
    }

    public static ResourceLocation getTexture(String reference) {
        if (reference == null || reference.isBlank()) {
            return null;
        }
        if (!(reference.startsWith("[local]") || reference.startsWith("http://") || reference.startsWith("https://"))) {
            return ResourceLocation.tryParse(reference);
        }
        synchronized (LOCK) {
            ResourceLocation cached = cache.get(reference).orElse(null);
            if (cached != null) {
                return cached;
            }
            Long retry = retryAfter.get(reference);
            if (retry != null && System.nanoTime() - retry < 0) return null;
            if (!IN_FLIGHT.containsKey(reference)) {
                ResourceLoader ldr = loader();
                ResourceCache<String, ResourceLocation> textureCache = cache;
                ResourcePolicy resourcePolicy = policy;
                var task = CompletableFuture.completedFuture(reference).thenCompose(ldr::fetch)
                        .thenApplyAsync(bytes -> decode(bytes, resourcePolicy), executor)
                        .thenCompose(image -> registerTexture(reference, image, textureCache));
                IN_FLIGHT.put(reference, task);
                task.whenComplete((v, err) -> {
                    synchronized (LOCK) {
                        if (!IN_FLIGHT.remove(reference, task)) return;
                        if (err != null) {
                            METRICS.failed();
                            if (retryAfter.put(reference, System.nanoTime() + 10_000_000_000L) == null && lk.vexview.VexConfig.debug) {
                                com.mojang.logging.LogUtils.getLogger().warn("VexView-Remake texture unavailable: {}",
                                        reference.startsWith("[local]") ? reference : "remote image");
                            }
                        } else retryAfter.remove(reference);
                    }
                });
            }
        }
        return null;
    }

    public static CompletableFuture<byte[]> fetchBytes(String reference) {
        if (reference == null || reference.isBlank()) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("resource reference is required"));
        }
        return loader().fetch(reference);
    }

    public static void checkSize(int width, int height) {
        policy.checkSize(width, height);
    }

    public static void checkGifFrames(int frames) {
        policy.checkGifFrames(frames);
    }

    private static CompletableFuture<Void> registerTexture(String reference, BufferedImage image, ResourceCache<String, ResourceLocation> textureCache) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        synchronized (LOCK) {
            if (textureCache != cache) {
                image.flush();
                future.complete(null);
                return future;
            }
            PENDING_IMAGES.add(image);
            try {
                Minecraft.getInstance().execute(() -> {
                    synchronized (LOCK) {
                        try {
                            if (textureCache == cache) {
                                ResourceLocation loc = createTexture(image);
                                if (loc != null) {
                                    textureCache.put(reference, loc, 1L);
                                }
                            }
                            future.complete(null);
                        } catch (Throwable t) {
                            future.completeExceptionally(t);
                        } finally {
                            if (PENDING_IMAGES.remove(image)) {
                                image.flush();
                            }
                        }
                    }
                });
            } catch (RuntimeException e) {
                if (PENDING_IMAGES.remove(image)) {
                    image.flush();
                }
                future.completeExceptionally(e);
            }
        }
        return future;
    }

    private static BufferedImage decode(byte[] bytes, ResourcePolicy resourcePolicy) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            if (image == null) {
                throw new IllegalArgumentException("unsupported image format");
            }
            try {
                resourcePolicy.checkSize(image.getWidth(), image.getHeight());
            } catch (RuntimeException e) {
                image.flush();
                throw e;
            }
            return image;
        } catch (IOException e) {
            throw new IllegalArgumentException("image decode failed", e);
        }
    }

    public static ResourceLocation registerTexture(BufferedImage image) {
        if (image == null) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            minecraft.execute(() -> {
                ResourceLocation loc = createTexture(image);
                if (loc != null) {
                    METRICS.decoded();
                }
            });
            return null;
        }
        return createTexture(image);
    }

    private static ResourceLocation createTexture(BufferedImage image) {
        NativeImage nativeImage = new NativeImage(image.getWidth(), image.getHeight(), false);
        DynamicTexture dynamicTexture = null;
        try {
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int rgb = image.getRGB(x, y);
                    rgb = (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF | rgb & 0xFF000000;
                    nativeImage.setPixelRGBA(x, y, rgb);
                }
            }
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath("vexview", "dynamic/" + COUNTER.incrementAndGet());
            dynamicTexture = new DynamicTexture(nativeImage);
            Minecraft.getInstance().getTextureManager().register(location, dynamicTexture);
            return location;
        } catch (Error | RuntimeException e) {
            if (dynamicTexture != null) {
                dynamicTexture.close();
            } else {
                nativeImage.close();
            }
            throw e;
        }
    }

    public static void reset() {
        synchronized (LOCK) {
            ResourceCache<String, ResourceLocation> old = cache;
            cache = newCache();
            PENDING_IMAGES.forEach(BufferedImage::flush);
            PENDING_IMAGES.clear();
            old.clear();
            IN_FLIGHT.clear();
            retryAfter.clear();
            if (loader != null) {
                loader.close();
            }
            loader = null;
            if (executor != null) {
                executor.shutdownNow();
            }
            executor = null;
        }
    }

    private static ResourceLoader loader() {
        ResourceLoader currentLoader = loader;
        if (currentLoader != null) {
            return currentLoader;
        }
        synchronized (LOCK) {
            if (loader == null) {
                executor = Executors.newFixedThreadPool(2, runnable -> {
                    Thread worker = new Thread(runnable, "VexView-Remake-resource-decode");
                    worker.setDaemon(true);
                    return worker;
                });
                loader = new ResourceLoader(Minecraft.getInstance().gameDirectory.toPath(), policy, executor, true);
            }
            return loader;
        }
    }

    private static ResourceCache<String, ResourceLocation> newCache() {
        return new ResourceCache<>(256, 256L, location -> {
            if (RenderSystem.isOnRenderThreadOrInit()) {
                Minecraft.getInstance().getTextureManager().release(location);
            } else {
                Minecraft.getInstance().execute(() -> Minecraft.getInstance().getTextureManager().release(location));
            }
        }, METRICS);
    }

    static {
        String domains = System.getProperty("vexview.resource.domains", "");
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String domain : domains.split(",")) {
            String trimmed = domain.trim();
            if (!trimmed.isEmpty()) {
                set.add(trimmed);
            }
        }
        if (set.isEmpty()) {
            set.add("invalid.local");
        }
        boolean allowHttp = Boolean.getBoolean("vexview.resource.allowHttp");
        policy = new ResourcePolicy(allowHttp, set, 2, Duration.ofSeconds(3L), Duration.ofSeconds(5L),
                0x800000L, 4096, 4096, 64);
        cache = newCache();
    }
}
