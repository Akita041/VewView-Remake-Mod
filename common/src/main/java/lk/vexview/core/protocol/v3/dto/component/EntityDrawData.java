package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import lk.vexview.core.component.entity.EntityDrawComponent;

public record EntityDrawData(String id, int x, int y, int width, int height, String entityType,
                             double scale, int rotationYaw, int rotationPitch, byte[] nbt, boolean seeMouse)
        implements ComponentData {

    public EntityDrawData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "entity_draw");
        entityType = ComponentJson.emptyIfNull(entityType);
        if (!Double.isFinite(scale) || scale < 0.0) {
            throw new IllegalArgumentException("entity scale must be finite and non-negative");
        }
        nbt = nbt == null ? new byte[0] : nbt.clone();
    }

    @Override public String kind() { return "entity_draw"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("entityType", this.entityType);
        obj.addProperty("scale", BigDecimal.valueOf(this.scale));
        obj.addProperty("rotationYaw", this.rotationYaw);
        obj.addProperty("rotationPitch", this.rotationPitch);
        obj.addProperty("nbt", Base64.getEncoder().encodeToString(this.nbt));
        obj.addProperty("seeMouse", this.seeMouse);
        return obj;
    }

    public EntityDrawComponent toComponent() {
        EntityDrawComponent comp = new EntityDrawComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setEntityType(this.entityType);
        comp.setScale(this.scale);
        comp.setRotationYaw(this.rotationYaw);
        comp.setRotationPitch(this.rotationPitch);
        comp.setNbt(this.nbt);
        comp.setSeeMouse(this.seeMouse);
        return comp;
    }

    public static EntityDrawData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"entity_draw".equals(data.kind()) && !"entitydraw".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not entity_draw: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        byte[] nbt;
        try {
            nbt = Base64.getDecoder().decode(ComponentJson.getString(obj, "nbt", ""));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("entity nbt must be Base64", e);
        }
        return new EntityDrawData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "entityType", ""), ComponentJson.getDouble(obj, "scale", 1.0),
                ComponentJson.getInt(obj, "rotationYaw", 0), ComponentJson.getInt(obj, "rotationPitch", 0),
                nbt, ComponentJson.getBoolean(obj, "seeMouse", false));
    }

    @Override
    public boolean equals(Object candidate) {
        if (this == candidate) {
            return true;
        }
        if (!(candidate instanceof EntityDrawData other)) {
            return false;
        }
        return this.id.equals(other.id) && this.x == other.x && this.y == other.y
                && this.width == other.width && this.height == other.height
                && this.entityType.equals(other.entityType) && Double.compare(this.scale, other.scale) == 0
                && this.rotationYaw == other.rotationYaw && this.rotationPitch == other.rotationPitch
                && Arrays.equals(this.nbt, other.nbt) && this.seeMouse == other.seeMouse;
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(this.id, this.x, this.y, this.width, this.height, this.entityType,
                this.scale, this.rotationYaw, this.rotationPitch, this.seeMouse);
        return result * 31 + Arrays.hashCode(this.nbt);
    }
}
