package lk.vexview.client.effects;

import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Screen-space shake particles.
 */
public class ParticleEffects {
    private static final Random RANDOM = new Random();
    private static float offsetX;
    private static float offsetY;
    private static final List<Effect> EFFECTS = new CopyOnWriteArrayList<>();

    private ParticleEffects() {
    }

    public static void clear() {
        EFFECTS.clear();
        offsetX = 0.0f;
        offsetY = 0.0f;
    }

    public static void render(GuiGraphics graphics) {
        if (EFFECTS.isEmpty()) {
            offsetX = 0.0f;
            offsetY = 0.0f;
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        float intensity = 0.0f;
        for (Effect effect : EFFECTS) {
            if (effect.isActive()) {
                intensity = Math.max(intensity, effect.intensity());
            }
        }
        if (intensity > 0.0f) {
            offsetX = (RANDOM.nextFloat() - 0.5f) * 2.0f * intensity;
            offsetY = (RANDOM.nextFloat() - 0.5f) * 2.0f * intensity;
        } else {
            offsetX = 0.0f;
            offsetY = 0.0f;
        }
        boolean shaking = EFFECTS.stream().anyMatch(Effect::isActive);
        if (shaking) {
            graphics.pose().pushPose();
            graphics.pose().translate(offsetX, offsetY, 0.0f);
        }
        for (Effect effect : EFFECTS) {
            effect.render(graphics);
        }
        if (shaking) {
            graphics.pose().popPose();
        }
        EFFECTS.removeIf(effect -> !effect.isActive());
    }

    private static final class Effect {
        float intensity() {
            return 0.0f;
        }

        boolean isActive() {
            return false;
        }

        void render(GuiGraphics graphics) {
        }
    }
}
