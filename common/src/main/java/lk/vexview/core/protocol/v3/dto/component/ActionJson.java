package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;

public final class ActionJson {
    private ActionJson() {
    }

    public static JsonObject checkbox(boolean checked, String parentComponentId) {
        JsonObject obj = base(parentComponentId);
        obj.addProperty("checked", checked);
        return obj;
    }

    public static JsonObject value(String value, String parentComponentId) {
        JsonObject obj = base(parentComponentId);
        obj.addProperty("value", value == null ? "" : value);
        return obj;
    }

    private static JsonObject base(String parentComponentId) {
        JsonObject obj = new JsonObject();
        if (parentComponentId != null && !parentComponentId.isBlank()) {
            obj.addProperty("parentComponentId", ComponentData.validateId(parentComponentId));
        }
        return obj;
    }
}
