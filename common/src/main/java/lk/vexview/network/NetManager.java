package lk.vexview.network;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.client.ClientInit;
import lk.vexview.client.effects.LightningEffects;
import lk.vexview.client.inventory.InventoryExtraManager;
import lk.vexview.client.potion.PotionManager;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.Diagnostic;
import lk.vexview.core.protocol.v3.Diagnostics;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.ProtocolVersion;
import net.minecraft.client.Minecraft;

/**
 * High-level client network facade: V3 send/receive plus login/logout handling.
 * The actual transport is supplied by the active loader via
 * {@link #setTransportFactory(TransportFactory)}.
 */
public final class NetManager {
    private static V3Transport transport;
    private static final Diagnostics DIAGNOSTICS = new Diagnostics(256);
    private static TransportFactory transportFactory;

    private NetManager() {
    }

    public static void setTransportFactory(TransportFactory factory) {
        transportFactory = Objects.requireNonNull(factory, "factory");
    }

    public static synchronized void init() {
        if (transport != null && transport.isRegistered()) {
            return;
        }
        if (transport != null) {
            transport.start();
            return;
        }
        TransportFactory factory = transportFactory;
        if (factory == null) {
            throw new IllegalStateException("No transport factory registered");
        }
        V3Transport currentTransport = factory.create(
                lk.vexview.core.protocol.v3.ProtocolLimits.defaults(),
                NetManager::handle,
                Minecraft.getInstance()::execute,
                error -> DIAGNOSTICS.record(Diagnostic.of(error, null, null, -1L, "transport")));
        currentTransport.start();
        transport = currentTransport;
        java.util.concurrent.CompletableFuture.runAsync(NetManager::prepareSyncTypes);
    }

    // Load the first sync packet types before login traffic hits the render thread.
    // Class literals resolve types without initializing game or graphics state.
    private static void prepareSyncTypes() {
        List.of(NetPacketManager.class, VexPacket.class,
                lk.vexview.core.protocol.PacketType.class,
                lk.vexview.core.protocol.v3.FrameResult.Error.class,
                lk.vexview.core.protocol.serializer.ComponentDeserializer.class,
                lk.vexview.core.component.text.TextComponent.class,
                lk.vexview.client.scoreboard.ScoreboardHandler.class,
                lk.vexview.client.gamemenu.VersionChecker.class,
                lk.vexview.core.protocol.v3.dto.resource.ResourceLoader.class);
    }

    public static synchronized void disconnect() {
        if (transport != null) {
            transport.disconnect();
        }
        Base64ImageStore.clear();
        PotionManager.clear();
        LightningEffects.clear();
        InventoryExtraManager.clear();
        lk.vexview.client.gamemenu.GameMenuScreen.reset();
        lk.vexview.client.gamemenu.VersionChecker.reset();
        lk.vexview.VexKeyBinding.reset();
        ClientInit.resetAll();
    }

    public static synchronized void shutdown() {
        if (transport != null) {
            transport.shutdown();
            transport = null;
        }
        Base64ImageStore.clear();
        PotionManager.clear();
        LightningEffects.clear();
        InventoryExtraManager.clear();
        lk.vexview.client.gamemenu.GameMenuScreen.reset();
        lk.vexview.client.gamemenu.VersionChecker.reset();
        lk.vexview.VexKeyBinding.reset();
        ClientInit.resetAll();
        DIAGNOSTICS.reset();
    }

    public static List<Diagnostic> diagnosticsSnapshot() {
        return DIAGNOSTICS.snapshot();
    }

    public static void sendToServer(VexPacket packet) {
        if (packet == null) {
            throw new IllegalArgumentException("packet must not be null");
        }
        V3Transport currentTransport = requireTransport();
        currentTransport.send(Channel.NORMAL, new Envelope(ProtocolVersion.V3_0,
                sanitize(packet.getPacketType()), sanitize(packet.getPacketSubType()),
                UUID.randomUUID(), new JsonPrimitive(packet.getPacketData())));
    }

    public static void sendToServer(Channel channel, Envelope envelope) {
        requireTransport().send(channel, envelope);
    }

    public static void sendGuiAction(UUID viewInstanceId, String componentId, long actionSeq, JsonElement value) {
        sendAction("button", viewInstanceId, componentId, actionSeq, value);
    }

    public static void sendGuiInput(String subType, UUID viewInstanceId, String componentId, long actionSeq, JsonElement value) {
        sendAction(subType, viewInstanceId, componentId, actionSeq, value);
    }

    public static void sendGuiInventoryAction(UUID viewInstanceId, String componentId, long actionSeq,
                                              String parentComponentId, int slotIndex, String clickType) {
        JsonObject obj = new JsonObject();
        obj.addProperty("slotIndex", slotIndex);
        obj.addProperty("clickType", clickType);
        if (parentComponentId != null) {
            obj.addProperty("parentComponentId", parentComponentId);
        }
        sendAction("slot", viewInstanceId, componentId, actionSeq, obj);
    }

    private static void sendAction(String subType, UUID viewInstanceId, String componentId, long actionSeq, JsonElement value) {
        JsonObject obj = new JsonObject();
        obj.addProperty("viewInstanceId", viewInstanceId.toString());
        obj.addProperty("componentId", componentId);
        obj.addProperty("actionSeq", actionSeq);
        obj.add("value", value == null ? JsonNull.INSTANCE : value.deepCopy());
        sendToServer(Channel.NORMAL, new Envelope(ProtocolVersion.V3_0, "gui_action", subType,
                UUID.randomUUID(), obj));
    }

    public static synchronized void sendGuiClose(UUID viewInstanceId, long actionSeq) {
        if (transport == null || !transport.isRegistered()) {
            return;
        }
        JsonObject obj = new JsonObject();
        obj.addProperty("viewInstanceId", viewInstanceId.toString());
        obj.addProperty("actionSeq", actionSeq);
        sendToServer(Channel.NORMAL, new Envelope(ProtocolVersion.V3_0, "gui_close", "screen",
                UUID.randomUUID(), obj));
    }

    public static void sendSidebarAction(String subType, UUID viewInstanceId, String componentId, long actionSeq, JsonElement value) {
        if (!"button".equals(subType) && !"click".equals(subType)) {
            throw new IllegalArgumentException("unsupported sidebar subtype: " + subType);
        }
        JsonObject obj = new JsonObject();
        obj.addProperty("viewInstanceId", viewInstanceId.toString());
        obj.addProperty("componentId", componentId);
        obj.addProperty("actionSeq", actionSeq);
        obj.add("value", value == null ? JsonNull.INSTANCE : value.deepCopy());
        sendToServer(Channel.NORMAL, new Envelope(ProtocolVersion.V3_0, "sidebar", subType,
                UUID.randomUUID(), obj));
    }

    public static void sendSidebarLifecycle(String subType, UUID viewInstanceId, long actionSeq) {
        if (!"open".equals(subType) && !"close".equals(subType)) {
            throw new IllegalArgumentException("unsupported sidebar lifecycle subtype: " + subType);
        }
        JsonObject obj = new JsonObject();
        obj.addProperty("viewInstanceId", viewInstanceId.toString());
        obj.addProperty("actionSeq", actionSeq);
        sendToServer(Channel.NORMAL, new Envelope(ProtocolVersion.V3_0, "sidebar", subType,
                UUID.randomUUID(), obj));
    }

    private static void handle(Channel channel, Envelope envelope) {
        if (channel == Channel.BASE64 || channel == Channel.BASE64_HUD) {
            Base64ImageStore.store(channel, envelope);
            return;
        }
        JsonElement data = envelope.data();
        if (data.isJsonObject()) {
            NetPacketManager.handleEnvelope(channel, envelope);
            return;
        }
        if (data.isJsonPrimitive() && data.getAsJsonPrimitive().isString()) {
            NetPacketManager.packetGo(new VexPacket(envelope.type(), envelope.subType(), data.getAsString()));
        }
    }

    private static String sanitize(String value) {
        value = value == null ? "none" : value.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty()) {
            return "none";
        }
        StringBuilder sb = new StringBuilder(value.length() + 2);
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (character >= 'a' && character <= 'z' || character >= '0' && character <= '9' || character == '_') {
                sb.append(character);
            } else {
                sb.append('_');
            }
        }
        if (sb.length() == 0 || sb.charAt(0) < 'a' || sb.charAt(0) > 'z') {
            sb.insert(0, "x_");
        }
        return sb.toString();
    }

    private static V3Transport requireTransport() {
        V3Transport currentTransport = transport;
        if (currentTransport == null || !currentTransport.isRegistered()) {
            throw new IllegalStateException("V3 transport is not initialized");
        }
        return currentTransport;
    }
}
