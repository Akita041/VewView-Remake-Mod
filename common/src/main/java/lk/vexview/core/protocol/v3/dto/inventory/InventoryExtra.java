package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;

public record InventoryExtra(UUID viewInstanceId, long updateSeq, String style, int page,
                             List<ComponentData> components) {

    public InventoryExtra {
        viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        if (updateSeq < 0L) {
            throw new IllegalArgumentException("updateSeq must be non-negative");
        }
        style = Normalizer.normalize(style == null ? "" : style, Normalizer.Form.NFC);
        if (style.isEmpty() || style.length() > 128) {
            throw new IllegalArgumentException("style is invalid");
        }
        if (page < 0) {
            throw new IllegalArgumentException("page must be non-negative");
        }
        components = List.copyOf(Objects.requireNonNull(components, "components"));
        for (ComponentData component : components) {
            Objects.requireNonNull(component, "component");
        }
    }

    public static InventoryExtra from(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("extra data must be an object");
        }
        JsonObject obj = element.getAsJsonObject();
        UUID viewInstanceId = UUID.fromString(readString(obj, "viewInstanceId"));
        long updateSeq = readLong(obj, "updateSeq");
        String style = readString(obj, "style");
        long page = readLong(obj, "page");
        if (page > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("page exceeds int range");
        }
        JsonElement componentsEl = obj.get("components");
        if (componentsEl == null || !componentsEl.isJsonArray()) {
            throw new IllegalArgumentException("components must be an array");
        }
        List<ComponentData> components = new ArrayList<>();
        for (JsonElement child : componentsEl.getAsJsonArray()) {
            if (child == null || !child.isJsonObject()) {
                throw new IllegalArgumentException("component must be an object");
            }
            JsonObject comp = child.getAsJsonObject();
            JsonElement data = comp.get("data");
            if (data == null || !data.isJsonObject()) {
                throw new IllegalArgumentException("component data must be an object");
            }
            components.add(ComponentData.of(readString(comp, "kind"), readString(comp, "id"), data));
        }
        return new InventoryExtra(viewInstanceId, updateSeq, style, (int) page, components);
    }

    private static String readString(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return el.getAsString();
    }

    private static long readLong(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(field + " must be a number");
        }
        try {
            long value = el.getAsLong();
            if (value < 0L) {
                throw new IllegalArgumentException(field + " must be non-negative");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be an integer", e);
        }
    }
}
