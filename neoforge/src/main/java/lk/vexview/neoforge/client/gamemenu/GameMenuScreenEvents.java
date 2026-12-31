package lk.vexview.neoforge.client.gamemenu;

import lk.vexview.client.gamemenu.GameMenuScreen;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = "vexview_remake", value = Dist.CLIENT)
public class GameMenuScreenEvents {
    private GameMenuScreenEvents() {
    }

    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Opening event) {
        Screen replacement = GameMenuScreen.tryOpenOnPause(event.getNewScreen());
        if (replacement != null) {
            event.setNewScreen(replacement);
        }
    }
}
