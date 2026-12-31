package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.ScrollingListComponent;

public record ScrollingListData(String id, int x, int y, int width, int height, List<String> items,
                                int scrollPosition, int visibleItemCount, int itemHeight, String itemColor)
        implements ComponentData {

    public ScrollingListData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "scrolling_list");
        List<String> out = new ArrayList<>();
        for (Object item : items) {
            out.add(ComponentJson.emptyIfNull(String.valueOf(item)));
        }
        items = List.copyOf(out);
        if (scrollPosition < 0 || visibleItemCount < 0 || itemHeight < 0) {
            throw new IllegalArgumentException("scrolling list bounds must be non-negative");
        }
        itemColor = ComponentJson.emptyIfNull(itemColor);
    }

    @Override public String kind() { return "scrolling_list"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        JsonArray array = new JsonArray();
        for (String item : this.items) {
            array.add(item);
        }
        obj.add("items", array);
        obj.addProperty("scrollPosition", this.scrollPosition);
        obj.addProperty("visibleItemCount", this.visibleItemCount);
        obj.addProperty("itemHeight", this.itemHeight);
        obj.addProperty("itemColor", this.itemColor);
        return obj;
    }

    public ScrollingListComponent toComponent() {
        ScrollingListComponent comp = new ScrollingListComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setItems(this.items);
        comp.setScrollPosition(this.scrollPosition);
        comp.setVisibleItemCount(this.visibleItemCount);
        comp.setItemHeight(this.itemHeight);
        comp.setItemColor(this.itemColor);
        return comp;
    }

    public static ScrollingListData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"scrolling_list".equals(data.kind()) && !"slt".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not scrolling_list: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        List<String> items = new ArrayList<>();
        JsonElement el = obj.get("items");
        if (el != null && el.isJsonArray()) {
            for (JsonElement child : el.getAsJsonArray()) {
                if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isString()) {
                    items.add(child.getAsString());
                }
            }
        }
        return new ScrollingListData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0), items,
                ComponentJson.getInt(obj, "scrollPosition", 0), ComponentJson.getInt(obj, "visibleItemCount", 0),
                ComponentJson.getInt(obj, "itemHeight", 0), ComponentJson.getString(obj, "itemColor", ""));
    }
}
