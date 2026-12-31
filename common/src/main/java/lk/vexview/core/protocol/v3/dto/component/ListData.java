package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.AbstractComponent;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.misc.ListComponent;

public record ListData(String id, int x, int y, int width, int height, List<ComponentData> children,
                       int contentHeight) implements ComponentData {

    public ListData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "list");
        List<ComponentData> out = new ArrayList<>();
        for (ComponentData child : children) {
            if (child == null) {
                throw new IllegalArgumentException("list child must not be null");
            }
            out.add(ComponentData.of(child.kind(), child.id(), child.payload()));
        }
        children = List.copyOf(out);
        if (contentHeight < 0) {
            throw new IllegalArgumentException("list content height must not be negative");
        }
    }

    @Override public String kind() { return "list"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        JsonArray array = new JsonArray();
        for (ComponentData child : this.children) {
            JsonObject childObj = new JsonObject();
            childObj.addProperty("kind", child.kind());
            childObj.addProperty("id", child.id());
            childObj.add("data", child.payload());
            array.add(childObj);
        }
        obj.add("children", array);
        if (this.contentHeight != this.height) {
            obj.addProperty("contentHeight", this.contentHeight);
        }
        return obj;
    }

    public ListComponent toComponent() {
        ListComponent comp = new ListComponent(this.id, this.x, this.y, this.width, this.height);
        List<VexComponent> out = new ArrayList<>();
        for (ComponentData child : this.children) {
            AbstractComponent component = ComponentFactory.create(child);
            if (component != null) {
                out.add(component);
            }
        }
        comp.setChildren(out);
        comp.setContentHeight(this.contentHeight);
        return comp;
    }

    public static ListData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"list".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not list: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        int height = ComponentJson.getInt(obj, "height", 0);
        return new ListData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), height, readChildren(obj),
                ComponentJson.getInt(obj, "contentHeight", height));
    }

    static List<ComponentData> readChildren(JsonObject obj) {
        List<ComponentData> children = new ArrayList<>();
        JsonElement el = obj.get("children");
        if (el != null && el.isJsonArray()) {
            for (JsonElement child : el.getAsJsonArray()) {
                if (!child.isJsonObject()) {
                    continue;
                }
                JsonObject childObj = child.getAsJsonObject();
                String kind = ComponentJson.getString(childObj, "kind", "generic");
                String id = ComponentJson.getString(childObj, "id", "child");
                children.add(ComponentData.of(kind, id, childObj.get("data")));
            }
        }
        return children;
    }
}
