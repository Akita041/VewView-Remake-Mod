package lk.vexview.client;

import lk.vexview.client.announce.AnnounceManager;
import lk.vexview.client.chat.ChatScreen;
import lk.vexview.client.effects.LightningEffects;
import lk.vexview.client.effects.ParticleEffects;
import lk.vexview.client.flowview.FlowView;
import lk.vexview.client.guide.GuideScreen;
import lk.vexview.client.gui.action.GuiStreamAssembler;
import lk.vexview.client.gui.renderer.Base64ImageRenderer;
import lk.vexview.client.gui.renderer.GifImageRenderer;
import lk.vexview.client.hud.HudImageManager;
import lk.vexview.client.hud.HudRenderer;
import lk.vexview.client.potion.PotionManager;
import lk.vexview.client.resource.TextureManager;
import lk.vexview.client.scoreboard.ScoreboardRenderer;
import lk.vexview.client.tag.TagManager;
import lk.vexview.client.tag.TagRenderHook;

/**
 * Resets all client-side feature state (called on logout/disconnect).
 */
public final class ClientInit {
    private ClientInit() {
    }

    public static void resetAll() {
        lk.vexview.client.chat.ChatOverlayLog.clear();
        GuiStreamAssembler.reset();
        HudRenderer.reset();
        TagRenderHook.reset();
        TagManager.clear();
        HudImageManager.reset();
        Base64ImageRenderer.clear();
        ChatScreen.clear();
        FlowView.clear();
        AnnounceManager.clear();
        ScoreboardRenderer.clear();
        LightningEffects.clear();
        ParticleEffects.clear();
        PotionManager.clear();
        GifImageRenderer.clear();
        GuideScreen.clear();
        TextureManager.reset();
    }
}
