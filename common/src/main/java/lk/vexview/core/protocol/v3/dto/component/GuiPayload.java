package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record GuiPayload(UUID viewInstanceId, GuiMetadata metadata, List<ComponentData> components) {
    private static final Gson GSON = new Gson();
    private static final Pattern NUMBER = Pattern.compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?");

    public GuiPayload {
        viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        metadata = Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(components, "components");
        List<ComponentData> list = new ArrayList<>(components.size());
        HashSet<String> ids = new HashSet<>();
        for (ComponentData component : components) {
            if (component == null) {
                throw new IllegalArgumentException("components must not contain null");
            }
            ComponentData copy = ComponentData.of(component.kind(), component.id(), component.payload());
            String id = ComponentData.validateId(copy.id());
            if (!ids.add(id)) {
                throw new IllegalArgumentException("duplicate component id: " + id);
            }
            list.add(copy);
        }
        components = List.copyOf(list);
    }

    public static GuiPayload from(String json) {
        if (json == null || json.isEmpty() || json.charAt(0) == '﻿') {
            throw new IllegalArgumentException("GUI JSON is empty or contains a BOM");
        }
        JsonElement element;
        try {
            JsonReader reader = new JsonReader(new StringReader(json));
            reader.setLenient(false);
            element = GSON.getAdapter(JsonElement.class).read(reader);
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException("trailing JSON tokens");
            }
        } catch (RuntimeException | IOException e) {
            throw new IllegalArgumentException("malformed GUI JSON; legacy delimiter payloads are not accepted", e);
        }
        validateDeep(element);
        return from(element);
    }

    public static GuiPayload from(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("GUI open data must be a JSON object; legacy delimiter payloads are not accepted");
        }
        validateDeep(element);
        JsonObject obj = element.getAsJsonObject();
        UUID viewInstanceId;
        try {
            viewInstanceId = UUID.fromString(readString(obj, "viewInstanceId"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("viewInstanceId must be a UUID", e);
        }
        JsonElement metadataEl = require(obj, "metadata");
        JsonElement componentsEl = require(obj, "components");
        if (!componentsEl.isJsonArray()) {
            throw new IllegalArgumentException("components must be a JSON array");
        }
        List<ComponentData> components = new ArrayList<>();
        for (JsonElement child : componentsEl.getAsJsonArray()) {
            if (!child.isJsonObject()) {
                throw new IllegalArgumentException("component must be a JSON object");
            }
            JsonObject childObj = child.getAsJsonObject();
            String kind = readString(childObj, "kind");
            String id = readString(childObj, "id");
            JsonElement data = childObj.has("data") ? childObj.get("data") : new JsonObject();
            components.add(ComponentData.of(kind, id, data));
        }
        return new GuiPayload(viewInstanceId, GuiMetadata.from(metadataEl), components);
    }

    private static JsonElement require(JsonObject obj, String field) {
        if (!obj.has(field)) {
            throw new IllegalArgumentException("missing GUI field: " + field);
        }
        return obj.get(field);
    }

    private static String readString(JsonObject obj, String field) {
        JsonElement el = require(obj, field);
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return el.getAsString();
    }

    private static void validateDeep(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonObject()) {
            HashSet<String> keys = new HashSet<>();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                String key = validateString(entry.getKey(), "JSON object key");
                if (!keys.add(Normalizer.normalize(key, Normalizer.Form.NFC))) {
                    throw new IllegalArgumentException("duplicate NFC-normalized JSON key: " + key);
                }
                validateDeep(entry.getValue());
            }
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                validateDeep(child);
            }
            return;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (primitive.isString()) {
            validateString(primitive.getAsString(), "JSON string");
            return;
        }
        if (primitive.isNumber()) {
            String text = primitive.getAsString();
            if (!NUMBER.matcher(text).matches()) {
                throw new IllegalArgumentException("JSON number must be finite and valid: " + text);
            }
            try {
                new BigDecimal(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("JSON number must be finite: " + text, e);
            }
        }
    }

    private static String validateString(String value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " must not be null");
        }
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(i + 1))) {
                    throw new IllegalArgumentException(field + " contains an unpaired high surrogate");
                }
                i++;
                continue;
            }
            if (Character.isLowSurrogate(character)) {
                throw new IllegalArgumentException(field + " contains an unpaired low surrogate");
            }
        }
        return value;
    }
}
