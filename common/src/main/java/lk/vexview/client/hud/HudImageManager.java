package lk.vexview.client.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lk.vexview.core.protocol.v3.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Manages base64-image HUD elements.
 */
public final class HudImageManager {
    private static final Map<String, Entry> ENTRIES = new ConcurrentHashMap<>();

    private HudImageManager() {
    }

    public static void reset() {
        for (String id : new ArrayList<>(ENTRIES.keySet())) {
            remove(id);
        }
    }

    private static void remove(String id) {
        if (id == null) {
            return;
        }
        ENTRIES.remove(id);
        lk.vexview.network.Base64ImageStore.remove(Channel.BASE64_HUD, id);
        lk.vexview.client.gui.renderer.Base64ImageRenderer.clear(Channel.BASE64_HUD, id);
    }

    public static void tick() {
        for (Entry entry : new ArrayList<>(ENTRIES.values())) {
            entry.tick();
            if (entry.expired()) {
                remove(entry.id);
            }
        }
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || ENTRIES.isEmpty()) {
            return;
        }
        for (Entry entry : ENTRIES.values().stream().sorted(Comparator.comparingInt(candidate -> candidate.z)).toList()) {
            lk.vexview.client.gui.renderer.Base64ImageRenderer.render(graphics, entry.component, Channel.BASE64_HUD);
        }
    }

    private static final class Entry {
        final String id;
        final int z;
        final lk.vexview.core.component.image.Base64ImageComponent component;
        int life;
        int maxLife;

        Entry(String id, int z, lk.vexview.core.component.image.Base64ImageComponent component, int maxLife) {
            this.id = id;
            this.z = z;
            this.component = component;
            this.maxLife = maxLife;
        }

        void tick() {
            this.life++;
        }

        boolean expired() {
            return this.maxLife > 0 && this.life >= this.maxLife;
        }
    }
}
