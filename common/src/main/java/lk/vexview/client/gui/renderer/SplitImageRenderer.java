package lk.vexview.client.gui.renderer;

import lk.vexview.client.resource.TextureManager;
import lk.vexview.core.component.misc.SplitImageComponent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class SplitImageRenderer {
    private SplitImageRenderer() {
    }

    public static void render(GuiGraphics graphics, SplitImageComponent image) {
        ResourceLocation texture = TextureManager.getTexture(image.getUrl());
        if (texture == null) {
            graphics.fill(image.getX(), image.getY(), image.getX() + image.getWidth(), image.getY() + image.getHeight(), -14540254);
            return;
        }
        int x = image.getX();
        int y = image.getY();
        int width = image.getWidth();
        int height = image.getHeight();
        int left = image.getSliceLeft();
        int top = image.getSliceTop();
        int right = image.getSliceRight();
        int bottom = image.getSliceBottom();
        int sourceWidth = image.getSourceWidth() > 0 ? image.getSourceWidth() : Math.max(1, width);
        int sourceHeight = image.getSourceHeight() > 0 ? image.getSourceHeight() : Math.max(1, height);
        if (image.isCropped()) {
            left = image.getSliceRight() > 0 ? image.getSliceRight() : width;
            top = image.getSliceBottom() > 0 ? image.getSliceBottom() : height;
            graphics.blit(texture, x, y, width, height, (float) image.getSliceLeft(), (float) image.getSliceTop(), left, top, sourceWidth, sourceHeight);
            return;
        }
        graphics.blit(texture, x, y, 0.0f, 0.0f, left, top, sourceWidth, sourceHeight);
        graphics.blit(texture, x + left, y, left, 0.0f, width - left - right, top, sourceWidth, sourceHeight);
        graphics.blit(texture, x + width - right, y, sourceWidth - right, 0.0f, right, top, sourceWidth, sourceHeight);
        graphics.blit(texture, x, y + top, 0.0f, top, left, height - top - bottom, sourceWidth, sourceHeight);
        graphics.blit(texture, x + left, y + top, left, top, width - left - right, height - top - bottom, sourceWidth, sourceHeight);
        graphics.blit(texture, x + width - right, y + top, sourceWidth - right, top, right, height - top - bottom, sourceWidth, sourceHeight);
        graphics.blit(texture, x, y + height - bottom, 0.0f, sourceHeight - bottom, left, bottom, sourceWidth, sourceHeight);
        graphics.blit(texture, x + left, y + height - bottom, left, sourceHeight - bottom, width - left - right, bottom, sourceWidth, sourceHeight);
        graphics.blit(texture, x + width - right, y + height - bottom, sourceWidth - right, sourceHeight - bottom, right, bottom, sourceWidth, sourceHeight);
    }
}
