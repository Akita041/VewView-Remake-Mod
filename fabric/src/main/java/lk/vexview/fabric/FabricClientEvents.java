package lk.vexview.fabric;

import lk.vexview.client.announce.AnnounceManager;
import lk.vexview.client.effects.LightningEffects;
import lk.vexview.client.effects.ParticleEffects;
import lk.vexview.client.flowview.FlowView;
import lk.vexview.client.gamemenu.GameMenuScreen;
import lk.vexview.client.hud.HudImageManager;
import lk.vexview.client.hud.HudRenderer;
import lk.vexview.client.perf.RenderPerf;
import lk.vexview.client.potion.PotionManager;
import lk.vexview.client.scoreboard.ScoreboardRenderer;
import lk.vexview.client.tag.TagRenderHook;
import lk.vexview.network.NetManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;

/**
 * Maps NeoForge event subscriptions to Fabric client callbacks.
 */
public final class FabricClientEvents {
    private FabricClientEvents() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AnnounceManager.tick();
            LightningEffects.tick();
            PotionManager.tick();
            HudImageManager.tick();
            HudRenderer.tick();
            ScoreboardRenderer.tick();
        });

        HudRenderCallback.EVENT.register((graphics, tickDelta) -> {
            RenderPerf.renderFrame();
            AnnounceManager.render(graphics);
            LightningEffects.render(graphics);
            ParticleEffects.render(graphics);
            FlowView.render(graphics);
            HudImageManager.render(graphics);
            HudRenderer.render(graphics);
            ScoreboardRenderer.render(graphics);
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> TagRenderHook.renderWorld());

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            Screen replacement = GameMenuScreen.tryOpenOnPause(screen);
            if (replacement != null) {
                client.setScreen(replacement);
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            NetManager.init();
            RenderPerf.recordJoin();
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> NetManager.disconnect());
    }
}
