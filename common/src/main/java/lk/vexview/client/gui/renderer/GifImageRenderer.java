package lk.vexview.client.gui.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lk.vexview.client.resource.GifDecoder;
import lk.vexview.client.resource.TextureManager;
import lk.vexview.core.component.image.GifImageComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

public final class GifImageRenderer {
    private static final Map<String, Entry> FRAMES = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Entry> eldest) {
            if (size() <= 50) {
                return false;
            }
            release(eldest.getValue());
            return true;
        }
    };
    private static final Map<String, CompletableFuture<Entry>> PENDING = new ConcurrentHashMap<>();
    private static final AtomicLong COUNTER = new AtomicLong();

    private static final Map<String, Long> retryAfter = new LinkedHashMap<>() {
        protected boolean removeEldestEntry(Map.Entry<String, Long> entry) { return size() > 128; }
    };

    private GifImageRenderer() {
    }

    public static void render(GuiGraphics graphics, GifImageComponent gif) {
        String url = gif.getData();
        if (url == null || url.isEmpty()) {
            placeholder(graphics, gif, -14531550);
            return;
        }
        Entry entry = FRAMES.get(url);
        if (entry == null) {
            Long retry = retryAfter.get(url);
            if (!PENDING.containsKey(url) && (retry == null || System.nanoTime() - retry >= 0)) {
                var task = CompletableFuture.completedFuture(url).thenCompose(TextureManager::fetchBytes)
                        .thenApplyAsync(GifImageRenderer::decode);
                PENDING.put(url, task);
                task.whenComplete((decoded, error) -> Minecraft.getInstance().execute(() -> {
                    if (!PENDING.remove(url, task)) {
                        if (decoded != null) release(decoded);
                        return;
                    }
                    if (error != null || decoded == null) {
                        if (retryAfter.put(url, System.nanoTime() + 10_000_000_000L) == null && lk.vexview.VexConfig.debug) {
                            com.mojang.logging.LogUtils.getLogger().warn("VexView-Remake GIF unavailable: {}",
                                    url.startsWith("[local]") ? url : "remote GIF");
                        }
                        return;
                    }
                    retryAfter.remove(url);
                    FRAMES.put(url, decoded);
                }));
            }
            placeholder(graphics, gif, -14531550);
            return;
        }
        long elapsed = Math.max(0L, net.minecraft.Util.getMillis() - entry.startMs);
        long cycle = gif.getDelay() > 0 ? (long) gif.getDelay() * entry.frames.length : entry.duration;
        long position = elapsed % cycle;
        int frame = 0;
        while (frame < entry.frames.length - 1) {
            int delay = gif.getDelay() > 0 ? gif.getDelay() : entry.delays[frame];
            if (position < delay) break;
            position -= delay;
            frame++;
        }
        NativeImage nativeImage = entry.frames[frame];
        if (nativeImage == null) {
            placeholder(graphics, gif, -14531550);
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath("vexview", entry.id + "_" + frame);
        if (!entry.registered[frame]) {
            NativeImage copy = new NativeImage(nativeImage.getWidth(), nativeImage.getHeight(), false);
            copy.copyFrom(nativeImage);
            minecraft.getTextureManager().register(location, new DynamicTexture(copy));
            entry.registered[frame] = true;
        }
        int width = gif.getWidth() > 0 ? gif.getWidth() : entry.width;
        int height = gif.getHeight() > 0 ? gif.getHeight() : entry.height;
        graphics.blit(location, gif.getX(), gif.getY(), 0.0f, 0.0f, width, height, width, height);
    }

    private static Entry decode(byte[] bytes) {
        NativeImage[] frames = null;
        try {
            if (bytes == null || bytes.length == 0) {
                return null;
            }
            GifDecoder decoder = new GifDecoder();
            int status = decoder.read(new ByteArrayInputStream(bytes));
            if (status != 0) {
                return null;
            }
            int count = decoder.frameCount();
            if (count == 0) {
                return null;
            }
            TextureManager.checkGifFrames(count);
            frames = new NativeImage[count];
            int[] delays = new int[count];
            int width = 0;
            int height = 0;
            for (int i = 0; i < count; i++) {
                BufferedImage buffered = decoder.frame(i);
                if (buffered == null) throw new IllegalArgumentException("Missing GIF frame");
                width = buffered.getWidth();
                height = buffered.getHeight();
                TextureManager.checkSize(width, height);
                NativeImage nativeImage = new NativeImage(width, height, false);
                frames[i] = nativeImage;
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int rgb = buffered.getRGB(x, y);
                        rgb = (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF | rgb & 0xFF000000;
                        nativeImage.setPixelRGBA(x, y, rgb);
                    }
                }
                delays[i] = Math.max(decoder.delay(i), 50);
            }
            return new Entry(frames, delays, width, height);
        } catch (Exception e) {
            if (frames != null) {
                for (NativeImage frame : frames) if (frame != null) frame.close();
            }
            return null;
        }
    }

    public static void clear() {
        retryAfter.clear();
        PENDING.clear();
        Runnable runnable = () -> {
            for (Entry entry : FRAMES.values()) {
                release(entry);
            }
            FRAMES.clear();
        };
        if (RenderSystem.isOnRenderThreadOrInit()) {
            runnable.run();
        } else {
            Minecraft.getInstance().execute(runnable);
        }
    }

    private static void release(Entry entry) {
        Minecraft minecraft = Minecraft.getInstance();
        for (int i = 0; i < entry.frames.length; i++) {
            if (entry.registered[i]) minecraft.getTextureManager().release(ResourceLocation.fromNamespaceAndPath("vexview", entry.id + "_" + i));
            NativeImage nativeImage = entry.frames[i];
            if (nativeImage != null) {
                nativeImage.close();
            }
        }
    }

    private static void placeholder(GuiGraphics graphics, GifImageComponent gif, int color) {
        graphics.fill(gif.getX(), gif.getY(), gif.getX() + gif.getWidth(), gif.getY() + gif.getHeight(), color);
    }

    private static final class Entry {
        final NativeImage[] frames;
        final int[] delays;
        final int width;
        final int height;
        final String id;
        final boolean[] registered;
        final long duration;
        final long startMs;

        Entry(NativeImage[] frames, int[] delays, int width, int height) {
            this.frames = frames;
            this.delays = delays;
            this.width = width;
            this.height = height;
            this.id = "gif/" + COUNTER.incrementAndGet();
            this.registered = new boolean[frames.length];
            this.duration = java.util.Arrays.stream(delays).asLongStream().sum();
            this.startMs = net.minecraft.Util.getMillis();
        }
    }
}
