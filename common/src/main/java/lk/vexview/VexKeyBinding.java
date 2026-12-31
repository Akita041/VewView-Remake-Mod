package lk.vexview;

import lk.vexview.client.gamemenu.VersionChecker;
import lk.vexview.client.hud.HudRenderer;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.network.NetManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class VexKeyBinding {
    private static final String CATEGORY = "key.vexview.category";
    public static final KeyMapping SCOREBOARD = new KeyMapping("key.vexview.scoreboard", GLFW.GLFW_KEY_N, CATEGORY);
    public static final KeyMapping HUD_CURSOR = new KeyMapping("key.vexview.cursor", GLFW.GLFW_KEY_UNKNOWN, CATEGORY);

    private VexKeyBinding() {
    }

    public static void reset() {
        // No polling state remains; GUI key packets are sent explicitly by GuiScreen.
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        boolean active = mc.player != null && VersionChecker.active() && mc.isWindowActive();
        while (HUD_CURSOR.consumeClick()) {
            if (active && mc.screen == null) {
                HudRenderer.openCursor();
            }
        }
    }

    /**
     * Event-driven full keyboard forwarding modeled after pixeldream-template's
     * InputEvent.Key handler. PRESS is used by VexKeyBoardHelper, while the matching
     * RELEASE is required by VexSign2; repeats and hold spam are still skipped.
     */
    public static void onRawKey(int key, int scanCode, int action) {
        if (action != GLFW.GLFW_PRESS && action != GLFW.GLFW_RELEASE) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isWindowActive() || mc.player == null || mc.getCurrentServer() == null || mc.screen != null) {
            return;
        }
        if (!VersionChecker.active()) {
            return;
        }
        if (key == GLFW.GLFW_KEY_UNKNOWN || GLFW.glfwGetKeyName(key, scanCode) == null) {
            return;
        }
        String state = action == GLFW.GLFW_PRESS ? "press" : "release";
        NetManager.sendToServer(new VexPacket("key_press", state, Integer.toString(key)));
    }
}
