package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import lk.vexview.core.component.SlotComponent;
import lk.vexview.core.protocol.v3.dto.inventory.ItemData;

public record SlotData(String id, int x, int y, int width, int height, int slotIndex, boolean dragIn,
                       boolean dragOut, String itemId, byte[] itemBytes, boolean takeBackOnClose,
                       ItemData itemData) implements ComponentData {

    public SlotData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "slot");
        if (slotIndex < 0) {
            throw new IllegalArgumentException("slot index must be non-negative");
        }
        if (itemData != null) {
            itemId = itemData.itemId();
            itemBytes = new byte[0];
        }
        itemId = ComponentJson.emptyIfNull(itemId);
        itemBytes = itemBytes == null ? new byte[0] : itemBytes.clone();
    }

    @Override public String kind() { return "slot"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("slotIndex", this.slotIndex);
        obj.addProperty("dragIn", this.dragIn);
        obj.addProperty("dragOut", this.dragOut);
        if (!(this.itemData != null || this.itemId.isEmpty() && this.itemBytes.length <= 0)) {
            obj.addProperty("itemId", this.itemId);
            obj.addProperty("itemBytes", Base64.getEncoder().encodeToString(this.itemBytes));
        } else {
            obj.add("item", this.itemData == null ? JsonNull.INSTANCE : this.itemData.toJson());
        }
        obj.addProperty("takeBackOnClose", this.takeBackOnClose);
        return obj;
    }

    public SlotComponent toComponent() {
        SlotComponent comp = new SlotComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setSlotIndex(this.slotIndex);
        comp.setDragIn(this.dragIn);
        comp.setDragOut(this.dragOut);
        if (this.itemData == null) {
            comp.setItemId(this.itemId);
            comp.setItemBytes(this.itemBytes);
        } else {
            comp.setItemData(this.itemData);
        }
        comp.setTakeBackOnClose(this.takeBackOnClose);
        return comp;
    }

    public static SlotData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"slot".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not slot: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        byte[] itemBytes;
        try {
            itemBytes = obj.has("item") ? new byte[0]
                    : Base64.getDecoder().decode(ComponentJson.getString(obj, "itemBytes", ""));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("slot itemBytes must be Base64", e);
        }
        ItemData itemData = obj.has("item") && !obj.get("item").isJsonNull() ? ItemData.from(obj.get("item")) : null;
        return new SlotData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getInt(obj, "slotIndex", 0), ComponentJson.getBoolean(obj, "dragIn", false),
                ComponentJson.getBoolean(obj, "dragOut", false),
                obj.has("item") ? "" : ComponentJson.getString(obj, "itemId", ""), itemBytes,
                ComponentJson.getBoolean(obj, "takeBackOnClose", false), itemData);
    }

    @Override
    public boolean equals(Object candidate) {
        if (this == candidate) {
            return true;
        }
        if (!(candidate instanceof SlotData other)) {
            return false;
        }
        return this.id.equals(other.id) && this.x == other.x && this.y == other.y
                && this.width == other.width && this.height == other.height && this.slotIndex == other.slotIndex
                && this.dragIn == other.dragIn && this.dragOut == other.dragOut
                && this.itemId.equals(other.itemId) && Arrays.equals(this.itemBytes, other.itemBytes)
                && this.takeBackOnClose == other.takeBackOnClose && Objects.equals(this.itemData, other.itemData);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(this.id, this.x, this.y, this.width, this.height, this.slotIndex,
                this.dragIn, this.dragOut, this.itemId, this.takeBackOnClose, this.itemData);
        return result * 31 + Arrays.hashCode(this.itemBytes);
    }
}
