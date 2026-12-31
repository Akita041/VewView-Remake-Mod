package lk.vexview.neoforge.client.flowview;

import lk.vexview.client.flowview.FlowView;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class FlowViewEvents {
    private FlowViewEvents() {
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        FlowView.render(event.getGuiGraphics());
    }
}
