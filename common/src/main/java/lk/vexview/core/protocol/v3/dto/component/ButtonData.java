package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.button.ButtonComponent;

public record ButtonData(String id, int x, int y, int width, int height, String name, String text,
                         String normalUrl, String hoverUrl, String disabledUrl, boolean enabled,
                         String webUrl, String hoverText, String function) implements ComponentData {

    public ButtonData {
        id = ComponentData.validateId(id);
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("button width/height must be non-negative");
        }
        name = empty(name);
        text = empty(text);
        normalUrl = empty(normalUrl);
        hoverUrl = empty(hoverUrl);
        disabledUrl = empty(disabledUrl);
        webUrl = empty(webUrl);
        hoverText = empty(hoverText);
        function = empty(function);
    }

    @Override public String kind() { return "button"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        obj.addProperty("x", this.x);
        obj.addProperty("y", this.y);
        obj.addProperty("width", this.width);
        obj.addProperty("height", this.height);
        obj.addProperty("name", this.name);
        obj.addProperty("text", this.text);
        obj.addProperty("normalUrl", this.normalUrl);
        obj.addProperty("hoverUrl", this.hoverUrl);
        obj.addProperty("disabledUrl", this.disabledUrl);
        obj.addProperty("enabled", this.enabled);
        obj.addProperty("webUrl", this.webUrl);
        obj.addProperty("hoverText", this.hoverText);
        obj.addProperty("function", this.function);
        return obj;
    }

    public ButtonComponent toComponent() {
        ButtonComponent comp = new ButtonComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setName(this.name);
        comp.setText(this.text);
        comp.setNormalUrl(this.normalUrl);
        comp.setHoverUrl(this.hoverUrl);
        comp.setDisabledUrl(this.disabledUrl);
        comp.setEnabled(this.enabled);
        comp.setWebUrl(this.webUrl);
        comp.setHoverText(this.hoverText);
        comp.setFunction(this.function);
        return comp;
    }

    public static ButtonData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"button".equals(data.kind()) && !"but".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not button: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        String text = ComponentJson.getString(obj, "text", "");
        boolean enabled;
        JsonElement enabledEl = obj.get("enabled");
        if (enabledEl != null && enabledEl.isJsonPrimitive() && enabledEl.getAsJsonPrimitive().isBoolean()) {
            enabled = enabledEl.getAsBoolean();
        } else {
            JsonElement disabledEl = obj.get("disabled");
            enabled = !(disabledEl != null && disabledEl.isJsonPrimitive()
                    && disabledEl.getAsJsonPrimitive().isBoolean() && disabledEl.getAsBoolean());
        }
        return new ButtonData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "name", text), text,
                ComponentJson.getString(obj, "normalUrl", ComponentJson.getString(obj, "image", "")),
                ComponentJson.getString(obj, "hoverUrl", ComponentJson.getString(obj, "url2", "")),
                ComponentJson.getString(obj, "disabledUrl", ComponentJson.getString(obj, "url3", "")),
                enabled,
                ComponentJson.getString(obj, "webUrl", ComponentJson.getString(obj, "openUrl", "")),
                ComponentJson.getString(obj, "hoverText", ComponentJson.getString(obj, "hover", "")),
                ComponentJson.getString(obj, "function", ""));
    }

    private static String empty(String value) {
        return value == null ? "" : value;
    }
}
