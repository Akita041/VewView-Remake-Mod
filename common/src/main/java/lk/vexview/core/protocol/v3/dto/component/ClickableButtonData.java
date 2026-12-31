package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.button.ClickableButtonComponent;

public record ClickableButtonData(String id, int x, int y, int width, int height, String text,
                                  String hoverText, String imageUrl, String url3, boolean clickable,
                                  String webUrl) implements ComponentData {

    public ClickableButtonData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "clickable_button");
        text = ComponentJson.emptyIfNull(text);
        hoverText = ComponentJson.emptyIfNull(hoverText);
        imageUrl = ComponentJson.emptyIfNull(imageUrl);
        url3 = ComponentJson.emptyIfNull(url3);
        webUrl = ComponentJson.emptyIfNull(webUrl);
    }

    @Override public String kind() { return "clickable_button"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("text", this.text);
        obj.addProperty("hoverText", this.hoverText);
        obj.addProperty("imageUrl", this.imageUrl);
        obj.addProperty("url3", this.url3);
        obj.addProperty("clickable", this.clickable);
        obj.addProperty("webUrl", this.webUrl);
        return obj;
    }

    public ClickableButtonComponent toComponent() {
        ClickableButtonComponent comp = new ClickableButtonComponent();
        comp.setId(this.id);
        comp.setText(this.text);
        comp.setHoverText(this.hoverText);
        comp.setNormalUrl(this.imageUrl);
        comp.setClickableText(this.url3);
        comp.setClickable(this.clickable);
        comp.setWebUrl(this.webUrl);
        comp.setX(this.x);
        comp.setY(this.y);
        comp.setWidth(this.width);
        comp.setHeight(this.height);
        return comp;
    }

    public static ClickableButtonData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"clickable_button".equals(data.kind()) && !"clickablebutton".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not clickable_button: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        return new ClickableButtonData(data.id(), ComponentJson.getInt(obj, "x", 0),
                ComponentJson.getInt(obj, "y", 0), ComponentJson.getInt(obj, "width", 0),
                ComponentJson.getInt(obj, "height", 0), ComponentJson.getString(obj, "text", ""),
                ComponentJson.getString(obj, "hoverText", ""),
                ComponentJson.getString(obj, "imageUrl", ComponentJson.getString(obj, "image", "")),
                ComponentJson.getString(obj, "url3", ""), ComponentJson.getBoolean(obj, "clickable", false),
                ComponentJson.getString(obj, "webUrl", ComponentJson.getString(obj, "openUrl", "")));
    }
}
