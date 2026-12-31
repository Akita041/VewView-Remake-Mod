package lk.vexview.client.gui.renderer;

import lk.vexview.client.gui.style.UiStyle;
import lk.vexview.core.component.TextFieldComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class TextFieldRenderer {
    private static final String MASK = "•";

    private TextFieldRenderer() {
    }

    public static void render(GuiGraphics graphics, TextFieldComponent field) {
        render(graphics, field, UiStyle.NONE);
    }

    public static void render(GuiGraphics graphics, TextFieldComponent field, UiStyle style) {
        int x = field.getX();
        int y = field.getY();
        int width = field.getWidth() > 0 ? field.getWidth() : 100;
        int height = field.getHeight() > 0 ? field.getHeight() : 20;
        boolean styled = style != null && style.modern;
        var font = Minecraft.getInstance().font;
        int padding = styled ? (style.fieldTexture ? 6 : 9) : 5;
        String placeholder = field.getPlaceholder() == null ? "" : field.getPlaceholder();
        // In the styled login UI the placeholder becomes a permanent inline label,
        // so the word "密码" no longer disappears and the input never shifts left.
        boolean inlineLabel = styled && !placeholder.isEmpty();
        String raw = field.getValue() == null ? "" : field.getValue().replace("\n", "");
        String display;
        int textColor;
        int inputOffset = padding;
        if (inlineLabel) {
            display = raw.isEmpty() ? "" : (field.isMasked() ? mask(raw) : raw);
            textColor = style.fieldText;
            inputOffset = padding + font.width(placeholder) + 10;
        } else {
            boolean empty = raw.isEmpty();
            display = empty ? placeholder : (field.isMasked() ? mask(raw) : raw);
            textColor = styled ? (empty ? style.fieldPlaceholder : style.fieldText)
                    : (empty ? -7829368 : -1);
        }
        display = fitTail(display, Math.max(0, width - inputOffset - padding));
        if (styled) {
            int border = field.isFocused() ? style.fieldFocusBorder : style.fieldBorder;
            if (style.fieldTexture) {
                UiShape.vanillaTextField(graphics, x, y, width, height, field.isFocused(), border);
            } else {
                int radius = Math.max(0, Math.min(style.fieldRadius, Math.min(width, height) / 2));
                int background = field.isFocused() ? style.fieldFocusBackground : style.fieldBackground;
                UiShape.panel(graphics, x, y, width, height, radius, border, background, false,
                        style.fieldBevel, 1);
            }
        } else {
            graphics.fill(x, y, x + width, y + height, color(field.getSideColor(), -16777216));
            graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color(field.getMainColor(), -14540254));
        }
        int textY = y + (height - 8) / 2;
        if (inlineLabel) {
            graphics.drawString(font, Component.literal(placeholder), x + padding, textY,
                    style.fieldPlaceholder, styled);
            int dividerX = x + padding + font.width(placeholder) + 4;
            graphics.fill(dividerX, y + 4, dividerX + 1, y + height - 4, style.fieldBorder);
        }
        if (!display.isEmpty()) {
            graphics.drawString(font, Component.literal(display), x + inputOffset, textY, textColor, styled);
        }
        if (field.isFocused()) {
            int cx = x + inputOffset + font.width(display);
            if (styled) {
                graphics.fill(cx, y + 4, cx + 1, y + height - 4, style.fieldText);
            } else {
                graphics.fill(cx, y + 3, cx + 1, y + height - 3, -1);
            }
        }
    }

    private static String mask(String value) {
        int count = value.codePointCount(0, value.length());
        return MASK.repeat(count);
    }

    /** Keep the tail of the text visible when it is wider than the input box. */
    private static String fitTail(String text, int available) {
        if (text == null || text.isEmpty() || available <= 0) {
            return "";
        }
        var font = Minecraft.getInstance().font;
        if (font.width(text) <= available) {
            return text;
        }
        int start = 0;
        while (start < text.length() && font.width(text.substring(start)) > available) {
            start += Character.charCount(text.codePointAt(start));
        }
        return start >= text.length() ? "" : text.substring(start);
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
