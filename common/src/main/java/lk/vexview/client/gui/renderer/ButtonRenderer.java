package lk.vexview.client.gui.renderer;

import lk.vexview.client.gui.style.UiStyle;
import lk.vexview.core.component.button.ButtonComponent;
import lk.vexview.core.component.button.ClickableButtonComponent;
import lk.vexview.client.resource.TextureManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

public final class ButtonRenderer {
    private ButtonRenderer() {
    }

    public static void render(GuiGraphics graphics, ButtonComponent button, int mouseX, int mouseY) {
        render(graphics, button, mouseX, mouseY, UiStyle.NONE);
    }

    public static void render(GuiGraphics graphics, ButtonComponent button, int mouseX, int mouseY, UiStyle style) {
        int x = button.getX();
        int y = button.getY();
        int width = button.getWidth();
        int height = button.getHeight();
        boolean disabled = disabled(button);
        boolean hovered = !disabled && mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        boolean styled = style != null && style.modern;
        String image = null;
        if (disabled) {
            image = pick(button.getDisabledUrl(), button.getNormalUrl());
        } else {
            image = hovered ? pick(button.getHoverUrl(), button.getNormalUrl()) : button.getNormalUrl();
        }
        if (image == null || image.isBlank()) {
            if (styled) {
                boolean primary = "vexview_login_button".equals(button.getId());
                if (style.buttonTexture) {
                    int tint = disabled ? style.buttonDisabled
                            : primary ? (hovered ? style.buttonPrimaryHover : style.buttonPrimary)
                            : (hovered ? style.buttonSecondaryHover : style.buttonSecondary);
                    UiShape.vanillaButton(graphics, x, y, width, height, hovered, disabled, tint);
                } else {
                    int bg;
                    int border;
                    if (disabled) {
                        bg = style.buttonDisabled;
                        border = style.buttonSecondaryBorder;
                    } else if (primary) {
                        bg = hovered ? style.buttonPrimaryHover : style.buttonPrimary;
                        border = style.buttonPrimaryBorder;
                    } else {
                        bg = hovered ? style.buttonSecondaryHover : style.buttonSecondary;
                        border = style.buttonSecondaryBorder;
                    }
                    UiShape.panel(graphics, x, y, width, height, style.buttonRadius, border, bg, false,
                            style.buttonBevel, 1);
                }
            } else {
                // Flat widget for buttons without a custom texture in non-styled GUIs.
                int bg;
                int border;
                if (disabled) {
                    bg = 0xB0202020;
                    border = 0xFF555555;
                } else if (hovered) {
                    bg = 0xD03B4453;
                    border = 0xFFE5E7EB;
                } else {
                    bg = 0xC0262C36;
                    border = 0xFF8A93A0;
                }
                graphics.fill(x, y, x + width, y + height, bg);
                graphics.renderOutline(x, y, width, height, border);
            }
        } else {
            ResourceLocation texture = TextureManager.getTexture(image);
            // Keep the normal sprite while a hover/disabled sprite is loading.
            if (texture == null && !image.equals(button.getNormalUrl())) {
                texture = TextureManager.getTexture(button.getNormalUrl());
            }
            if (texture != null) {
                graphics.blit(texture, x, y, 0.0f, 0.0f, width, height, width, height);
            }
        }
        int textColor = styled ? (disabled ? style.buttonDisabledText : style.buttonText)
                : (disabled ? -5592406 : (hovered ? 0xFFFFFF : 0xE0E0E0));
        String text = button.getText();
        if (text == null || text.isEmpty()) {
            text = button.getName();
        }
        if (text == null || text.isEmpty()) {
            return;
        }
        Component label = GradientText.hasGradient(text) ? GradientText.component(text) : Component.literal(text);
        var lines = Minecraft.getInstance().font.split(label, width - 4);
        int lineHeight = lines.size() * 9;
        int ty = y + (height - lineHeight) / 2;
        for (int i = 0; i < lines.size(); i++) {
            FormattedCharSequence seq = lines.get(i);
            int lineWidth = Minecraft.getInstance().font.width(seq);
            int tx = x + (width - lineWidth) / 2;
            graphics.drawString(Minecraft.getInstance().font, seq, tx, ty + i * 9, textColor, styled);
        }
    }

    private static boolean disabled(ButtonComponent button) {
        return button.isDisabled() || button instanceof ClickableButtonComponent clickable && !clickable.isClickable();
    }

    private static String pick(String primary, String fallback) {
        if (primary == null || primary.isEmpty()) {
            return fallback;
        }
        return primary;
    }
}
