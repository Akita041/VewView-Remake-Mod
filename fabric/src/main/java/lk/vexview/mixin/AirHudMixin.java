package lk.vexview.mixin;

import lk.vexview.client.hud.HudRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class)
public abstract class AirHudMixin {
    @Redirect(method = "renderPlayerHealth", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"),
            require = 2)
    private void vexview$hideOxygen(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        if (HudRenderer.isVisible("OXYGEN")) {
            graphics.blitSprite(sprite, x, y, width, height);
        }
    }
}
