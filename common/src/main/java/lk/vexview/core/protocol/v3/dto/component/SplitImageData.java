package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.misc.SplitImageComponent;

public record SplitImageData(String id, int x, int y, int width, int height, String url,
                             int sliceLeft, int sliceTop, int sliceRight, int sliceBottom,
                             int sourceWidth, int sourceHeight, boolean cropped) implements ComponentData {

    public SplitImageData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "split_image");
        url = ComponentJson.emptyIfNull(url);
        if (sliceLeft < 0 || sliceTop < 0 || sliceRight < 0 || sliceBottom < 0 || sourceWidth < 0 || sourceHeight < 0) {
            throw new IllegalArgumentException("split image slices/source dimensions must be non-negative");
        }
    }

    @Override public String kind() { return "split_image"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("url", this.url);
        obj.addProperty("sliceLeft", this.sliceLeft);
        obj.addProperty("sliceTop", this.sliceTop);
        obj.addProperty("sliceRight", this.sliceRight);
        obj.addProperty("sliceBottom", this.sliceBottom);
        obj.addProperty("sourceWidth", this.sourceWidth);
        obj.addProperty("sourceHeight", this.sourceHeight);
        if (this.cropped) {
            obj.addProperty("cropped", true);
        }
        return obj;
    }

    public SplitImageComponent toComponent() {
        SplitImageComponent comp = new SplitImageComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setUrl(this.url);
        comp.setSliceLeft(this.sliceLeft);
        comp.setSliceTop(this.sliceTop);
        comp.setSliceRight(this.sliceRight);
        comp.setSliceBottom(this.sliceBottom);
        comp.setSourceWidth(this.sourceWidth);
        comp.setSourceHeight(this.sourceHeight);
        comp.setCropped(this.cropped);
        return comp;
    }

    public static SplitImageData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"split_image".equals(data.kind()) && !"spi".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not split_image: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        return new SplitImageData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "url", ""), ComponentJson.getInt(obj, "sliceLeft", 0),
                ComponentJson.getInt(obj, "sliceTop", 0), ComponentJson.getInt(obj, "sliceRight", 0),
                ComponentJson.getInt(obj, "sliceBottom", 0), ComponentJson.getInt(obj, "sourceWidth", 0),
                ComponentJson.getInt(obj, "sourceHeight", 0), ComponentJson.getBoolean(obj, "cropped", false));
    }
}
