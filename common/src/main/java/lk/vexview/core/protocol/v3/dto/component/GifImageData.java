package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.image.GifImageComponent;

public record GifImageData(String id, int x, int y, int width, int height, String url,
                           int frames, int delay, int imageWidth, int imageHeight) implements ComponentData {

    public GifImageData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "gif_image");
        url = ComponentJson.emptyIfNull(url);
        if (frames < 0 || delay < 0 || imageWidth < 0 || imageHeight < 0) {
            throw new IllegalArgumentException("gif frame/delay/dimensions must be non-negative");
        }
    }

    @Override public String kind() { return "gif_image"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("url", this.url);
        obj.addProperty("frames", this.frames);
        obj.addProperty("delay", this.delay);
        obj.addProperty("imageWidth", this.imageWidth);
        obj.addProperty("imageHeight", this.imageHeight);
        return obj;
    }

    public GifImageComponent toComponent() {
        GifImageComponent comp = new GifImageComponent(this.id, this.x, this.y, this.width, this.height,
                this.url, this.frames, this.delay);
        comp.setImageWidth(this.imageWidth);
        comp.setImageHeight(this.imageHeight);
        return comp;
    }

    public static GifImageData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"gif_image".equals(data.kind()) && !"gif".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not gif_image: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        return new GifImageData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "url", ""), ComponentJson.getInt(obj, "frames", 0),
                ComponentJson.getInt(obj, "delay", 0), ComponentJson.getInt(obj, "imageWidth", 0),
                ComponentJson.getInt(obj, "imageHeight", 0));
    }
}
