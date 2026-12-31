package lk.vexview.neoforge.network;

import lk.vexview.network.V3Transport;
import lk.vexview.core.protocol.v3.Channel;

import lk.vexview.core.protocol.v3.Channel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers the V3 payload channels and routes them to the active transport.
 */
@EventBusSubscriber(modid = "vexview_remake", bus = EventBusSubscriber.Bus.MOD)
public final class VexNetwork {
    private VexNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        // Bukkit plugins register play channels without NeoForge mod negotiation.
        PayloadRegistrar registrar = event.registrar("vexview_remake").versioned("1.0.1").optional();
        registrar.playBidirectional(VexPayload.NORMAL, VexPayload.streamCodec(VexPayload.NORMAL),
                (payload, context) -> route(Channel.NORMAL, payload));
        registrar.playBidirectional(VexPayload.CHAT, VexPayload.streamCodec(VexPayload.CHAT),
                (payload, context) -> route(Channel.CHAT, payload));
        registrar.playBidirectional(VexPayload.BASE64, VexPayload.streamCodec(VexPayload.BASE64),
                (payload, context) -> route(Channel.BASE64, payload));
        registrar.playBidirectional(VexPayload.BASE64_HUD, VexPayload.streamCodec(VexPayload.BASE64_HUD),
                (payload, context) -> route(Channel.BASE64_HUD, payload));
    }

    private static void route(Channel channel, VexPayload payload) {
        V3Transport transport = V3Transport.current();
        if (transport != null) {
            transport.onPayload(channel, payload.bytes());
        }
    }
}
