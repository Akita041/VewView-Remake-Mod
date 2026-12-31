package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.Base64ImageComponent;

public record Base64ImageData(String id, int x, int y, int width, int height, String data,
                              int imageWidth, int imageHeight) implements ComponentData {

    public Base64ImageData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "base64_image");
        data = ComponentJson.emptyIfNull(data);
        if (imageWidth < 0 || imageHeight < 0) {
            throw new IllegalArgumentException("image source dimensions must be non-negative");
        }
    }

    @Override public String kind() { return "base64_image"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("data", this.data);
        obj.addProperty("imageWidth", this.imageWidth);
        obj.addProperty("imageHeight", this.imageHeight);
        return obj;
    }

    public Base64ImageComponent toComponent() {
        Base64ImageComponent comp = new Base64ImageComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setData(this.data);
        comp.setImageWidth(this.imageWidth);
        comp.setImageHeight(this.imageHeight);
        return comp;
    }

    public static Base64ImageData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"base64_image".equals(data.kind()) && !"bimg".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not base64_image: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        return new Base64ImageData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "data", ""), ComponentJson.getInt(obj, "imageWidth", 0),
                ComponentJson.getInt(obj, "imageHeight", 0));
    }
}
