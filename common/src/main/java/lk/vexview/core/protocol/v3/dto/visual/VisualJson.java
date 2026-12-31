package lk.vexview.core.protocol.v3.dto.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Objects;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;

final class VisualJson {
    private static final String[] COMPONENT_FIELDS = new String[]{"kind", "id", "data"};

    private VisualJson() {
    }

    static void requireFields(JsonObject obj, String... fields) {
        if (obj == null) {
            throw new IllegalArgumentException("visual data must be an object");
        }
        for (String field : fields) {
            if (!obj.has(field)) {
                throw new IllegalArgumentException("missing visual field: " + field);
            }
        }
        for (String key : obj.keySet()) {
            boolean known = false;
            for (String field : fields) {
                if (field.equals(key)) {
                    known = true;
                    break;
                }
            }
            if (!known) {
                throw new IllegalArgumentException("unknown visual field: " + key);
            }
        }
    }

    static JsonObject asObject(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonObject()) {
            throw new IllegalArgumentException(field + " must be an object");
        }
        return el.getAsJsonObject();
    }

    static String readString(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return el.getAsString();
    }

    static boolean readBoolean(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(field + " must be a boolean");
        }
        return el.getAsBoolean();
    }

    static BigDecimal readDecimal(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(field + " must be a number");
        }
        try {
            return el.getAsBigDecimal();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a finite decimal", e);
        }
    }

    static int readInt(JsonObject obj, String field) {
        try {
            return readDecimal(obj, field).intValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(field + " must be a 32-bit integer", e);
        }
    }

    static double finite(double value, String field) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(field + " must be finite");
        }
        return value;
    }

    static ComponentData normalizeComponent(ComponentData component) {
        Objects.requireNonNull(component, "component");
        if (component instanceof ComponentData.Impl) {
            return component;
        }
        return ComponentData.of(component.kind(), component.id(), component.payload());
    }

    static ComponentData readComponent(JsonObject obj) {
        JsonObject comp = asObject(obj, "component");
        requireFields(comp, COMPONENT_FIELDS);
        return ComponentData.of(readString(comp, "kind"), readString(comp, "id"), asObject(comp, "data"));
    }
}
