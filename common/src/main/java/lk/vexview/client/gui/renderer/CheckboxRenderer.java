package lk.vexview.client.gui.renderer;

import lk.vexview.client.resource.TextureManager;
import lk.vexview.core.component.CheckboxComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class CheckboxRenderer {
    private CheckboxRenderer() {
    }

    public static void render(GuiGraphics graphics, CheckboxComponent box, int mouseX, int mouseY) {
        int x = box.getX();
        int y = box.getY();
        int width = box.getWidth() > 0 ? box.getWidth() : 14;
        int height = box.getHeight() > 0 ? box.getHeight() : 14;
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        String image = box.isChecked() ? box.getCheckedUrl() : box.getUncheckedUrl();
        boolean drawn = false;
        if (image != null && !image.isEmpty()) {
            ResourceLocation texture = TextureManager.getTexture(image);
            if (texture != null) {
                graphics.blit(texture, x, y, 0.0f, 0.0f, width, height, width, height);
                drawn = true;
            }
        }
        if (!drawn) {
            graphics.fill(x, y, x + width, y + height, -16777216);
            graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, hovered ? -12303292 : -14540254);
            if (box.isChecked()) {
                graphics.drawString(Minecraft.getInstance().font, Component.literal("√"), x + 2, y + 1, -16711936);
            }
        }
        if (box.getText() != null && !box.getText().isEmpty()) {
            GradientText.draw(graphics, Minecraft.getInstance().font, box.getText(), x + width + 4,
                    y + (height - 8) / 2, -1);
        }
    }
}
