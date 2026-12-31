package lk.vexview.network;

import lk.vexview.core.protocol.v3.Channel;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Registers the four V3 payload channels (C2S + S2C) and routes them to the
 * active transport.
 */
public final class FabricVexNetwork {
    private FabricVexNetwork() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(VexPayload.NORMAL, VexPayload.codec(VexPayload.NORMAL));
        PayloadTypeRegistry.playC2S().register(VexPayload.CHAT, VexPayload.codec(VexPayload.CHAT));
        PayloadTypeRegistry.playC2S().register(VexPayload.BASE64, VexPayload.codec(VexPayload.BASE64));
        PayloadTypeRegistry.playC2S().register(VexPayload.BASE64_HUD, VexPayload.codec(VexPayload.BASE64_HUD));

        PayloadTypeRegistry.playS2C().register(VexPayload.NORMAL, VexPayload.codec(VexPayload.NORMAL));
        PayloadTypeRegistry.playS2C().register(VexPayload.CHAT, VexPayload.codec(VexPayload.CHAT));
        PayloadTypeRegistry.playS2C().register(VexPayload.BASE64, VexPayload.codec(VexPayload.BASE64));
        PayloadTypeRegistry.playS2C().register(VexPayload.BASE64_HUD, VexPayload.codec(VexPayload.BASE64_HUD));

        ClientPlayNetworking.registerGlobalReceiver(VexPayload.NORMAL, (payload, context) -> route(Channel.NORMAL, payload));
        ClientPlayNetworking.registerGlobalReceiver(VexPayload.CHAT, (payload, context) -> route(Channel.CHAT, payload));
        ClientPlayNetworking.registerGlobalReceiver(VexPayload.BASE64, (payload, context) -> route(Channel.BASE64, payload));
        ClientPlayNetworking.registerGlobalReceiver(VexPayload.BASE64_HUD, (payload, context) -> route(Channel.BASE64_HUD, payload));
    }

    private static void route(Channel channel, VexPayload payload) {
        V3Transport transport = V3Transport.current();
        if (transport != null) {
            transport.onPayload(channel, payload.bytes());
        }
    }
}
