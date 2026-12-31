package lk.vexview.client.gui.action;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lk.vexview.client.gui.GuiScreen;
import lk.vexview.core.component.AbstractComponent;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.CheckboxComponent;
import lk.vexview.core.component.TextAreaComponent;
import lk.vexview.core.component.TextFieldComponent;
import lk.vexview.core.component.ScrollingListComponent;
import lk.vexview.core.component.button.ButtonComponent;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;
import lk.vexview.core.protocol.v3.dto.component.ComponentFactory;
import lk.vexview.core.protocol.v3.dto.component.GuiUpdate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * Handles dynamic GUI updates (legacy and canonical GuiUpdate patches).
 */
public final class DynamicUpdate {
    private DynamicUpdate() {
    }

    public static void handlePacket(VexPacket packet) {
        if (packet != null && "gui_update".equals(packet.getPacketType())) {
            apply(packet.getPacketData());
            return;
        }
        String subType = packet.getPacketSubType();
        String data = packet.getPacketData();
        if (subType == null) {
            return;
        }
        switch (subType) {
            case "normal" -> apply(data, false);
            case "button" -> updateButton(data);
            case "textfield" -> updateTextField(data);
            case "checkbox" -> updateCheckbox(data);
            case "textarea" -> updateTextArea(data);
            case "list" -> apply(data, true);
        }
    }

    public static void apply(String data) {
        if (data == null || data.isBlank()) {
            return;
        }
        try {
            apply(GuiUpdate.from(data));
        } catch (RuntimeException e) {
            System.err.println("[VexView-Remake] rejected typed GUI update: " + e.getMessage());
        }
    }

    public static void apply(GuiUpdate update) {
        if (update == null) {
            return;
        }
        Minecraft.getInstance().execute(() -> {
            try {
                Screen screen = Minecraft.getInstance().screen;
                if (screen instanceof GuiScreen gui) {
                    gui.applyUpdate(update);
                }
            } catch (RuntimeException e) {
                System.err.println("[VexView-Remake] rejected typed GUI update: " + e.getMessage());
            }
        });
    }

    private static void updateButton(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null || !(minecraft.screen instanceof GuiScreen gui)) {
            return;
        }
        try {
            int id = intField(data, "id", -1);
            boolean enabled = boolField(data, "clickable", false);
            if (id < 0) {
                return;
            }
            for (VexComponent component : gui.components()) {
                if (component instanceof ButtonComponent button && String.valueOf(button.getId()).equals(String.valueOf(id))) {
                    button.setEnabled(!enabled);
                    return;
                }
            }
        } catch (Exception e) {
            System.err.println("[VexView-Remake] dynamicUpdateButton failed: " + e.getMessage());
        }
    }

    private static void updateTextField(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null || !(minecraft.screen instanceof GuiScreen gui)) {
            return;
        }
        try {
            int id = intField(data, "id", -1);
            String text = stringField(data, "text", "");
            if (id < 0) {
                return;
            }
            for (VexComponent component : gui.components()) {
                if (component instanceof TextFieldComponent field && String.valueOf(field.getId()).equals(String.valueOf(id))) {
                    field.setValue(text);
                    return;
                }
            }
        } catch (Exception e) {
            System.err.println("[VexView-Remake] dynamicUpdateTextField failed: " + e.getMessage());
        }
    }

    private static void updateCheckbox(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null || !(minecraft.screen instanceof GuiScreen gui)) {
            return;
        }
        try {
            int id = intField(data, "id", -1);
            boolean checked = boolField(data, "check", false);
            if (id < 0) {
                return;
            }
            for (VexComponent component : gui.components()) {
                if (component instanceof CheckboxComponent box && String.valueOf(box.getId()).equals(String.valueOf(id))) {
                    box.setChecked(checked);
                    return;
                }
            }
        } catch (Exception e) {
            System.err.println("[VexView-Remake] dynamicUpdateCheck failed: " + e.getMessage());
        }
    }

    private static void updateTextArea(String data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null || !(minecraft.screen instanceof GuiScreen gui)) {
            return;
        }
        try {
            int id = intField(data, "id", -1);
            String text = parseTextArray(data);
            if (id < 0) {
                return;
            }
            for (VexComponent component : gui.components()) {
                if (component instanceof TextAreaComponent area && String.valueOf(area.getId()).equals(String.valueOf(id))) {
                    area.setValue(text);
                    return;
                }
            }
        } catch (Exception e) {
            System.err.println("[VexView-Remake] dynamicUpdateTextArea failed: " + e.getMessage());
        }
    }

    private static void apply(String data, boolean list) {
        if (data == null || data.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null || !(minecraft.screen instanceof GuiScreen gui)) {
            return;
        }
        if (list) {
            for (String line : data.split("\n")) {
                for (VexComponent component : gui.components()) {
                    if (component instanceof ScrollingListComponent scrolling && scrolling.getItems() != null) {
                        if (!line.isEmpty()) {
                            scrolling.getItems().add(line);
                        }
                        return;
                    }
                }
            }
            return;
        }
        java.util.AbstractMap.SimpleEntry<String, java.util.Map<String, String>> entry =
                lk.vexview.core.protocol.serializer.ComponentDeserializer.parseEntry(data);
        if (entry != null) {
            VexComponent built = lk.vexview.core.protocol.serializer.ComponentDeserializer.parseComponent(entry.getKey(), entry.getValue());
            if (built != null) {
                gui.components().add(built);
            }
        }
    }

    private static int intField(String data, String field, int def) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(-?\\d+)").matcher(data);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return -1;
    }

    private static boolean boolField(String data, String field, boolean def) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(true|false)").matcher(data);
        if (matcher.find()) {
            return Boolean.parseBoolean(matcher.group(1));
        }
        return false;
    }

    private static String stringField(String data, String field, String def) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]*)\"").matcher(data);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return def;
    }

    private static String parseTextArray(String data) {
        int idx = data.indexOf("\"text\"");
        if (idx < 0) {
            return "";
        }
        int start = data.indexOf('[', idx);
        int end = data.indexOf(']', start);
        if (start < 0 || end < 0) {
            return "";
        }
        String inner = data.substring(start + 1, end);
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < inner.length()) {
            i = inner.indexOf('"', i);
            if (i < 0) {
                break;
            }
            int close = inner.indexOf('"', i + 1);
            if (close < 0) {
                break;
            }
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(inner, i + 1, close);
            i = close + 1;
        }
        return sb.toString();
    }
}
