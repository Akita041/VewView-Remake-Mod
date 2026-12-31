package lk.vexview.neoforge.client.potion;

import lk.vexview.client.potion.PotionManager;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class PotionManagerEvents {
    private PotionManagerEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        PotionManager.tick();
    }
}
