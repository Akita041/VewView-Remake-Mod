package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.TextFieldComponent;

public record TextFieldData(String id, int x, int y, int width, int height, String placeholder,
                            int maxLength, String value, boolean focused, boolean masked,
                            String mainColor, String sideColor)
        implements ComponentData {

    public TextFieldData {
        id = ComponentData.validateId(id);
        if (width < 0 || height < 0 || maxLength < 0) {
            throw new IllegalArgumentException("textfield dimensions/length must be non-negative");
        }
        placeholder = ComponentJson.emptyIfNull(placeholder);
        value = ComponentJson.emptyIfNull(value);
        mainColor = ComponentJson.emptyIfNull(mainColor);
        sideColor = ComponentJson.emptyIfNull(sideColor);
    }

    @Override public String kind() { return "text_field"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        obj.addProperty("x", this.x);
        obj.addProperty("y", this.y);
        obj.addProperty("width", this.width);
        obj.addProperty("height", this.height);
        obj.addProperty("placeholder", this.placeholder);
        obj.addProperty("maxLength", this.maxLength);
        obj.addProperty("value", this.value);
        obj.addProperty("focused", this.focused);
        obj.addProperty("masked", this.masked);
        if (!this.mainColor.isEmpty()) {
            obj.addProperty("mainColor", this.mainColor);
        }
        if (!this.sideColor.isEmpty()) {
            obj.addProperty("sideColor", this.sideColor);
        }
        return obj;
    }

    public TextFieldComponent toComponent() {
        TextFieldComponent comp = new TextFieldComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setPlaceholder(this.placeholder);
        comp.setMaxLength(this.maxLength);
        comp.setValue(this.value);
        comp.setFocused(this.focused);
        comp.setMasked(this.masked);
        comp.setMainColor(this.mainColor);
        comp.setSideColor(this.sideColor);
        return comp;
    }

    public static TextFieldData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"text_field".equals(data.kind()) && !"textfield".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not text_field: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        boolean focused = false;
        JsonElement focusedEl = obj.get("focused");
        if (focusedEl != null && focusedEl.isJsonPrimitive() && focusedEl.getAsJsonPrimitive().isBoolean()) {
            focused = focusedEl.getAsBoolean();
        }
        boolean masked = false;
        JsonElement maskedEl = obj.get("masked");
        if (maskedEl != null && maskedEl.isJsonPrimitive() && maskedEl.getAsJsonPrimitive().isBoolean()) {
            masked = maskedEl.getAsBoolean();
        }
        return new TextFieldData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "placeholder", ""),
                ComponentJson.getInt(obj, "maxLength", ComponentJson.getInt(obj, "max", 0)),
                ComponentJson.getString(obj, "value", ""), focused, masked,
                ComponentJson.getString(obj, "mainColor", ""), ComponentJson.getString(obj, "sideColor", ""));
    }
}
