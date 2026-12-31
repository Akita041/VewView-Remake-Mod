package lk.vexview.neoforge;

import lk.vexview.VexKeyBinding;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class VexKeyBindingEvents {
    private VexKeyBindingEvents() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(VexKeyBinding.SCOREBOARD);
        event.register(VexKeyBinding.HUD_CURSOR);
    }
}
