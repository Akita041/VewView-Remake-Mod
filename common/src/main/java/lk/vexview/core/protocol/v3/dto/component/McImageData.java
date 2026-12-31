package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.McImageComponent;

public record McImageData(String id, int x, int y, int width, int height, String location,
                          int imageWidth, int imageHeight, int u, int v, int cropWidth, int cropHeight)
        implements ComponentData {

    public McImageData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "mc_image");
        location = ComponentJson.emptyIfNull(location);
        if (imageWidth < 0 || imageHeight < 0 || u < 0 || v < 0 || cropWidth < 0 || cropHeight < 0) {
            throw new IllegalArgumentException("image source dimensions and crop region must be non-negative");
        }
    }

    @Override public String kind() { return "mc_image"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("location", this.location);
        obj.addProperty("imageWidth", this.imageWidth);
        obj.addProperty("imageHeight", this.imageHeight);
        if (this.u != 0 || this.v != 0 || this.cropWidth != this.width || this.cropHeight != this.height) {
            obj.addProperty("u", this.u);
            obj.addProperty("v", this.v);
            obj.addProperty("cropWidth", this.cropWidth);
            obj.addProperty("cropHeight", this.cropHeight);
        }
        return obj;
    }

    public McImageComponent toComponent() {
        McImageComponent comp = new McImageComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setLocation(this.location);
        comp.setImageWidth(this.imageWidth);
        comp.setImageHeight(this.imageHeight);
        comp.setU(this.u);
        comp.setV(this.v);
        comp.setCropWidth(this.cropWidth);
        comp.setCropHeight(this.cropHeight);
        return comp;
    }

    public static McImageData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"mc_image".equals(data.kind()) && !"mcimg".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not mc_image: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        int width = ComponentJson.getInt(obj, "width", 0);
        int height = ComponentJson.getInt(obj, "height", 0);
        return new McImageData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                width, height, ComponentJson.getString(obj, "location", ""),
                ComponentJson.getInt(obj, "imageWidth", 0), ComponentJson.getInt(obj, "imageHeight", 0),
                ComponentJson.getInt(obj, "u", 0), ComponentJson.getInt(obj, "v", 0),
                ComponentJson.getInt(obj, "cropWidth", width), ComponentJson.getInt(obj, "cropHeight", height));
    }
}
