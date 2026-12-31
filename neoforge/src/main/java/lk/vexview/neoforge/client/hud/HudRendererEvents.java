package lk.vexview.neoforge.client.hud;

import lk.vexview.client.hud.HudRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class HudRendererEvents {
    private HudRendererEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        HudRenderer.tick();
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        HudRenderer.render(event.getGuiGraphics());
    }
}
