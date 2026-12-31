package lk.vexview.client.gui.action;

import lk.vexview.core.protocol.VexPacket;
import lk.vexview.core.protocol.v3.dto.component.GuiUpdate;

public final class ItemActionHandler {
    private ItemActionHandler() {
    }

    public static void handle(VexPacket packet, String subType) {
        if (packet == null || !"typed".equals(subType) && !"gui_update".equals(subType)) {
            return;
        }
        String data = packet.getPacketData();
        if (data == null || data.isBlank()) {
            return;
        }
        try {
            GuiUpdate update = GuiUpdate.from(data);
            DynamicUpdate.apply(update);
        } catch (RuntimeException e) {
            System.err.println("[VexView-Remake] rejected non-canonical item action: " + e.getMessage());
        }
    }
}
