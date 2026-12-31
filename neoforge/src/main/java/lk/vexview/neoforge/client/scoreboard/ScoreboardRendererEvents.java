package lk.vexview.neoforge.client.scoreboard;

import lk.vexview.client.scoreboard.ScoreboardRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class ScoreboardRendererEvents {
    private ScoreboardRendererEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ScoreboardRenderer.tick();
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        ScoreboardRenderer.render(event.getGuiGraphics());
    }
}
