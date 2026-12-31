package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.dto.inventory.ItemData;

public record GuiUpdate(UUID viewInstanceId, long updateSeq, String operation, String componentId,
                        String parentComponentId, ComponentData component, JsonObject fields) {
    private static final String[] ITEM_FIELDS = new String[]{"item", "cursor"};

    public GuiUpdate {
        viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        if (updateSeq <= 0L) {
            throw new IllegalArgumentException("updateSeq must be positive");
        }
        Objects.requireNonNull(operation, "operation");
        String op = operation.trim();
        switch (op) {
            case "add", "remove", "patch", "replace" -> {
            }
            default -> throw new IllegalArgumentException("unsupported GUI update operation: " + op);
        }
        operation = op;
        componentId = ComponentData.validateId(componentId);
        parentComponentId = (parentComponentId == null || parentComponentId.isBlank())
                ? null : ComponentData.validateId(parentComponentId);
        if (component != null) {
            ComponentData copy = ComponentData.of(component.kind(), component.id(), component.payload());
            if (!componentId.equals(copy.id())) {
                throw new IllegalArgumentException("component id does not match update componentId");
            }
            component = copy;
        }
        fields = fields == null ? new JsonObject() : fields.deepCopy();
        for (String field : ITEM_FIELDS) {
            JsonElement value = fields.get(field);
            if (value == null || value.isJsonNull()) {
                continue;
            }
            ItemData.from(value);
        }
        if ((operation.equals("add") || operation.equals("replace"))) {
            if (component == null) {
                throw new IllegalArgumentException(operation + " requires component");
            }
        } else {
            if (operation.equals("remove") && component != null) {
                throw new IllegalArgumentException("remove must not contain component");
            }
            if (operation.equals("patch") && component != null) {
                throw new IllegalArgumentException("patch must not contain component");
            }
        }
        if (operation.equals("patch") && fields.isEmpty()) {
            throw new IllegalArgumentException("patch requires at least one field");
        }
        if (componentId.equals(parentComponentId)) {
            throw new IllegalArgumentException("component cannot parent itself");
        }
    }

    public ComponentData component() {
        if (this.component == null) {
            return null;
        }
        return ComponentData.of(this.component.kind(), this.component.id(), this.component.payload());
    }

    @Override
    public JsonObject fields() {
        return this.fields.deepCopy();
    }

    public String canonical() {
        JsonObject obj = new JsonObject();
        obj.addProperty("viewInstanceId", this.viewInstanceId.toString());
        obj.addProperty("updateSeq", this.updateSeq);
        obj.addProperty("operation", this.operation);
        obj.addProperty("componentId", this.componentId);
        if (this.parentComponentId != null) {
            obj.addProperty("parentComponentId", this.parentComponentId);
        }
        if (this.component != null) {
            JsonObject comp = new JsonObject();
            comp.addProperty("kind", ComponentData.validateKind(this.component.kind()));
            comp.addProperty("id", ComponentData.validateId(this.component.id()));
            comp.add("data", this.component.payload());
            obj.add("component", comp);
        }
        obj.add("fields", this.fields.deepCopy());
        return canonical(obj);
    }

    public static GuiUpdate from(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("GUI update JSON must not be blank");
        }
        return from(JsonParser.parseString(json));
    }

    public static GuiUpdate from(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("GUI update must be an object");
        }
        JsonObject obj = element.getAsJsonObject();
        UUID viewInstanceId;
        try {
            viewInstanceId = UUID.fromString(readString(obj, "viewInstanceId"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("viewInstanceId must be a UUID", e);
        }
        JsonElement seq = require(obj, "updateSeq");
        if (!(seq.isJsonPrimitive() && seq.getAsJsonPrimitive().isNumber()
                && seq.getAsLong() > 0L && seq.getAsString().matches("[1-9][0-9]*"))) {
            throw new IllegalArgumentException("updateSeq must be a positive integer");
        }
        String operation = readString(obj, "operation");
        String componentId = readString(obj, "componentId");
        String parentComponentId = null;
        JsonElement parent = obj.get("parentComponentId");
        if (parent != null && !parent.isJsonNull()) {
            if (!parent.isJsonPrimitive() || !parent.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("parentComponentId must be a string");
            }
            parentComponentId = parent.getAsString();
        }
        ComponentData component = null;
        JsonElement compEl = obj.get("component");
        if (compEl != null && !compEl.isJsonNull()) {
            if (!compEl.isJsonObject()) {
                throw new IllegalArgumentException("component must be an object");
            }
            JsonObject comp = compEl.getAsJsonObject();
            String kind = readString(comp, "kind");
            String id = readString(comp, "id");
            component = ComponentData.of(kind, id, comp.has("data") ? comp.get("data") : new JsonObject());
        }
        JsonElement fieldsEl = obj.get("fields");
        if (fieldsEl != null && !fieldsEl.isJsonObject()) {
            throw new IllegalArgumentException("fields must be an object");
        }
        return new GuiUpdate(viewInstanceId, seq.getAsLong(), operation, componentId, parentComponentId,
                component, fieldsEl == null ? new JsonObject() : fieldsEl.getAsJsonObject());
    }

    private static JsonElement require(JsonObject obj, String field) {
        JsonElement el = obj.get(field);
        if (el == null || el.isJsonNull()) {
            throw new IllegalArgumentException("missing GUI update field: " + field);
        }
        return el;
    }

    private static String readString(JsonObject obj, String field) {
        JsonElement el = require(obj, field);
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return el.getAsString();
    }

    private static String canonical(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return "null";
        }
        if (element.isJsonObject()) {
            ArrayList<String> keys = new ArrayList<>(element.getAsJsonObject().keySet());
            keys.sort(GuiUpdate::compare);
            StringBuilder sb = new StringBuilder("{");
            for (int i = 0; i < keys.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(canonical(new JsonPrimitive(keys.get(i)))).append(':');
                sb.append(canonical(element.getAsJsonObject().get(keys.get(i))));
            }
            return sb.append('}').toString();
        }
        if (element.isJsonArray()) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (JsonElement child : element.getAsJsonArray()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(canonical(child));
            }
            return sb.append(']').toString();
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (primitive.isString()) {
            return new Gson().toJson(primitive.getAsString());
        }
        return primitive.toString();
    }

    private static int compare(String left, String right) {
        int lenA = left.length();
        int lenB = right.length();
        for (int i = 0; i < lenA && i < lenB; i += Character.charCount(left.codePointAt(i))) {
            int ca = left.codePointAt(i);
            int cb = right.codePointAt(i);
            if (ca != cb) {
                return Integer.compare(ca, cb);
            }
        }
        return Integer.compare(lenA, lenB);
    }
}
