package lk.vexview.core.protocol.v3.dto.component;

import java.util.Objects;
import lk.vexview.core.component.AbstractComponent;

public final class ComponentFactory {
    private ComponentFactory() {
    }

    public static AbstractComponent create(ComponentData data) {
        Objects.requireNonNull(data, "component data must not be null");
        switch (data.kind()) {
            case "text":
                return TextComponentData.from(data).toComponent();
            case "button":
                return ButtonData.from(data).toComponent();
            case "clickable_button", "clickablebutton":
                return ClickableButtonData.from(data).toComponent();
            case "checkbox":
                return CheckboxData.from(data).toComponent();
            case "text_field", "textfield":
                return TextFieldData.from(data).toComponent();
            case "text_area", "textarea":
                return TextAreaData.from(data).toComponent();
            case "image":
                return ImageData.from(data).toComponent();
            case "base64_image", "bimg":
                return Base64ImageData.from(data).toComponent();
            case "gif_image", "gif":
                return GifImageData.from(data).toComponent();
            case "mc_image", "mcimg":
                return McImageData.from(data).toComponent();
            case "split_image", "spi":
                return SplitImageData.from(data).toComponent();
            case "hover_text", "hover":
                return HoverTextData.from(data).toComponent();
            case "entity_draw", "entitydraw":
                return EntityDrawData.from(data).toComponent();
            case "player_draw", "playerdraw":
                return PlayerDrawData.from(data).toComponent();
            case "slot":
                return SlotData.from(data).toComponent();
            case "scrolling_list", "slt":
                var scrolling = ScrollingListData.from(data).toComponent();
                for (ComponentData child : ListData.readChildren(ComponentJson.asObject(data.payload()))) {
                    AbstractComponent component = create(child);
                    if (component != null) scrolling.getChildren().add(component);
                }
                return scrolling;
            case "list":
                return ListData.from(data).toComponent();
            default:
                return null;
        }
    }
}
