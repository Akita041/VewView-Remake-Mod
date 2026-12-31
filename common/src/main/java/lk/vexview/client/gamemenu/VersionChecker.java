package lk.vexview.client.gamemenu;

import lk.vexview.core.protocol.PacketType;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.network.NetManager;
import net.minecraft.client.Minecraft;

public final class VersionChecker {
    private VersionChecker() {
    }

    private static String lastSize;
    private static int cooldown;

    public static void reset() {
        lastSize = null;
        cooldown = 0;
    }

    public static boolean active() {
        return lastSize != null;
    }

    public static void tick() {
        if (lastSize == null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        cooldown = 9;
        String size = dimensions();
        if (!size.equals(lastSize)) report("resize", size);
    }

    private static String dimensions() {
        var window = Minecraft.getInstance().getWindow();
        return window.getGuiScaledWidth() + ":" + window.getGuiScaledHeight();
    }

    public static void sendVersion() {
        report("get", dimensions());
    }

    private static void report(String subtype, String size) {
        NetManager.sendToServer(new VexPacket(PacketType.VER, subtype, "1.0.1:" + size));
        lastSize = size;
    }
}
