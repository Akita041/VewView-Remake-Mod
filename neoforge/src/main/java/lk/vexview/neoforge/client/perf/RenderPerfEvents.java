package lk.vexview.neoforge.client.perf;

import lk.vexview.client.perf.RenderPerf;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class RenderPerfEvents {
    private RenderPerfEvents() {
    }

    @SubscribeEvent
    public static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        RenderPerf.recordJoin();
    }

    @SubscribeEvent
    public static void onRender(RenderFrameEvent.Post event) {
        RenderPerf.renderFrame();
    }
}
