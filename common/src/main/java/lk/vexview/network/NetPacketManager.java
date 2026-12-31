package lk.vexview.network;

import com.google.gson.JsonElement;
import lk.vexview.client.announce.AnnounceManager;
import lk.vexview.client.chat.ChatScreen;
import lk.vexview.client.effects.LightningEffects;
import lk.vexview.client.flowview.FlowView;
import lk.vexview.client.gamemenu.GameMenuScreen;
import lk.vexview.client.gamemenu.VersionChecker;
import lk.vexview.client.gui.action.DynamicUpdate;
import lk.vexview.client.gui.action.GuiOpener;
import lk.vexview.client.gui.action.GuiStreamAssembler;
import lk.vexview.client.gui.action.ItemActionHandler;
import lk.vexview.client.guide.GuideOpener;
import lk.vexview.client.hud.HudHandler;
import lk.vexview.client.inventory.InventoryExtraManager;
import lk.vexview.client.potion.PotionManager;
import lk.vexview.client.scoreboard.ScoreboardHandler;
import lk.vexview.client.tag.TagManager;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.dto.component.GuiPayload;
import lk.vexview.core.protocol.v3.dto.component.GuiUpdate;
import lk.vexview.core.protocol.v3.dto.inventory.InventoryExtra;

public class NetPacketManager {
    public static void handleEnvelope(Channel channel, Envelope envelope) {
        if (channel != Channel.NORMAL || envelope == null) {
            return;
        }
        try {
            if ("hud".equals(envelope.type())) {
                HudHandler.handle(envelope.subType(), envelope.dataObject());
                return;
            }
            if ("tag".equals(envelope.type()) || "worldtag".equals(envelope.type())) {
                TagManager.handle("worldtag".equals(envelope.type()), envelope.subType(), envelope.dataObject());
                return;
            }
            if ("gui".equals(envelope.type()) && "end".equals(envelope.subType())) {
                GuiOpener.open(GuiPayload.from(envelope.data()));
                return;
            }
            if ("gui_update".equals(envelope.type()) && "patch".equals(envelope.subType())) {
                DynamicUpdate.apply(GuiUpdate.from(envelope.data()));
                return;
            }
            if ("extra".equals(envelope.type())) {
                if ("close".equals(envelope.subType())) {
                    InventoryExtraManager.clear();
                    return;
                }
                if ("open".equals(envelope.subType()) || "update".equals(envelope.subType())) {
                    InventoryExtraManager.apply(InventoryExtra.from(envelope.data()));
                    return;
                }
                throw new IllegalArgumentException("unsupported InventoryExtra subtype: " + envelope.subType());
            }
            System.err.println("[VexView-Remake] unsupported V3 object packet type=" + envelope.type()
                    + ", subType=" + envelope.subType());
        } catch (IllegalArgumentException e) {
            System.err.println("[VexView-Remake] rejected V3 object packet: " + e.getMessage());
        }
    }

    public static void packetGo(VexPacket packet) {
        if (packet == null) {
            return;
        }
        String type = packet.getPacketType();
        String subType = packet.getPacketSubType();
        String data = packet.getPacketData();
        try {
            switch (type) {
                case "gui" -> GuiStreamAssembler.accept(packet);
                case "scorebroad" -> ScoreboardHandler.handle(packet);
                case "flowview" -> {
                    if (data != null) {
                        String[] parts = data.split("<#>", 3);
                        if (parts.length >= 2 && !parts[1].isEmpty()) {
                            try {
                                FlowView.start(parts[1], Integer.parseInt(parts[0]), parts.length > 2);
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }
                }
                case "gamemenu" -> GameMenuScreen.setContent(data);
                case "guide" -> GuideOpener.open(data);
                case "dynamic" -> DynamicUpdate.handlePacket(packet);
                case "gui_update" -> DynamicUpdate.handlePacket(packet);
                case "ver" -> {
                    if (packet.getPacketSubType() != null) {
                        if ("get".equals(packet.getPacketSubType())) {
                            VersionChecker.sendVersion();
                        }
                    }
                }
                case "potion" -> PotionManager.apply(data);
                case "effects" -> LightningEffects.apply(data);
                case "announce" -> AnnounceManager.announce(data, subType);
                case "chat" -> {
                    if ("register_channel".equals(subType)) {
                        ChatScreen.registerChannel(data);
                    } else {
                        ChatScreen.addMessage(subType);
                        ChatScreen.showMessage(data, subType);
                    }
                }
                case "itemaction" -> ItemActionHandler.handle(packet, subType);
                default -> {
                    if (lk.vexview.VexConfig.debug) System.out.println("[VexView-Remake] Unknown packet type: " + type);
                }
            }
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().error("VexView-Remake packet processing failed for {}", type, e);
        }
    }
}
