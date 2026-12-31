package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class ComponentLayout {
    private ComponentLayout() {
    }

    public static int resolve(int coordinate, int size, int extent) {
        if (size < 0 || extent < 0) {
            throw new IllegalArgumentException("coordinate extents must be non-negative");
        }
        if (coordinate == -1) {
            return (extent - size) / 2;
        }
        return coordinate;
    }

    public static ComponentData layout(ComponentData component, int containerWidth, int containerHeight) {
        if (component == null) {
            throw new IllegalArgumentException("component must not be null");
        }
        if (containerWidth < 0 || containerHeight < 0) {
            throw new IllegalArgumentException("component container bounds must be non-negative");
        }
        JsonElement element = component.payload();
        if (element == null || !element.isJsonObject()) {
            return component;
        }
        JsonObject obj = element.getAsJsonObject().deepCopy();
        int width = readInt(obj, "width", 0);
        int height = readInt(obj, "height", 0);
        resolve(obj, "x", width, containerWidth);
        resolve(obj, "y", height, containerHeight);
        if ("list".equals(component.kind()) || "scrolling_list".equals(component.kind()) || "slt".equals(component.kind())) {
            JsonElement children = obj.get("children");
            if (children != null && children.isJsonArray()) {
                for (JsonElement child : children.getAsJsonArray()) {
                    if (!child.isJsonObject()) {
                        continue;
                    }
                    JsonObject childObj = child.getAsJsonObject();
                    JsonElement kind = childObj.get("kind");
                    JsonElement id = childObj.get("id");
                    JsonElement data = childObj.get("data");
                    if (kind == null || id == null || data == null || !kind.isJsonPrimitive()
                            || !id.isJsonPrimitive() || !kind.getAsJsonPrimitive().isString()
                            || !id.getAsJsonPrimitive().isString()) {
                        continue;
                    }
                    ComponentData nested = ComponentData.of(kind.getAsString(), id.getAsString(), data);
                    nested = layout(nested, width, height);
                    childObj.add("data", nested.payload());
                }
            }
        }
        return ComponentData.of(component.kind(), component.id(), obj);
    }

    private static void resolve(JsonObject obj, String key, int size, int extent) {
        if (!(obj.has(key) && obj.get(key).isJsonPrimitive() && obj.get(key).getAsJsonPrimitive().isNumber())) {
            return;
        }
        if (obj.get(key).getAsInt() == -1) {
            obj.addProperty(key, resolve(-1, Math.max(0, size), extent));
        }
    }

    private static int readInt(JsonObject obj, String key, int def) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            return 0;
        }
        return el.getAsInt();
    }
}
