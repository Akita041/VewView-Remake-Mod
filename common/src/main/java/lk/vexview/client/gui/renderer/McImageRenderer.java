package lk.vexview.client.gui.renderer;

import lk.vexview.core.component.image.McImageComponent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class McImageRenderer {
    private McImageRenderer() {
    }

    public static void render(GuiGraphics graphics, McImageComponent image) {
        int x = image.getX();
        int y = image.getY();
        int width = image.getWidth() > 0 ? image.getWidth() : 16;
        int height = image.getHeight() > 0 ? image.getHeight() : 16;
        try {
            ResourceLocation texture = ResourceLocation.tryParse(image.getLocation());
            if (texture != null) {
                int imageWidth = image.getImageWidth() > 0 ? image.getImageWidth() : width;
                int imageHeight = image.getImageHeight() > 0 ? image.getImageHeight() : height;
                int cropWidth = image.getCropWidth() > 0 ? image.getCropWidth() : width;
                int cropHeight = image.getCropHeight() > 0 ? image.getCropHeight() : height;
                graphics.blit(texture, x, y, width, height, (float) image.getU(), (float) image.getV(),
                        cropWidth, cropHeight, imageWidth, imageHeight);
                return;
            }
        } catch (Exception ignored) {
        }
        graphics.fill(x, y, x + width, y + height, -7846912);
    }
}
