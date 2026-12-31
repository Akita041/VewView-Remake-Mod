package lk.vexview.neoforge.network;

import lk.vexview.network.NetManager;
import lk.vexview.client.ClientInit;

import lk.vexview.client.ClientInit;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * NeoForge connection lifecycle events for the V3 network facade.
 */
@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class NetManagerEvents {
    private NetManagerEvents() {
    }

    @SubscribeEvent
    public static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        NetManager.init();
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        NetManager.disconnect();
    }

    @SubscribeEvent
    public static void onClientLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientInit.resetAll();
        }
    }
}
