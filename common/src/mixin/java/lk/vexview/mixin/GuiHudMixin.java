package lk.vexview.mixin;

import lk.vexview.client.hud.HudRenderer;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiHudMixin {
    @Inject(method = "renderHearts", at = @At("HEAD"), cancellable = true, require = 1)
    private void vexview$hideHealth(CallbackInfo ci) {
        if (!HudRenderer.isVisible("HEALTH")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true, require = 1)
    private void vexview$hideExperienceBar(CallbackInfo ci) {
        if (!HudRenderer.isVisible("EXP")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderExperienceLevel", at = @At("HEAD"), cancellable = true, require = 1)
    private void vexview$hideExperienceLevel(CallbackInfo ci) {
        if (!HudRenderer.isVisible("EXP")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderFood", at = @At("HEAD"), cancellable = true, require = 1)
    private void vexview$hideHunger(CallbackInfo ci) {
        if (!HudRenderer.isVisible("HUNGER")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true, require = 1)
    private void vexview$hideHotbar(CallbackInfo ci) {
        if (!HudRenderer.isVisible("HOTBAR")) {
            ci.cancel();
        }
    }

    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true, require = 1)
    private static void vexview$hideArmor(CallbackInfo ci) {
        if (!HudRenderer.isVisible("ARMOR")) {
            ci.cancel();
        }
    }

}
