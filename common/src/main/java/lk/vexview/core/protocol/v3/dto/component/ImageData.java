package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.ImageComponent;

public record ImageData(String id, int x, int y, int width, int height, String url,
                        int imageWidth, int imageHeight) implements ComponentData {

    public ImageData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "image");
        url = ComponentJson.emptyIfNull(url);
        if (imageWidth < 0 || imageHeight < 0) {
            throw new IllegalArgumentException("image source dimensions must be non-negative");
        }
    }

    @Override public String kind() { return "image"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("url", this.url);
        obj.addProperty("imageWidth", this.imageWidth);
        obj.addProperty("imageHeight", this.imageHeight);
        return obj;
    }

    public ImageComponent toComponent() {
        ImageComponent comp = new ImageComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setUrl(this.url);
        comp.setImageWidth(this.imageWidth);
        comp.setImageHeight(this.imageHeight);
        return comp;
    }

    public static ImageData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"image".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not image: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        return new ImageData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "url", ""), ComponentJson.getInt(obj, "imageWidth", 0),
                ComponentJson.getInt(obj, "imageHeight", 0));
    }
}
