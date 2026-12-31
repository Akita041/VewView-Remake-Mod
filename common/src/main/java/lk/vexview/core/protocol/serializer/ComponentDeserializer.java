package lk.vexview.core.protocol.serializer;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.CheckboxComponent;
import lk.vexview.core.component.HoverTextComponent;
import lk.vexview.core.component.ScrollingListComponent;
import lk.vexview.core.component.SlotComponent;
import lk.vexview.core.component.TextAreaComponent;
import lk.vexview.core.component.TextFieldComponent;
import lk.vexview.core.component.button.ButtonComponent;
import lk.vexview.core.component.entity.EntityDrawComponent;
import lk.vexview.core.component.entity.PlayerDrawComponent;
import lk.vexview.core.component.image.Base64ImageComponent;
import lk.vexview.core.component.image.GifImageComponent;
import lk.vexview.core.component.image.ImageComponent;
import lk.vexview.core.component.image.McImageComponent;
import lk.vexview.core.component.misc.ListComponent;
import lk.vexview.core.component.misc.SplitImageComponent;
import lk.vexview.core.component.text.TextComponent;

/**
 * Parses the legacy text component format ({@code [tag]key:value,...}).
 */
public final class ComponentDeserializer {
    private ComponentDeserializer() {
    }

    public static AbstractMap.SimpleEntry<String, Map<String, String>> parseEntry(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        int end = input.indexOf(']');
        if (!input.startsWith("[") || end < 2) {
            return null;
        }
        String tag = input.substring(1, end);
        String rest = input.substring(end + 1);
        LinkedHashMap<String, String> attrs = new LinkedHashMap<>();
        if (!rest.isEmpty()) {
            // [local] and bracketed text belong to the value. Only split at a field name.
            String attrPart = rest;
            if (!attrPart.isEmpty()) {
                for (String pair : attrPart.split(",(?=[a-zA-Z_][a-zA-Z_0-9]*:)")) {
                    int colon = pair.indexOf(':');
                    if (colon <= 0) {
                        continue;
                    }
                    attrs.put(pair.substring(0, colon), pair.substring(colon + 1));
                }
            }
        }
        return new AbstractMap.SimpleEntry<>(tag, attrs);
    }

    public static VexComponent parseComponent(String tag, Map<String, String> attrs) {
        if (tag == null || attrs == null) {
            return null;
        }
        switch (tag) {
            case "but", "button": {
                ButtonComponent comp = new ButtonComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setName(str(attrs, "name", ""));
                comp.setText(str(attrs, "text", ""));
                comp.setNormalUrl(str(attrs, "normalUrl", str(attrs, "image", "")));
                comp.setHoverUrl(str(attrs, "hoverUrl", str(attrs, "url2", "")));
                comp.setDisabledUrl(str(attrs, "disabledUrl", str(attrs, "url3", "")));
                comp.setEnabled(bool(attrs, "enabled", !bool(attrs, "disabled", false)));
                comp.setWebUrl(str(attrs, "webUrl", str(attrs, "openUrl", "")));
                comp.setHoverText(str(attrs, "hover", ""));
                comp.setFunction(str(attrs, "function", ""));
                return comp;
            }
            case "txt", "text": {
                TextComponent comp = new TextComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setText(str(attrs, "text", ""));
                comp.setScale(dbl(attrs, "scale", 1.0));
                comp.setShadow(bool(attrs, "shadow", false));
                comp.setColor(str(attrs, "color", ""));
                comp.setAlign(str(attrs, "align", "left"));
                comp.setLines(lines(str(attrs, "lines", "")));
                comp.setHoverLines(lines(str(attrs, "hover", "")));
                return comp;
            }
            case "img", "image": {
                ImageComponent comp = new ImageComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setUrl(str(attrs, "url", ""));
                return comp;
            }
            case "slot": {
                SlotComponent comp = new SlotComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setSlotIndex(num(attrs, "index", -1));
                comp.setDragIn(bool(attrs, "dragIn", false));
                comp.setDragOut(bool(attrs, "dragOut", false));
                comp.setTakeBackOnClose(bool(attrs, "takeBack", false));
                comp.setItemId(str(attrs, "itemId", ""));
                return comp;
            }
            case "cbx", "checkbox": {
                CheckboxComponent comp = new CheckboxComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setText(str(attrs, "text", ""));
                comp.setChecked(bool(attrs, "checked", false));
                return comp;
            }
            case "ftx", "text_field": {
                TextFieldComponent comp = new TextFieldComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setPlaceholder(str(attrs, "placeholder", ""));
                comp.setMaxLength(num(attrs, "max", 0));
                return comp;
            }
            case "atx", "text_area": {
                TextAreaComponent comp = new TextAreaComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setMaxLength(num(attrs, "max", 0));
                comp.setRows(num(attrs, "rows", 0));
                return comp;
            }
            case "slt", "scrolling_list": {
                ScrollingListComponent comp = new ScrollingListComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                String items = str(attrs, "items", "");
                if (!items.isEmpty()) {
                    List<String> list = new ArrayList<>();
                    for (String line : items.split("\n")) {
                        if (!line.isEmpty()) {
                            list.add(line);
                        }
                    }
                    comp.setItems(list);
                }
                return comp;
            }
            case "hvt", "hover_text": {
                HoverTextComponent comp = new HoverTextComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                String lines = str(attrs, "lines", "");
                if (!lines.isEmpty()) {
                    List<String> list = new ArrayList<>();
                    for (String line : lines.split("\n")) {
                        if (!line.isEmpty()) {
                            list.add(line);
                        }
                    }
                    comp.setLines(list);
                }
                return comp;
            }
            case "pdr", "player_draw": {
                PlayerDrawComponent comp = new PlayerDrawComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setPlayerName(str(attrs, "player", ""));
                comp.setScale(dbl(attrs, "scale", 1.0));
                return comp;
            }
            case "edr", "entity_draw": {
                EntityDrawComponent comp = new EntityDrawComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setEntityType(str(attrs, "entity", ""));
                comp.setScale(dbl(attrs, "scale", 1.0));
                return comp;
            }
            case "spi", "split_image": {
                SplitImageComponent comp = new SplitImageComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setUrl(str(attrs, "url", ""));
                String slice = str(attrs, "slice", "");
                if (!slice.isEmpty()) {
                    String[] parts = slice.split(":");
                    if (parts.length > 0) {
                        comp.setSliceLeft(num(parts[0], 0));
                    }
                    if (parts.length >= 2) {
                        comp.setSliceTop(num(parts[1], 0));
                    }
                    if (parts.length >= 3) {
                        comp.setSliceRight(num(parts[2], 0));
                    }
                    if (parts.length >= 4) {
                        comp.setSliceBottom(num(parts[3], 0));
                    }
                }
                return comp;
            }
            case "gif", "gif_image": {
                GifImageComponent comp = new GifImageComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setData(str(attrs, "url", ""));
                comp.setFrames(num(attrs, "frames", 0));
                comp.setDelay(num(attrs, "delay", 0));
                return comp;
            }
            case "bimg", "base64_image": {
                Base64ImageComponent comp = new Base64ImageComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setData(str(attrs, "data", ""));
                return comp;
            }
            case "mcimg", "mc_image": {
                McImageComponent comp = new McImageComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                comp.setWidth(num(attrs, "width", 0));
                comp.setHeight(num(attrs, "height", 0));
                comp.setLocation(str(attrs, "location", ""));
                return comp;
            }
            case "lst", "list": {
                ListComponent comp = new ListComponent();
                comp.setId(str(attrs, "id", ""));
                comp.setX(num(attrs, "x", 0));
                comp.setY(num(attrs, "y", 0));
                return comp;
            }
            default:
                return null;
        }
    }

    private static List<String> lines(String value) {
        if (value == null || value.isEmpty()) {
            return List.of();
        }
        return List.of(value.replace("\\n", "\n").split("\\R", -1));
    }

    private static int num(Map<String, String> map, String key, int def) {
        try {
            return Integer.parseInt(map.get(key));
        } catch (Exception e) {
            return def;
        }
    }

    private static int num(String value, int def) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private static double dbl(Map<String, String> map, String key, double def) {
        try {
            return Double.parseDouble(map.get(key));
        } catch (Exception e) {
            return 1.0;
        }
    }

    private static boolean bool(Map<String, String> map, String key, boolean def) {
        String value = map.get(key);
        if (value == null) {
            return def;
        }
        return Boolean.parseBoolean(value);
    }

    private static String str(Map<String, String> map, String key, String def) {
        return map.getOrDefault(key, def);
    }
}
