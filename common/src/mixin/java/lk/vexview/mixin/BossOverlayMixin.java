package lk.vexview.mixin;

import lk.vexview.client.hud.HudRenderer;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public abstract class BossOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void vexview$hideBossBar(CallbackInfo ci) {
        if (!HudRenderer.isVisible("BOSSBAR")) ci.cancel();
    }
}
