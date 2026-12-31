package lk.vexview.mixin;

import lk.vexview.client.chat.ChatOverlayLog;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatCaptureMixin {
    @Inject(method = "addMessageToQueue", at = @At("HEAD"), require = 1)
    private void vexview$captureChat(GuiMessage message, CallbackInfo ci) {
        if (message != null) {
            ChatOverlayLog.add(message.content());
        }
    }
}
