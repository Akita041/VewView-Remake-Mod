package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.HoverTextComponent;

public record HoverTextData(String id, int x, int y, int width, int height, List<String> lines,
                            int showDelay, String color) implements ComponentData {

    public HoverTextData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "hover_text");
        List<String> out = new ArrayList<>();
        for (Object line : lines) {
            out.add(ComponentJson.emptyIfNull(String.valueOf(line)));
        }
        lines = List.copyOf(out);
        if (showDelay < 0) {
            throw new IllegalArgumentException("hover showDelay must be non-negative");
        }
        color = ComponentJson.emptyIfNull(color);
    }

    @Override public String kind() { return "hover_text"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        JsonArray array = new JsonArray();
        for (String line : this.lines) {
            array.add(line);
        }
        obj.add("lines", array);
        obj.addProperty("showDelay", this.showDelay);
        obj.addProperty("color", this.color);
        return obj;
    }

    public HoverTextComponent toComponent() {
        HoverTextComponent comp = new HoverTextComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setLines(this.lines);
        comp.setShowDelay(this.showDelay);
        comp.setColor(this.color);
        return comp;
    }

    public static HoverTextData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"hover_text".equals(data.kind()) && !"hover".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not hover_text: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        List<String> lines = new ArrayList<>();
        JsonElement el = obj.get("lines");
        if (el != null && el.isJsonArray()) {
            for (JsonElement child : el.getAsJsonArray()) {
                if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isString()) {
                    lines.add(child.getAsString());
                }
            }
        }
        return new HoverTextData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0), lines,
                ComponentJson.getInt(obj, "showDelay", 0), ComponentJson.getString(obj, "color", ""));
    }
}
