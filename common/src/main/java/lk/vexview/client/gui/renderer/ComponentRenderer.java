package lk.vexview.client.gui.renderer;

import java.util.List;
import lk.vexview.client.gui.style.UiStyle;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.CheckboxComponent;
import lk.vexview.core.component.HoverTextComponent;
import lk.vexview.core.component.SlotComponent;
import lk.vexview.core.component.ScrollingListComponent;
import lk.vexview.core.component.TextAreaComponent;
import lk.vexview.core.component.TextFieldComponent;
import lk.vexview.core.component.button.ButtonComponent;
import lk.vexview.core.component.entity.EntityDrawComponent;
import lk.vexview.core.component.entity.PlayerDrawComponent;
import lk.vexview.core.component.image.Base64ImageComponent;
import lk.vexview.core.component.image.GifImageComponent;
import lk.vexview.core.component.image.ImageComponent;
import lk.vexview.core.component.image.McImageComponent;
import lk.vexview.core.component.misc.ListComponent;
import lk.vexview.core.component.misc.SplitImageComponent;
import lk.vexview.core.component.text.TextComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class ComponentRenderer {
    private ComponentRenderer() {
    }

    public static void render(GuiGraphics graphics, VexComponent component, int mouseX, int mouseY) {
        render(graphics, component, mouseX, mouseY, UiStyle.NONE);
    }

    public static void render(GuiGraphics graphics, VexComponent component, int mouseX, int mouseY, UiStyle style) {
        if (component instanceof TextComponent text) {
            TextRenderer.render(graphics, text);
        } else if (component instanceof ButtonComponent button) {
            ButtonRenderer.render(graphics, button, mouseX, mouseY, style);
        } else if (component instanceof ImageComponent image) {
            ImageRenderer.render(graphics, image);
        } else if (component instanceof GifImageComponent gif) {
            GifImageRenderer.render(graphics, gif);
        } else if (component instanceof McImageComponent mc) {
            McImageRenderer.render(graphics, mc);
        } else if (component instanceof SplitImageComponent split) {
            SplitImageRenderer.render(graphics, split);
        } else if (component instanceof Base64ImageComponent base64) {
            Base64ImageRenderer.render(graphics, base64, mouseX, mouseY);
        } else if (component instanceof PlayerDrawComponent player) {
            PlayerDrawRenderer.render(graphics, player, mouseX, mouseY);
        } else if (component instanceof EntityDrawComponent entity) {
            EntityDrawRenderer.render(graphics, entity, mouseX, mouseY);
        } else if (component instanceof SlotComponent slot) {
            SlotRenderer.render(graphics, slot, mouseX, mouseY);
        } else if (component instanceof CheckboxComponent checkbox) {
            CheckboxRenderer.render(graphics, checkbox, mouseX, mouseY);
        } else if (component instanceof HoverTextComponent hover) {
            HoverTextRenderer.render(graphics, hover, mouseX, mouseY);
        } else if (component instanceof TextFieldComponent field) {
            TextFieldRenderer.render(graphics, field, style);
        } else if (component instanceof TextAreaComponent area) {
            TextAreaRenderer.render(graphics, area);
        } else if (component instanceof ScrollingListComponent scrolling) {
            ScrollingListRenderer.render(graphics, scrolling);
            int rowHeight = scrolling.getItemHeight() > 0 ? scrolling.getItemHeight() : 20;
            renderChildren(graphics, scrolling, scrolling.getChildren(), scrolling.getScrollPosition() * rowHeight, mouseX, mouseY, style);
        } else if (component instanceof ListComponent list) {
            int scroll = Math.min(list.getScrollPosition(), Math.max(0, list.getContentHeight() - list.getHeight()));
            list.setScrollPosition(scroll);
            renderChildren(graphics, list, list.getChildren(), scroll, mouseX, mouseY, style);
            int height = list.getHeight(), right = list.getX() + list.getWidth();
            if (list.getContentHeight() > height && list.getWidth() > 4 && height > 0) {
                int thumb = Math.min(height, Math.max(8, height * height / list.getContentHeight()));
                int top = list.getY() + (height - thumb) * scroll / (list.getContentHeight() - height);
                graphics.fill(right - 3, top, right, top + thumb, -7829368);
            }
        }
    }

    // GuiGraphics in 1.21.1 accepts screen coordinates for scissor bounds.
    static void clip(GuiGraphics graphics, int x, int y, int width, int height) {
        var pose = graphics.pose().last().pose();
        var start = pose.transformPosition(x, y, 0, new org.joml.Vector3f());
        var end = pose.transformPosition(x + width, y + height, 0, new org.joml.Vector3f());
        graphics.enableScissor(Math.round(start.x), Math.round(start.y), Math.round(end.x), Math.round(end.y));
    }

    private static void renderChildren(GuiGraphics graphics, VexComponent list, List<VexComponent> children,
                                       int scroll, int mouseX, int mouseY, UiStyle style) {
        if (children == null || children.isEmpty() || list.getWidth() <= 0 || list.getHeight() <= 0) return;
        int x = list.getX(), y = list.getY();
        boolean inside = mouseX >= x && mouseX < x + list.getWidth() && mouseY >= y && mouseY < y + list.getHeight();
        clip(graphics, x, y, list.getWidth(), list.getHeight());
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(x, y - scroll, 0.0f);
            for (VexComponent child : children) {
                if (child == null) continue;
                render(graphics, child, inside ? mouseX - x : -1000000, inside ? mouseY - y + scroll : -1000000, style);
            }
        } finally {
            graphics.pose().popPose();
            graphics.disableScissor();
        }
    }

    public static int width(VexComponent component) {
        if (component instanceof TextComponent text) {
            if (component.getWidth() == 0) {
                int width = 0;
                for (String line : TextRenderer.lines(text)) {
                    if (line != null) {
                        width = Math.max(width, GradientText.width(Minecraft.getInstance().font, line));
                    }
                }
                return (int) Math.ceil(width * text.getScale());
            }
        }
        return component.getWidth();
    }

    public static int height(VexComponent component) {
        if (component instanceof TextComponent text) {
            if (component.getHeight() == 0) {
                int lines = TextRenderer.lines(text).size();
                return (int) Math.ceil((double) (lines * 9) * text.getScale());
            }
        }
        return component.getHeight();
    }
}
