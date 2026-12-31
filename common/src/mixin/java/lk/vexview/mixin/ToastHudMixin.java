package lk.vexview.mixin;

import lk.vexview.client.gui.GuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastComponent.class)
public abstract class ToastHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 1)
    private void vexview$hideToastsOnLogin(GuiGraphics graphics, CallbackInfo ci) {
        if (Minecraft.getInstance().screen instanceof GuiScreen screen && screen.hidesToasts()) {
            ci.cancel();
        }
    }
}
