package lk.vexview.neoforge.client.hud;

import lk.vexview.client.hud.HudImageManager;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class HudImageManagerEvents {
    private HudImageManagerEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        HudImageManager.tick();
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        HudImageManager.render(event.getGuiGraphics());
    }
}
