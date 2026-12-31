package lk.vexview.client.gui.action;

import lk.vexview.core.protocol.VexPacket;

/**
 * Assembles a multi-fragment legacy GUI payload ("start"/"continue"/"end").
 */
public final class GuiStreamAssembler {
    private static String buffer = "";

    private GuiStreamAssembler() {
    }

    public static void reset() {
        buffer = "";
    }

    public static void accept(VexPacket packet) {
        String subType = packet.getPacketSubType();
        String data = packet.getPacketData();
        if ("close".equals(subType)) {
            if (net.minecraft.client.Minecraft.getInstance().screen instanceof lk.vexview.client.gui.GuiScreen gui) {
                gui.closeIfCurrent(data);
            }
            return;
        }
        if ("start".equals(subType)) {
            buffer = data;
            return;
        }
        if ("continue".equals(subType)) {
            buffer = buffer + data;
            return;
        }
        if ("end".equals(subType)) {
            buffer = buffer + data;
            GuiOpener.openLegacy(buffer);
            buffer = "";
        }
    }
}
