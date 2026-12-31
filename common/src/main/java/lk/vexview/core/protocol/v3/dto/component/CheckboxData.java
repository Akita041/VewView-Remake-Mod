package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.CheckboxComponent;

public record CheckboxData(String id, int x, int y, int width, int height, String text,
                           boolean checked, String checkColor, String checkedUrl, String uncheckedUrl)
        implements ComponentData {

    public CheckboxData {
        id = ComponentData.validateId(id);
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("checkbox width/height must be non-negative");
        }
        text = ComponentJson.emptyIfNull(text);
        checkColor = ComponentJson.emptyIfNull(checkColor);
        checkedUrl = ComponentJson.emptyIfNull(checkedUrl);
        uncheckedUrl = ComponentJson.emptyIfNull(uncheckedUrl);
    }

    @Override public String kind() { return "checkbox"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        obj.addProperty("x", this.x);
        obj.addProperty("y", this.y);
        obj.addProperty("width", this.width);
        obj.addProperty("height", this.height);
        obj.addProperty("text", this.text);
        obj.addProperty("checked", this.checked);
        obj.addProperty("checkColor", this.checkColor);
        obj.addProperty("checkedUrl", this.checkedUrl);
        obj.addProperty("uncheckedUrl", this.uncheckedUrl);
        return obj;
    }

    public CheckboxComponent toComponent() {
        CheckboxComponent comp = new CheckboxComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setText(this.text);
        comp.setChecked(this.checked);
        comp.setCheckColor(this.checkColor);
        comp.setCheckedUrl(this.checkedUrl);
        comp.setUncheckedUrl(this.uncheckedUrl);
        return comp;
    }

    public static CheckboxData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"checkbox".equals(data.kind()) && !"cbx".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not checkbox: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        boolean checked = false;
        JsonElement checkedEl = obj.get("checked");
        if (checkedEl != null && checkedEl.isJsonPrimitive() && checkedEl.getAsJsonPrimitive().isBoolean()) {
            checked = checkedEl.getAsBoolean();
        }
        return new CheckboxData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "text", ""), checked, ComponentJson.getString(obj, "checkColor", ""),
                ComponentJson.getString(obj, "checkedUrl", ""), ComponentJson.getString(obj, "uncheckedUrl", ""));
    }
}
