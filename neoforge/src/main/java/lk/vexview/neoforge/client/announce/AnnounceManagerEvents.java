package lk.vexview.neoforge.client.announce;

import lk.vexview.client.announce.AnnounceManager;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class AnnounceManagerEvents {
    private AnnounceManagerEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        AnnounceManager.tick();
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        AnnounceManager.render(event.getGuiGraphics());
    }
}
