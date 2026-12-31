package lk.vexview.client.gui.renderer;

import lk.vexview.client.resource.TextureManager;
import lk.vexview.core.component.image.ImageComponent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class ImageRenderer {
    private ImageRenderer() {
    }

    public static void render(GuiGraphics graphics, ImageComponent image) {
        ResourceLocation texture = TextureManager.getTexture(image.getUrl());
        if (texture != null) {
            graphics.blit(texture, image.getX(), image.getY(), 0.0f, 0.0f, image.getWidth(), image.getHeight(), image.getWidth(), image.getHeight());
        } else {
            graphics.fill(image.getX(), image.getY(), image.getX() + image.getWidth(), image.getY() + image.getHeight(), -14540254);
        }
    }
}
