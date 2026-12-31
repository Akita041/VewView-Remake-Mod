package lk.vexview.client.tag;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.Map;
import lk.vexview.core.component.AbstractComponent;
import lk.vexview.client.gui.renderer.ComponentRenderer;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;
import lk.vexview.core.protocol.v3.dto.component.ComponentFactory;
import lk.vexview.core.protocol.v3.dto.visual.TagData;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3fc;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

public final class TagManager {
    private static final Map<Key, Entry> TAGS = new LinkedHashMap<>();

    private TagManager() {
    }

    public static void handle(boolean world, String subType, JsonObject data) {
        switch (subType) {
            case "add" -> {
                TagData tag = TagData.from(data);
                AbstractComponent component = ComponentFactory.create(tag.component());
                if (component != null) {
                    TAGS.put(new Key(world, tag.scope(), tag.component().id()), new Entry(tag, component));
                }
            }
            case "remove" -> TAGS.remove(new Key(world, str(data, "scope"), str(data, "id")));
            case "clear" -> TAGS.keySet().removeIf(key -> key.world() == world);
            default -> throw new IllegalArgumentException("unsupported tag subtype: " + subType);
        }
    }

    private static String str(JsonObject obj, String field) {
        if (!(obj.has(field) && obj.get(field).isJsonPrimitive() && obj.getAsJsonPrimitive(field).isString())) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return obj.get(field).getAsString();
    }

    static void render(PoseStack poseStack, Camera camera) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || TAGS.isEmpty()) {
            return;
        }
        GuiGraphics graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
        for (Map.Entry<Key, Entry> tagEntry : TAGS.entrySet()) {
            Key key = tagEntry.getKey();
            Entry entry = tagEntry.getValue();
            TagData tag = entry.tag;
            Player target = null;
            if (!key.world()) {
                for (Player player : minecraft.level.players()) {
                    if (key.scope().equals(player.getGameProfile().getName())
                            || key.scope().equals(player.getUUID().toString())) {
                        target = player;
                        break;
                    }
                }
                if (target == null || !tag.direction().playerCanSee() && target == minecraft.player) {
                    continue;
                }
            }
            double x = tag.x() + (target == null ? 0.0 : target.getX()) - camera.getPosition().x;
            double y = tag.y() + (target == null ? 0.0 : target.getY()) - camera.getPosition().y;
            double z = tag.z() + (target == null ? 0.0 : target.getZ()) - camera.getPosition().z;
            if (x * x + y * y + z * z > 4096.0) {
                continue;
            }
            PoseStack pose = graphics.pose();
            pose.pushPose();
            pose.last().pose().set(poseStack.last().pose());
            pose.last().normal().set(poseStack.last().normal());
            pose.translate(x, y, z);
            TagData.Direction dir = tag.direction();
            if (!dir.forPlayer()) {
                pose.mulPose(camera.rotation());
            } else if (target != null) {
                pose.mulPose(new Quaternionf().rotateY((float) Math.toRadians(-target.getYRot())));
            }
            pose.mulPose(new Quaternionf().rotationXYZ((float) Math.toRadians(dir.angleX()),
                    (float) Math.toRadians(dir.angleY()), (float) Math.toRadians(dir.angleZ())));
            int width = ComponentRenderer.width(entry.component);
            int height = ComponentRenderer.height(entry.component);
            float sx = tag.worldWidth() > 0.0f && width > 0 ? tag.worldWidth() / (float) width : 0.025f;
            float sy = tag.worldHeight() > 0.0f && height > 0 ? tag.worldHeight() / (float) height : 0.025f;
            pose.scale(sx, -sy, 0.025f);
            if (tag.background()) {
                graphics.fill(-2, -2, width + 2, height + 2, 0x40000000);
            }
            ComponentRenderer.render(graphics, entry.component, 0, 0);
            graphics.flush();
            pose.popPose();
        }
    }

    public static void clear() {
        TAGS.clear();
    }

    private record Key(boolean world, String scope, String id) {
    }

    private record Entry(TagData tag, AbstractComponent component) {
    }
}
