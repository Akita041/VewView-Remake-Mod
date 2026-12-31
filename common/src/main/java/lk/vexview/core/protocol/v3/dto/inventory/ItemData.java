package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.UUID;

/**
 * Structured item data carried inside slot/extra components.
 */
public record ItemData(String itemId, int count, Map<String, JsonElement> dataComponents,
                       Map<String, JsonElement> persistentData) {
    private static final Pattern ID = Pattern.compile("^[a-z0-9_.-]+:[a-z0-9_/.-]+$");

    public ItemData {
        itemId = validateItemId(itemId, "itemId");
        if (count <= 0 || count > 99) {
            throw new IllegalArgumentException("item count must be 1..99");
        }
        dataComponents = validateMap(dataComponents, "dataComponents");
        persistentData = validateMap(persistentData, "persistentData");
    }

    @Override
    public Map<String, JsonElement> dataComponents() {
        return copyMap(this.dataComponents, "dataComponents");
    }

    @Override
    public Map<String, JsonElement> persistentData() {
        return copyMap(this.persistentData, "persistentData");
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("itemId", this.itemId);
        obj.addProperty("count", this.count);
        obj.add("dataComponents", mapToObject(this.dataComponents));
        obj.add("persistentData", mapToObject(this.persistentData));
        return obj;
    }

    public static ItemData from(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("item data must be an object");
        }
        JsonObject obj = element.getAsJsonObject();
        requireFields(obj, "itemId", "count", "dataComponents", "persistentData");
        String itemId = readString(obj, "itemId");
        JsonElement countEl = obj.get("count");
        if (!(countEl != null && countEl.isJsonPrimitive() && countEl.getAsJsonPrimitive().isNumber()
                && countEl.getAsString().matches("[1-9][0-9]*"))) {
            throw new IllegalArgumentException("item count must be a positive integer");
        }
        return new ItemData(itemId, Integer.parseInt(countEl.getAsString()),
                readMap(obj, "dataComponents"), readMap(obj, "persistentData"));
    }

    public static byte byteValue(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("persistent BYTE must be a typed object");
        }
        JsonObject obj = element.getAsJsonObject();
        requireFields(obj, "type", "value");
        if (!"byte".equals(readString(obj, "type"))) {
            throw new IllegalArgumentException("unsupported persistent data type");
        }
        int value = readInt(obj.get("value"));
        if (value < -128 || value > 127) {
            throw new IllegalArgumentException("persistent BYTE is out of range");
        }
        return (byte) value;
    }

    private static int readInt(JsonElement element) {
        if (!(element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()
                && element.getAsString().matches("-?(0|[1-9][0-9]*)"))) {
            throw new IllegalArgumentException("persistent INTEGER must be an integer");
        }
        try {
            return Integer.parseInt(element.getAsString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("persistent INTEGER is out of range", e);
        }
    }

    private static void validatePersistent(JsonElement element) {
        if (element != null && element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isString() || primitive.isBoolean()) {
                return;
            }
            if (primitive.isNumber()) {
                readInt(element);
                return;
            }
        }
        byteValue(element);
    }

    private static String validateItemId(String value, String field) {
        if (!ID.matcher(InventoryStrings.validate(value)).matches()) {
            throw new IllegalArgumentException(field + " must be a lowercase namespaced ID");
        }
        return InventoryStrings.validate(value);
    }

    private static Map<String, JsonElement> validateMap(Map<String, JsonElement> map, String field) {
        if (map == null) {
            throw new IllegalArgumentException(field + " must not be null");
        }
        LinkedHashMap<String, JsonElement> out = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : map.entrySet()) {
            if ("persistentData".equals(field)) {
                validatePersistent(entry.getValue());
            }
            String key = validateItemId(entry.getKey(), field + " key");
            if (out.put(key, Objects.requireNonNull(entry.getValue(), field + " value").deepCopy()) != null) {
                throw new IllegalArgumentException("duplicate " + field + " key: " + key);
            }
        }
        return Map.copyOf(out);
    }

    private static Map<String, JsonElement> copyMap(Map<String, JsonElement> map, String field) {
        LinkedHashMap<String, JsonElement> out = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : map.entrySet()) {
            out.put(entry.getKey(), entry.getValue().deepCopy());
        }
        return Map.copyOf(out);
    }

    private static JsonObject mapToObject(Map<String, JsonElement> map) {
        JsonObject obj = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : map.entrySet()) {
            obj.add(entry.getKey(), entry.getValue().deepCopy());
        }
        return obj;
    }

    private static Map<String, JsonElement> readMap(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonObject()) {
            throw new IllegalArgumentException(field + " must be an object");
        }
        LinkedHashMap<String, JsonElement> out = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : el.getAsJsonObject().entrySet()) {
            out.put(entry.getKey(), entry.getValue());
        }
        return out;
    }

    private static String readString(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return el.getAsString();
    }

    private static void requireFields(JsonObject obj, String... fields) {
        for (String field : fields) {
            if (!obj.has(field)) {
                throw new IllegalArgumentException("missing item field: " + field);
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
                throw new IllegalArgumentException("unknown item field: " + key);
            }
        }
    }
}
