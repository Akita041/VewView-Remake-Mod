package lk.vexview.client.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.network.chat.Component;

/**
 * Bounded copy of the most recent client chat messages. Used as a HUD-style overlay
 * while a VexGui that covers the chat (for example the AuthMe login screen) is open.
 */
public final class ChatOverlayLog {
    private static final int MAX_ENTRIES = 40;
    private static final CopyOnWriteArrayList<Entry> ENTRIES = new CopyOnWriteArrayList<>();

    private ChatOverlayLog() {
    }

    public record Entry(Component content, long receivedAt) {
    }

    public static void add(Component content) {
        if (content == null) {
            return;
        }
        String plain = content.getString();
        if (plain == null || plain.isBlank()) {
            return;
        }
        ENTRIES.add(new Entry(content, System.currentTimeMillis()));
        while (ENTRIES.size() > MAX_ENTRIES) {
            ENTRIES.remove(0);
        }
    }

    public static List<Entry> recent(int max, long maxAgeMillis) {
        long cutoff = System.currentTimeMillis() - Math.max(0L, maxAgeMillis);
        List<Entry> result = new ArrayList<>();
        for (Entry entry : ENTRIES) {
            if (entry.receivedAt() >= cutoff) {
                result.add(entry);
            }
        }
        if (result.size() > max) {
            result = new ArrayList<>(result.subList(result.size() - max, result.size()));
        }
        return result;
    }

    public static void clear() {
        ENTRIES.clear();
    }
}
