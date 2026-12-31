package lk.vexview.client.effects;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import org.joml.Matrix4f;

/**
 * Spawns and renders lightning-bolt effects.
 */
public class LightningEffects {
    private static final Random RANDOM = new Random();
    private static final List<Bolt> BOLTS = new CopyOnWriteArrayList<>();
    private static final List<String> PENDING = new CopyOnWriteArrayList<>();

    private LightningEffects() {
    }

    public static void clear() {
        BOLTS.clear();
        PENDING.clear();
    }

    public static void apply(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        if (data.trim().startsWith("{")) {
            try {
                double x = readDouble(data, "x", 0.0);
                double y = readDouble(data, "y", 0.0);
                double z = readDouble(data, "z", 0.0);
                int segments = readInt(data, "segments", 8);
                int life = readInt(data, "life", 20);
                int color = readInt(data, "color", 0xFFFFFF);
                BOLTS.add(new Bolt(x, y, z, segments, life, color));
                return;
            } catch (Exception ignored) {
            }
        }
        PENDING.add(data);
    }

    public static void tick() {
        if (!PENDING.isEmpty()) {
            for (String data : new ArrayList<>(PENDING)) {
                if (spawnWorldLightning(data)) {
                    PENDING.remove(data);
                }
            }
        }
    }

    private static double readDouble(String text, String field, double def) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(-?\\d+\\.?\\d*)").matcher(text);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }
        return 0.0;
    }

    private static int readInt(String text, String field, int def) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(-?\\d+)").matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return def;
    }

    private static boolean spawnWorldLightning(String data) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return false;
        }
        try {
            String[] parts = data.split(",");
            if (parts.length >= 3) {
                double x = Double.parseDouble(parts[0]);
                double y = Double.parseDouble(parts[1]);
                double z = Double.parseDouble(parts[2]);
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(minecraft.level);
                if (bolt != null) {
                    bolt.setPos(x, y, z);
                    minecraft.level.addFreshEntity(bolt);
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, double x, double y, double z,
                               int red, int green, int blue, int alpha) {
        consumer.addVertex(matrix, (float) x, (float) y, (float) z).setColor(red, green, blue, alpha);
    }

    public static void render(GuiGraphics graphics) {
        if (BOLTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        for (Bolt bolt : BOLTS) {
            if (bolt.life <= 0) {
                continue;
            }
            int segments = bolt.segments;
            if (segments > 0) {
                PoseStack pose = graphics.pose();
                pose.pushPose();
                pose.translate(bolt.x, bolt.y, bolt.z);
                Matrix4f matrix = pose.last().pose();
                VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.lightning());
                double px = 0.0;
                double py = 0.0;
                for (int i = 0; i < segments; i++) {
                    double nextY = py + 10.0;
                    double spread = 6.0 + (double) i * 1.5;
                    double nextX = px + (RANDOM.nextDouble() - 0.5) * 2.0 * spread;
                    vertex(consumer, matrix, px - 1.0, py, 0.0, 180, 220, 255, 200);
                    vertex(consumer, matrix, px + 1.0, py, 0.0, 180, 220, 255, 200);
                    vertex(consumer, matrix, nextX + 1.0, nextY, 0.0, 180, 220, 255, 200);
                    vertex(consumer, matrix, nextX - 1.0, nextY, 0.0, 180, 220, 255, 200);
                    vertex(consumer, matrix, px - 0.3, py, 0.01, 255, 255, 255, 255);
                    vertex(consumer, matrix, px + 0.3, py, 0.01, 255, 255, 255, 255);
                    vertex(consumer, matrix, nextX + 0.3, nextY, 0.01, 255, 255, 255, 255);
                    vertex(consumer, matrix, nextX - 0.3, nextY, 0.01, 255, 255, 255, 255);
                    px = nextX;
                    py = nextY;
                }
                pose.popPose();
            }
            bolt.life--;
        }
        BOLTS.removeIf(bolt -> bolt.life <= 0);
    }

    private static final class Bolt {
        final double x;
        final double y;
        final double z;
        final int segments;
        int life;
        private final int color;

        Bolt(double x, double y, double z, int segments, int life, int color) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.segments = segments;
            this.life = life;
            this.color = color;
        }
    }
}
