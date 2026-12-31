package lk.vexview.neoforge.client.effects;

import lk.vexview.client.effects.LightningEffects;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class LightningEffectsEvents {
    private LightningEffectsEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LightningEffects.tick();
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        LightningEffects.render(event.getGuiGraphics());
    }
}
