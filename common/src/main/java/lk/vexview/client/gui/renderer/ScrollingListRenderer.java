package lk.vexview.client.gui.renderer;

import java.util.List;
import lk.vexview.core.component.ScrollingListComponent;
import lk.vexview.core.component.VexComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class ScrollingListRenderer {
    private ScrollingListRenderer() {
    }

    public static void render(GuiGraphics graphics, ScrollingListComponent list) {
        int x = list.getX();
        int y = list.getY();
        int width = list.getWidth() > 0 ? list.getWidth() : 100;
        int height = list.getHeight() > 0 ? list.getHeight() : 100;
        graphics.fill(x, y, x + width, y + height, -16777216);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, -15066598);
        int itemHeight = list.getItemHeight() > 0 ? list.getItemHeight() : 20;
        int visible = Math.max(1, height / itemHeight);
        visible = list.getVisibleItemCount() > 0 ? Math.min(visible, list.getVisibleItemCount()) : visible;
        List<VexComponent> children = list.getChildren();
        List<String> items = list.getItems();
        int rows;
        if (children != null && !children.isEmpty()) {
            int maxY = 0;
            for (VexComponent child : children) {
                if (child != null) {
                    maxY = Math.max(maxY, child.getY() + child.getHeight());
                }
            }
            rows = maxY == 0 ? 0 : 1 + (maxY - 1) / itemHeight;
        } else {
            rows = items == null ? 0 : items.size();
        }
        int scroll = Math.max(0, Math.min(list.getScrollPosition(), Math.max(0, rows - visible)));
        list.setScrollPosition(scroll);
        if ((children == null || children.isEmpty()) && items != null && !items.isEmpty()) {
            ComponentRenderer.clip(graphics, x + 1, y + 1, Math.max(0, width - 2), Math.max(0, height - 2));
            for (int i = scroll; i < Math.min(items.size(), scroll + visible); i++) {
                GradientText.draw(graphics, Minecraft.getInstance().font, items.get(i), x + 5,
                        y + 3 + (i - scroll) * itemHeight, -1);
            }
            graphics.disableScissor();
        }
        if (rows > visible) {
            int thumb = Math.max(10, height * visible / rows);
            int thumbY = y + (height - thumb) * scroll / Math.max(1, rows - visible);
            graphics.fill(x + width - 4, thumbY, x + width - 1, thumbY + thumb, -7829368);
        }
    }
}
