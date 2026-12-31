package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.TextAreaComponent;

public record TextAreaData(String id, int x, int y, int width, int height, String placeholder,
                           int maxLength, int rows, String value, boolean focused, String mainColor,
                           String sideColor) implements ComponentData {

    public TextAreaData {
        id = ComponentData.validateId(id);
        if (width < 0 || height < 0 || maxLength < 0 || rows < 0) {
            throw new IllegalArgumentException("textarea dimensions/length/rows must be non-negative");
        }
        placeholder = ComponentJson.emptyIfNull(placeholder);
        value = ComponentJson.emptyIfNull(value);
        mainColor = ComponentJson.emptyIfNull(mainColor);
        sideColor = ComponentJson.emptyIfNull(sideColor);
    }

    @Override public String kind() { return "text_area"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        obj.addProperty("x", this.x);
        obj.addProperty("y", this.y);
        obj.addProperty("width", this.width);
        obj.addProperty("height", this.height);
        obj.addProperty("placeholder", this.placeholder);
        obj.addProperty("maxLength", this.maxLength);
        obj.addProperty("rows", this.rows);
        obj.addProperty("value", this.value);
        obj.addProperty("focused", this.focused);
        obj.addProperty("mainColor", this.mainColor);
        obj.addProperty("sideColor", this.sideColor);
        return obj;
    }

    public TextAreaComponent toComponent() {
        TextAreaComponent comp = new TextAreaComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setPlaceholder(this.placeholder);
        comp.setMaxLength(this.maxLength);
        comp.setRows(this.rows);
        comp.setValue(this.value);
        comp.setFocused(this.focused);
        comp.setMainColor(this.mainColor);
        comp.setSideColor(this.sideColor);
        return comp;
    }

    public static TextAreaData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"text_area".equals(data.kind()) && !"textarea".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not text_area: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        boolean focused = false;
        JsonElement focusedEl = obj.get("focused");
        if (focusedEl != null && focusedEl.isJsonPrimitive() && focusedEl.getAsJsonPrimitive().isBoolean()) {
            focused = focusedEl.getAsBoolean();
        }
        return new TextAreaData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "placeholder", ""),
                ComponentJson.getInt(obj, "maxLength", ComponentJson.getInt(obj, "max", 0)),
                ComponentJson.getInt(obj, "rows", 0), ComponentJson.getString(obj, "value", ""), focused,
                ComponentJson.getString(obj, "mainColor", ""), ComponentJson.getString(obj, "sideColor", ""));
    }
}
