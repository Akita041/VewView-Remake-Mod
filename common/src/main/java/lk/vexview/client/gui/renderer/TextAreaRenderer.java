package lk.vexview.client.gui.renderer;

import lk.vexview.core.component.TextAreaComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class TextAreaRenderer {
    private TextAreaRenderer() {
    }

    public static void render(GuiGraphics graphics, TextAreaComponent area) {
        int x = area.getX();
        int y = area.getY();
        int width = area.getWidth() > 0 ? area.getWidth() : 200;
        int height = area.getHeight() > 0 ? area.getHeight() : 80;
        graphics.fill(x, y, x + width, y + height, color(area.getSideColor(), -16777216));
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color(area.getMainColor(), -14540254));
        String text = area.getValue() != null ? area.getValue() : area.getPlaceholder();
        if (text != null && !text.isEmpty()) {
            String[] lines = text.split("\n");
            int maxLines = area.getRows() > 0 ? area.getRows() : Math.max(1, (height - 6) / 10);
            for (int i = 0; i < lines.length && i < maxLines; i++) {
                GradientText.draw(graphics, Minecraft.getInstance().font, lines[i], x + 5, y + 3 + i * 10, -1);
            }
        }
    }

    private static int color(String value, int def) {
        if (value == null || value.isEmpty()) {
            return def;
        }
        try {
            if (value.startsWith("#")) {
                return (int) Long.parseLong(value.substring(1), 16);
            }
            if (value.startsWith("0x") || value.startsWith("0X")) {
                return (int) Long.parseLong(value.substring(2), 16);
            }
            return (int) Long.parseLong(value);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
