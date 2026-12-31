package lk.vexview.client.flowview;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lk.vexview.client.gui.renderer.GradientText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Marquee "flow view" scrolling text.
 */
public class FlowView {
    private static final List<Entry> ENTRIES = new CopyOnWriteArrayList<>();

    private FlowView() {
    }

    public static void clear() {
        ENTRIES.clear();
    }

    public static void start(String text, int y, boolean background) {
        if (text == null || text.isEmpty()) {
            return;
        }
        ENTRIES.add(new Entry(text, y, background));
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || ENTRIES.isEmpty()) {
            return;
        }
        ENTRIES.removeIf(entry -> entry.x < -entry.width - 50);
        for (Entry entry : ENTRIES) {
            entry.x -= 2;
            if (entry.background) {
                graphics.fill(entry.x - 5, entry.y, entry.x + entry.width + 5,
                        entry.y + 12, Integer.MIN_VALUE);
            }
            if (entry.gradient != null) {
                graphics.drawString(minecraft.font, entry.gradient, entry.x, entry.y + 2, -1);
            } else {
                graphics.drawString(minecraft.font, entry.text, entry.x, entry.y + 2, -1);
            }
        }
    }

    private static final class Entry {
        final String text;
        final int y;
        final boolean background;
        final int width;
        final Component gradient;
        int x;

        Entry(String text, int y, boolean background) {
            this.text = text;
            this.y = y;
            this.background = background;
            this.gradient = GradientText.hasGradient(text) ? GradientText.component(text) : null;
            this.width = this.gradient != null
                    ? Minecraft.getInstance().font.width(this.gradient)
                    : Minecraft.getInstance().font.width(text);
            this.x = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        }
    }
}
