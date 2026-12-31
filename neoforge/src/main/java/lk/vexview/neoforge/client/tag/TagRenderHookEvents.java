package lk.vexview.neoforge.client.tag;

import lk.vexview.client.tag.TagRenderHook;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class TagRenderHookEvents {
    private TagRenderHookEvents() {
    }

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        TagRenderHook.renderWorld();
    }
}
