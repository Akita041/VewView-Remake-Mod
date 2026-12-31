package lk.vexview.client.announce;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.client.gui.renderer.GradientText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Renders server-pushed announcement banners.
 */
public class AnnounceManager {
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private AnnounceManager() {
    }

    public static void clear() {
        ENTRIES.clear();
    }

    public static void announce(String text, String level) {
        String lvl = level != null ? level : "info";
        String msg = text != null ? text : "";
        ENTRIES.add(new Entry(new AnnounceType(msg, lvl, 100)));
    }

    public static void tick() {
        for (int i = ENTRIES.size() - 1; i >= 0; i--) {
            Entry entry = ENTRIES.get(i);
            entry.announce.tick();
            entry.age++;
            if (entry.announce.isExpired()) {
                ENTRIES.remove(i);
            }
        }
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || ENTRIES.isEmpty()) {
            return;
        }
        if (minecraft.screen == null) {
            int center = minecraft.getWindow().getGuiScaledWidth() / 2;
            for (int i = 0; i < ENTRIES.size(); i++) {
                Entry entry = ENTRIES.get(i);
                AnnounceType announce = entry.announce;
                int remaining = announce.remaining();
                int age = entry.age;
                int alpha = age < 10 ? age * 255 / 10 : remaining < 10 ? remaining * 255 / 10 : 255;
                if (alpha <= 0) {
                    continue;
                }
                int y = 5 + i * 29;
                int[] colors = switch (announce.type()) {
                    case WARN -> new int[]{-256, -861239296};
                    case ERROR -> new int[]{-43691, -861274112};
                    default -> new int[]{-11162881, -872397688};
                };
                int base = colors[0];
                int bg = alpha << 24 | colors[1] & 0xFFFFFF;
                int fg = alpha << 24 | 0xFFFFFF;
                graphics.fill(center - 200, y, center + 200, y + 25, bg);
                String icon = switch (announce.type()) {
                    case WARN -> "⚠";
                    case ERROR -> "✖";
                    default -> "ℹ";
                };
                int ix = center - 200 + 8;
                graphics.drawString(minecraft.font, Component.literal(icon), ix, y + 16 / 2,
                        alpha << 24 | base & 0xFFFFFF, false);
                String text = announce.message();
                GradientText.draw(graphics, minecraft.font, text, ix + 14, y + 16 / 2, fg, false);
            }
        }
    }

    private static final class Entry {
        final AnnounceType announce;
        int age = 0;

        Entry(AnnounceType announce) {
            this.announce = announce;
        }
    }
}
