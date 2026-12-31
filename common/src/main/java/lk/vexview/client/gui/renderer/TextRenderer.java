package lk.vexview.client.gui.renderer;

import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.text.TextComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class TextRenderer {
    private TextRenderer() {
    }

    public static void render(GuiGraphics graphics, TextComponent text) {
        List<String> lines = lines(text);
        if (lines.isEmpty()) {
            return;
        }
        int color = color(text.getColor());
        double scale = text.getScale();
        int x = text.getX();
        int y = text.getY();
        int sx = x;
        int sy = y;
        if (scale != 1.0) {
            graphics.pose().pushPose();
            graphics.pose().scale((float) scale, (float) scale, 1.0f);
            sx = (int) ((double) x / scale);
            sy = (int) ((double) y / scale);
        }
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null) {
                continue;
            }
            int ly = sy + i * 9;
            int lx = sx;
            String align = text.getAlign() == null ? "left" : text.getAlign().toLowerCase();
            int areaWidth = text.getWidth() > 0 ? (int) ((double) text.getWidth() / scale) : 0;
            if (areaWidth > 0 && !"left".equals(align)) {
                int lineWidth = GradientText.width(Minecraft.getInstance().font, line);
                if ("center".equals(align)) {
                    lx = sx + Math.max(0, (areaWidth - lineWidth) / 2);
                } else if ("right".equals(align)) {
                    lx = sx + Math.max(0, areaWidth - lineWidth);
                }
            }
            if (text.isShadow()) {
                String plain = GradientText.hasGradient(line)
                        ? GradientText.plain(line)
                        : net.minecraft.ChatFormatting.stripFormatting(line);
                graphics.drawString(Minecraft.getInstance().font, plain, lx + 1, ly + 1, 0x33000000);
            }
            GradientText.draw(graphics, Minecraft.getInstance().font, line, lx, ly, color);
        }
        if (scale != 1.0) {
            graphics.pose().popPose();
        }
    }

    static List<String> lines(TextComponent text) {
        if (text.getLines() != null && !text.getLines().isEmpty()) {
            return text.getLines();
        }
        if (text.getText() == null || text.getText().isEmpty()) {
            return List.of();
        }
        return List.of(text.getText().split("\\R", -1));
    }

    private static int color(String value) {
        if (value == null || value.isEmpty()) {
            return -1;
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("#")) {
            try {
                if (trimmed.length() == 7) {
                    return 0xFF000000 | Integer.parseInt(trimmed.substring(1), 16);
                }
                if (trimmed.length() == 9) {
                    return (int) Long.parseLong(trimmed.substring(1), 16);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return switch (trimmed.toLowerCase()) {
            case "black" -> -16777216;
            case "dark_blue" -> -16777046;
            case "dark_green" -> -16733696;
            case "dark_aqua" -> -16733526;
            case "dark_red" -> -5636096;
            case "dark_purple" -> -5635926;
            case "gold" -> -22016;
            case "gray" -> -5592406;
            case "dark_gray" -> -11184811;
            case "blue" -> -11184641;
            case "green" -> -11141291;
            case "aqua" -> -11141121;
            case "red" -> -43691;
            case "light_purple" -> -43521;
            case "yellow" -> -171;
            case "white" -> -1;
            default -> {
                try {
                    yield Integer.parseInt(trimmed);
                } catch (NumberFormatException e) {
                    yield -1;
                }
            }
        };
    }
}
