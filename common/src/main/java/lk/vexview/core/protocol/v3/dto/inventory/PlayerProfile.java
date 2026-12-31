package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record PlayerProfile(UUID id, String name, Map<String, String> properties) {
    private static final Pattern PROPERTY = Pattern.compile("^[a-z][a-z0-9_.-]*$");

    public PlayerProfile {
        id = Objects.requireNonNull(id, "profile id");
        name = InventoryStrings.validate(name);
        if (name.isBlank() || name.length() > 16) {
            throw new IllegalArgumentException("profile name must be 1..16 characters");
        }
        LinkedHashMap<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            String key = InventoryStrings.validate(entry.getKey());
            if (!PROPERTY.matcher(key).matches()) {
                throw new IllegalArgumentException("invalid profile property: " + key);
            }
            out.put(key, InventoryStrings.validate(Objects.requireNonNull(entry.getValue(), "profile property value")));
        }
        properties = Map.copyOf(out);
    }

    @Override
    public Map<String, String> properties() {
        return Map.copyOf(this.properties);
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("id", this.id.toString());
        obj.addProperty("name", this.name);
        JsonObject props = new JsonObject();
        for (Map.Entry<String, String> entry : this.properties.entrySet()) {
            props.addProperty(entry.getKey(), entry.getValue());
        }
        obj.add("properties", props);
        return obj;
    }

    public static PlayerProfile from(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("profile data must be an object");
        }
        JsonObject obj = element.getAsJsonObject();
        for (String field : new String[]{"id", "name", "properties"}) {
            if (!obj.has(field)) {
                throw new IllegalArgumentException("missing profile field: " + field);
            }
        }
        for (String key : obj.keySet()) {
            if (!"id".equals(key) && !"name".equals(key) && !"properties".equals(key)) {
                throw new IllegalArgumentException("unknown profile field: " + key);
            }
        }
        JsonElement idEl = obj.get("id");
        JsonElement nameEl = obj.get("name");
        JsonElement propsEl = obj.get("properties");
        if (!(idEl.isJsonPrimitive() && idEl.getAsJsonPrimitive().isString()
                && nameEl.isJsonPrimitive() && nameEl.getAsJsonPrimitive().isString()
                && propsEl.isJsonObject())) {
            throw new IllegalArgumentException("invalid profile fields");
        }
        UUID id;
        try {
            id = UUID.fromString(idEl.getAsString());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("profile id must be a UUID", e);
        }
        LinkedHashMap<String, String> props = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : propsEl.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("profile property must be a string");
            }
            props.put(entry.getKey(), value.getAsString());
        }
        return new PlayerProfile(id, nameEl.getAsString(), props);
    }
}
