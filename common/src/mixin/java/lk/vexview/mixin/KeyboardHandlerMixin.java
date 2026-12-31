package lk.vexview.mixin;

import lk.vexview.VexKeyBinding;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), require = 1)
    private void vexview$forwardRawKey(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (window != net.minecraft.client.Minecraft.getInstance().getWindow().getWindow()) return;
        VexKeyBinding.onRawKey(key, scanCode, action);
    }
}
