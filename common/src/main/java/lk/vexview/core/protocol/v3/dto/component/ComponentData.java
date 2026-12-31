package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.text.Normalizer;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A component DTO: a (kind, id, payload) triple carried inside GUI/visual data.
 */
public interface ComponentData {
    Pattern KIND = Pattern.compile("^[a-z][a-z0-9_]*$");

    String kind();

    String id();

    default JsonElement payload() {
        return new JsonObject();
    }

    static Impl of(String kind, String id, JsonElement payload) {
        return new Impl(kind, id, payload);
    }

    static String validateKind(String kind) {
        if (!KIND.matcher(validateString(kind, "component kind")).matches()) {
            throw new IllegalArgumentException("component kind must be lowercase ASCII identifier");
        }
        return validateString(kind, "component kind");
    }

    static String validateId(String id) {
        if (validateString(id, "component id").isBlank()) {
            throw new IllegalArgumentException("component id must not be blank");
        }
        return validateString(id, "component id");
    }

    private static String validateString(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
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
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }

    record Impl(String kind, String id, JsonElement payload) implements ComponentData {
        public Impl {
            kind = validateKind(kind);
            id = validateId(id);
            payload = payload == null ? new JsonObject() : payload.deepCopy();
            if (!payload.isJsonObject()) {
                throw new IllegalArgumentException("component payload must be a JSON object");
            }
        }

        @Override
        public JsonElement payload() {
            return this.payload.deepCopy();
        }
    }
}
