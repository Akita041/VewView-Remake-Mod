package lk.vexview.neoforge.client.effects;

import lk.vexview.client.effects.ParticleEffects;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class ParticleEffectsEvents {
    private ParticleEffectsEvents() {
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        ParticleEffects.render(event.getGuiGraphics());
    }
}
