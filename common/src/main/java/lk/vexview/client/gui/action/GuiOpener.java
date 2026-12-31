package lk.vexview.client.gui.action;

import lk.vexview.client.gui.GuiScreen;
import lk.vexview.core.component.AbstractComponent;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;
import lk.vexview.core.protocol.v3.dto.component.ComponentFactory;
import lk.vexview.core.protocol.v3.dto.component.ComponentLayout;
import lk.vexview.core.protocol.v3.dto.component.GuiMetadata;
import lk.vexview.core.protocol.v3.dto.component.GuiPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class GuiOpener {
    private GuiOpener() {
    }

    public static void openLegacy(String json) {
        if (json == null || json.isBlank()) {
            return;
        }
        try {
            if (!json.trim().startsWith("{")) {
                throw new IllegalArgumentException("GUI payload must be canonical JSON object");
            }
            open(GuiPayload.from(json));
        } catch (RuntimeException e) {
            System.err.println("[VexView-Remake] rejected non-canonical GUI payload: " + e.getMessage());
        }
    }

    public static void open(GuiPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || payload == null) {
            return;
        }
        GuiMetadata metadata = payload.metadata();
        String background = metadata.background();
        String title = background == null || background.isEmpty() ? "VexView-Remake GUI"
                : background.substring(background.lastIndexOf('/') + 1);
        GuiScreen screen = new GuiScreen(title, metadata.width(), metadata.height());
        screen.setMetadata(metadata, payload.viewInstanceId());
        for (ComponentData component : payload.components()) {
            ComponentData laidOut = ComponentLayout.layout(component, metadata.width(), metadata.height());
            AbstractComponent built = ComponentFactory.create(laidOut);
            if (built != null) {
                screen.addComponent(built);
            }
        }
        Minecraft.getInstance().execute(() -> {
            Screen current = minecraft.screen;
            if (current instanceof GuiScreen gui) {
                gui.markReplaced();
            }
            minecraft.setScreen(screen);
            if (minecraft.screen == screen && payload.viewInstanceId() != null) {
                lk.vexview.network.NetManager.sendToServer(new lk.vexview.core.protocol.VexPacket(
                        "gui_open", "open", payload.viewInstanceId().toString()));
            }
        });
    }
}
