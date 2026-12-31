package lk.vexview.client.gui.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import javax.imageio.ImageIO;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.network.Base64ImageStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import lk.vexview.core.component.image.Base64ImageComponent;

public final class Base64ImageRenderer {
    private static final Map<String, ResourceLocation> TEXTURES = new ConcurrentHashMap<>();
    private static final AtomicLong COUNTER = new AtomicLong();

    private Base64ImageRenderer() {
    }

    public static void clear() {
        List<ResourceLocation> values = new ArrayList<>(TEXTURES.values());
        TEXTURES.clear();
        Runnable release = () -> values.forEach(location ->
                Minecraft.getInstance().getTextureManager().release(location));
        if (RenderSystem.isOnRenderThreadOrInit()) {
            release.run();
        } else {
            Minecraft.getInstance().execute(release);
        }
    }

    public static void render(GuiGraphics graphics, Base64ImageComponent image, int mouseX, int mouseY) {
        render(graphics, image, Channel.BASE64);
    }

    public static void render(GuiGraphics graphics, Base64ImageComponent image, Channel channel) {
        try {
            String data = image.getData();
            if ((data == null || data.isBlank())) {
                byte[] fragment = Base64ImageStore.get(channel, image.getId());
                if (fragment != null && fragment.length > 0) {
                    data = Base64.getEncoder().encodeToString(fragment);
                }
            }
            if (data == null || data.isEmpty()) {
                placeholder(graphics, image);
                return;
            }
            data = stripPrefix(data);
            String key = channel.name() + ":" + image.getId().length() + ":" + image.getId() + "\0" + data;
            ResourceLocation texture = resolve(key, data);
            if (texture == null) {
                placeholder(graphics, image);
                return;
            }
            graphics.blit(texture, image.getX(), image.getY(), 0.0f, 0.0f, image.getWidth(), image.getHeight(), image.getWidth(), image.getHeight());
        } catch (Exception e) {
            placeholder(graphics, image);
        }
    }

    public static void clear(Channel channel, String id) {
        String prefix = channel.name() + ":" + id.length() + ":" + id + "\0";
        List<ResourceLocation> values = new ArrayList<>();
        TEXTURES.entrySet().removeIf(entry -> {
            if (entry.getKey().startsWith(prefix)) {
                values.add(entry.getValue());
                return true;
            }
            return false;
        });
        if (!values.isEmpty()) {
            Runnable release = () -> values.forEach(location ->
                    Minecraft.getInstance().getTextureManager().release(location));
            if (RenderSystem.isOnRenderThreadOrInit()) {
                release.run();
            } else {
                Minecraft.getInstance().execute(release);
            }
        }
    }

    private static String stripPrefix(String data) {
        int idx = data.indexOf("base64,");
        if (idx >= 0) {
            return data.substring(idx + 7).trim();
        }
        return data.trim();
    }

    private static ResourceLocation resolve(String key, String base64) throws Exception {
        ResourceLocation existing = TEXTURES.get(key);
        if (existing != null) {
            return existing;
        }
        synchronized (TEXTURES) {
            existing = TEXTURES.get(key);
            if (existing != null) {
                return existing;
            }
            byte[] bytes = Base64.getDecoder().decode(base64);
            if (bytes.length == 0) {
                return null;
            }
            BufferedImage buffered = ImageIO.read(new ByteArrayInputStream(bytes));
            if (buffered == null) {
                return null;
            }
            NativeImage nativeImage = new NativeImage(buffered.getWidth(), buffered.getHeight(), false);
            for (int y = 0; y < buffered.getHeight(); y++) {
                for (int x = 0; x < buffered.getWidth(); x++) {
                    int rgb = buffered.getRGB(x, y);
                    rgb = (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF | rgb & 0xFF000000;
                    nativeImage.setPixelRGBA(x, y, rgb);
                }
            }
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath("vexview", "base64/" + COUNTER.incrementAndGet());
            Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(nativeImage));
            TEXTURES.put(key, location);
            return location;
        }
    }

    private static void placeholder(GuiGraphics graphics, Base64ImageComponent image) {
        graphics.fill(image.getX(), image.getY(), image.getX() + image.getWidth(), image.getY() + image.getHeight(), -12303224);
    }
}
