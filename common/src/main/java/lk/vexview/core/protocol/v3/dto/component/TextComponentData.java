package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.text.TextComponent;

public record TextComponentData(String id, int x, int y, int width, int height, String text,
                                List<String> lines, String color, double scale, boolean shadow,
                                String align, List<String> hoverLines) implements ComponentData {

    public TextComponentData {
        id = ComponentData.validateId(id);
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("text width/height must be non-negative");
        }
        text = text == null ? "" : text;
        color = color == null ? "" : color;
        align = (align == null || align.isBlank()) ? "left" : align;
        if (!Double.isFinite(scale) || scale == 0.0) {
            throw new IllegalArgumentException("text scale must be finite and non-zero");
        }
        lines = copyStrings(lines);
        hoverLines = copyStrings(hoverLines);
    }

    @Override public String kind() { return "text"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        obj.addProperty("x", this.x);
        obj.addProperty("y", this.y);
        obj.addProperty("width", this.width);
        obj.addProperty("height", this.height);
        obj.addProperty("text", this.text);
        obj.add("lines", stringArray(this.lines));
        obj.addProperty("color", this.color);
        obj.addProperty("scale", BigDecimal.valueOf(this.scale));
        obj.addProperty("shadow", this.shadow);
        obj.addProperty("align", this.align);
        obj.add("hover", stringArray(this.hoverLines));
        return obj;
    }

    public TextComponent toComponent() {
        TextComponent comp = new TextComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setText(this.text);
        comp.setLines(this.lines);
        comp.setColor(this.color);
        comp.setScale(this.scale);
        comp.setShadow(this.shadow);
        comp.setAlign(this.align);
        comp.setHoverLines(this.hoverLines);
        return comp;
    }

    public static TextComponentData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"text".equals(data.kind()) && !"txt".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not text: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        String text = ComponentJson.getString(obj, "text", ComponentJson.getString(obj, "content", ""));
        boolean shadow = false;
        JsonElement shadowEl = obj.get("shadow");
        if (shadowEl != null && shadowEl.isJsonPrimitive() && shadowEl.getAsJsonPrimitive().isBoolean()) {
            shadow = shadowEl.getAsBoolean();
        }
        return new TextComponentData(data.id(), ComponentJson.getInt(obj, "x", 0),
                ComponentJson.getInt(obj, "y", 0), ComponentJson.getInt(obj, "width", 0),
                ComponentJson.getInt(obj, "height", 0), text, stringList(obj, "lines"),
                ComponentJson.getString(obj, "color", ""), ComponentJson.getDouble(obj, "scale", 1.0),
                shadow, ComponentJson.getString(obj, "align", "left"), stringList(obj, "hover"));
    }

    private static List<String> copyStrings(List<String> list) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        List<String> out = new ArrayList<>(list.size());
        for (String text : list) {
            out.add(text == null ? "" : text);
        }
        return List.copyOf(out);
    }

    private static JsonArray stringArray(List<String> list) {
        JsonArray array = new JsonArray();
        for (String text : list) {
            array.add(text);
        }
        return array;
    }

    private static List<String> stringList(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonArray()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (JsonElement child : el.getAsJsonArray()) {
            if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isString()) {
                out.add(child.getAsString());
            }
        }
        return List.copyOf(out);
    }
}
