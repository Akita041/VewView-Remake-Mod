package lk.vexview.client.gui.renderer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Drawing helpers for the optional styled GUIs.
 *
 * <p>With radius 0, panels use Minecraft's pixel language: a square dark border, a hard
 * shadow, and 1px light/dark bevel lines; radius &gt; 0 opts back into rounded panels.</p>
 */
public final class UiShape {
    private static final ResourceLocation BUTTON = ResourceLocation.withDefaultNamespace("widget/button");
    private static final ResourceLocation BUTTON_HIGHLIGHTED =
            ResourceLocation.withDefaultNamespace("widget/button_highlighted");
    private static final ResourceLocation BUTTON_DISABLED =
            ResourceLocation.withDefaultNamespace("widget/button_disabled");
    private static final ResourceLocation TEXT_FIELD = ResourceLocation.withDefaultNamespace("widget/text_field");
    private static final ResourceLocation TEXT_FIELD_HIGHLIGHTED =
            ResourceLocation.withDefaultNamespace("widget/text_field_highlighted");

    private UiShape() {
    }

    /** Draws a vanilla Minecraft button sprite and tints it toward the configured colour. */
    public static void vanillaButton(GuiGraphics graphics, int x, int y, int width, int height,
                                     boolean hovered, boolean disabled, int color) {
        ResourceLocation sprite = disabled ? BUTTON_DISABLED : (hovered ? BUTTON_HIGHLIGHTED : BUTTON);
        float base = disabled ? 0.173f : (hovered ? 0.463f : 0.439f);
        float red = Math.min(1.0f, ((color >> 16) & 0xFF) / 255.0f / base);
        float green = Math.min(1.0f, ((color >> 8) & 0xFF) / 255.0f / base);
        float blue = Math.min(1.0f, (color & 0xFF) / 255.0f / base);
        float alpha = ((color >>> 24) & 0xFF) / 255.0f;
        graphics.setColor(red, green, blue, alpha);
        try {
            graphics.blitSprite(sprite, x, y, width, height);
        } finally {
            graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    /** Draws a vanilla Minecraft text field sprite, tinting only its light outline. */
    public static void vanillaTextField(GuiGraphics graphics, int x, int y, int width, int height,
                                        boolean focused, int borderColor) {
        ResourceLocation sprite = focused ? TEXT_FIELD_HIGHLIGHTED : TEXT_FIELD;
        float base = focused ? 1.0f : 0.627f;
        float red = Math.min(1.0f, ((borderColor >> 16) & 0xFF) / 255.0f / base);
        float green = Math.min(1.0f, ((borderColor >> 8) & 0xFF) / 255.0f / base);
        float blue = Math.min(1.0f, (borderColor & 0xFF) / 255.0f / base);
        graphics.setColor(red, green, blue, 1.0f);
        try {
            graphics.blitSprite(sprite, x, y, width, height);
        } finally {
            graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    public static void panel(GuiGraphics graphics, int x, int y, int width, int height, int radius,
                             int borderColor, int fillColor, boolean shadow, boolean bevel, int borderWidth) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int bw = Math.max(1, Math.min(borderWidth, Math.min(width, height) / 2));
        int cornerRadius = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (shadow) {
            if (cornerRadius > 0) {
                fillRounded(graphics, x - 3, y + 3, width + 6, height + 4, cornerRadius + 3, 0x33000000);
                fillRounded(graphics, x - 1, y + 2, width + 2, height + 2, cornerRadius + 1, 0x55000000);
            } else {
                // Hard pixel shadow instead of a blurred Win11-style shadow.
                graphics.fill(x + 3, y + 3, x + width + 3, y + height + 3, 0x66000000);
            }
        }
        boolean hasBorder = (borderColor >>> 24) != 0;
        if (cornerRadius == 0) {
            if (hasBorder) {
                graphics.fill(x, y, x + width, y + height, borderColor);
                graphics.fill(x + bw, y + bw, x + width - bw, y + height - bw, fillColor);
            } else {
                graphics.fill(x, y, x + width, y + height, fillColor);
            }
            if (bevel) {
                int innerX = x + (hasBorder ? bw : 0);
                int innerY = y + (hasBorder ? bw : 0);
                int innerWidth = width - (hasBorder ? bw * 2 : 0);
                int innerHeight = height - (hasBorder ? bw * 2 : 0);
                if (innerWidth > 2 && innerHeight > 2) {
                    graphics.fill(innerX, innerY, innerX + innerWidth, innerY + 1,
                            mix(fillColor, 0xFFFFFFFF, 0.22f));
                    graphics.fill(innerX, innerY, innerX + 1, innerY + innerHeight,
                            mix(fillColor, 0xFFFFFFFF, 0.18f));
                    graphics.fill(innerX, innerY + innerHeight - 1, innerX + innerWidth, innerY + innerHeight,
                            mix(fillColor, 0xFF000000, 0.32f));
                    graphics.fill(innerX + innerWidth - 1, innerY, innerX + innerWidth, innerY + innerHeight,
                            mix(fillColor, 0xFF000000, 0.26f));
                }
            }
            return;
        }
        if (hasBorder) {
            fillRounded(graphics, x, y, width, height, cornerRadius, borderColor);
            int inset = Math.max(1, bw);
            fillRounded(graphics, x + inset, y + inset, width - 2 * inset, height - 2 * inset,
                    Math.max(0, cornerRadius - inset), fillColor);
        } else {
            fillRounded(graphics, x, y, width, height, cornerRadius, fillColor);
        }
    }

    public static void fillRounded(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0 || (color >>> 24) == 0) {
            return;
        }
        int cornerRadius = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (cornerRadius == 0) {
            graphics.fill(x, y, x + width, y + height, color);
            return;
        }
        for (int row = 0; row < height; row++) {
            int inset = 0;
            if (row < cornerRadius) {
                double dy = cornerRadius - row - 0.5;
                inset = cornerRadius - (int) Math.floor(Math.sqrt(Math.max(0.0, (double) cornerRadius * cornerRadius - dy * dy)));
            } else if (row >= height - cornerRadius) {
                double dy = row - (height - cornerRadius) + 0.5;
                inset = cornerRadius - (int) Math.floor(Math.sqrt(Math.max(0.0, (double) cornerRadius * cornerRadius - dy * dy)));
            }
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    private static int mix(int color, int target, float amount) {
        int alpha = color >>> 24;
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        int targetRed = (target >> 16) & 0xFF;
        int targetGreen = (target >> 8) & 0xFF;
        int targetBlue = target & 0xFF;
        int mixedRed = Math.round(red + (targetRed - red) * amount);
        int mixedGreen = Math.round(green + (targetGreen - green) * amount);
        int mixedBlue = Math.round(blue + (targetBlue - blue) * amount);
        return (alpha << 24) | (mixedRed << 16) | (mixedGreen << 8) | mixedBlue;
    }
}
