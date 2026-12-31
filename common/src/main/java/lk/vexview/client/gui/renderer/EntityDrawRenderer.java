package lk.vexview.client.gui.renderer;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import lk.vexview.core.component.entity.EntityDrawComponent;

public final class EntityDrawRenderer {
    private static final byte[] EMPTY = new byte[0];
    private static final Map<EntityDrawComponent, Cache> CACHE = new WeakHashMap<>();

    private EntityDrawRenderer() {
    }

    public static void render(GuiGraphics graphics, EntityDrawComponent entity, int mouseX, int mouseY) {
        int x = entity.getX();
        int y = entity.getY();
        int width = entity.getWidth() > 0 ? entity.getWidth() : 50;
        int height = entity.getHeight() > 0 ? entity.getHeight() : 80;
        int cx = x + width / 2;
        int cy = y + height;
        float scale = (float) (entity.getScale() > 0.0 ? entity.getScale() : 30.0);
        try {
            ClientLevel level = Minecraft.getInstance().level;
            String type = entity.getEntityType();
            Object living = null;
            if (level != null && type != null && !type.isBlank()) {
                byte[] nbt = entity.getNbt();
                if (nbt == null) {
                    nbt = EMPTY;
                }
                Cache cache = CACHE.get(entity);
                if (cache != null && cache.matches(level, type, nbt)) {
                    living = cache.entity;
                } else {
                    ResourceLocation id = ResourceLocation.tryParse(type);
                    EntityType<?> entityType = id == null ? null : BuiltInRegistries.ENTITY_TYPE.get(id);
                    if (entityType != null) {
                        var created = entityType.create(level);
                        if (created instanceof LivingEntity livingEntity) {
                            CompoundTag tag = readNbt(nbt);
                            if (tag != null) {
                                livingEntity.load(tag);
                            }
                            CACHE.put(entity, new Cache(level, type, nbt, livingEntity));
                            living = livingEntity;
                        }
                    }
                }
            }
            if (living != null) {
                float yaw = entity.getRotationYaw();
                float pitch = entity.getRotationPitch();
                if (entity.isSeeMouse()) {
                    yaw = (float) Math.toDegrees(Math.atan2((double) (mouseX - cx) / 40.0, scale / 2.0f));
                    pitch = (float) Math.toDegrees(-Math.atan2((double) (mouseY - (cy - height / 2)) / 40.0, scale / 2.0f));
                }
                Quaternionf rotation = new Quaternionf().rotateY((float) Math.toRadians(yaw)).rotateX((float) Math.toRadians(pitch));
                InventoryScreen.renderEntityInInventory(graphics, cx, cy, scale, new Vector3f(), rotation,
                        new Quaternionf().rotateZ((float) Math.PI), (LivingEntity) living);
                return;
            }
        } catch (RuntimeException ignored) {
        }
        graphics.fill(x, y, x + width, y + height, -12294588);
        graphics.drawCenteredString(Minecraft.getInstance().font, "Entity", cx, y + height / 2 - 4, -1);
    }

    private static CompoundTag readNbt(byte[] data) {
        if (data == null || data.length == 0 || data.length > 65536) {
            return null;
        }
        try (ByteArrayInputStream in = new ByteArrayInputStream(data)) {
            return NbtIo.readCompressed(in, NbtAccounter.create(65536L));
        } catch (Exception e) {
            return null;
        }
    }

    private static final class Cache {
        final ClientLevel level;
        final String type;
        final byte[] nbt;
        final LivingEntity entity;

        Cache(ClientLevel level, String type, byte[] nbt, LivingEntity entity) {
            this.level = level;
            this.type = type;
            this.nbt = nbt.clone();
            this.entity = entity;
        }

        boolean matches(ClientLevel level, String type, byte[] nbt) {
            return this.level == level && this.type.equals(type) && Arrays.equals(this.nbt, nbt);
        }
    }
}
