package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.text.Normalizer;
import java.util.regex.Pattern;

public record GuiMetadata(int width, int height, int offsetX, int offsetY,
                          boolean closable, boolean inventory, String background, boolean chatOverlay,
                          JsonObject style) {
    private static final Pattern INTEGER = Pattern.compile("-?(?:0|[1-9][0-9]*)");

    public GuiMetadata {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("GUI width/height must be non-negative");
        }
        String normalized = null;
        if (background != null) {
            for (int i = 0; i < background.length(); i++) {
                char character = background.charAt(i);
                if (Character.isHighSurrogate(character)) {
                    if (i + 1 >= background.length() || !Character.isLowSurrogate(background.charAt(i + 1))) {
                        throw new IllegalArgumentException("background contains an unpaired high surrogate");
                    }
                    i++;
                    continue;
                }
                if (Character.isLowSurrogate(character)) {
                    throw new IllegalArgumentException("background contains an unpaired low surrogate");
                }
            }
            normalized = Normalizer.normalize(background, Normalizer.Form.NFC);
        }
        background = normalized;
        style = style == null ? null : style.deepCopy();
    }

    public static GuiMetadata from(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("GUI metadata must be a JSON object");
        }
        JsonObject obj = element.getAsJsonObject();
        int width = readInt(obj, "width");
        int height = readInt(obj, "height");
        int offsetX = readInt(obj, "offsetX");
        int offsetY = readInt(obj, "offsetY");
        boolean closable = readBoolean(obj, "closable");
        boolean inventory = readBoolean(obj, "inventory");
        boolean chatOverlay = readOptionalBoolean(obj, "chatOverlay", false);
        JsonObject style = null;
        if (obj.has("style") && !obj.get("style").isJsonNull()) {
            if (!obj.get("style").isJsonObject()) {
                throw new IllegalArgumentException("metadata style must be a JSON object");
            }
            style = obj.getAsJsonObject("style");
        }
        String background = null;
        if (!obj.has("background")) {
            throw new IllegalArgumentException("metadata background is required");
        }
        if (obj.get("background").isJsonNull()) {
            background = null;
        } else {
            if (!obj.get("background").isJsonPrimitive() || !obj.getAsJsonPrimitive("background").isString()) {
                throw new IllegalArgumentException("metadata background must be a string or null");
            }
            background = obj.get("background").getAsString();
        }
        return new GuiMetadata(width, height, offsetX, offsetY, closable, inventory, background, chatOverlay, style);
    }

    private static int readInt(JsonObject obj, String field) {
        if (!(obj.has(field) && obj.get(field).isJsonPrimitive() && obj.getAsJsonPrimitive(field).isNumber())) {
            throw new IllegalArgumentException("metadata " + field + " must be an integer");
        }
        String text = obj.get(field).getAsString();
        if (!INTEGER.matcher(text).matches()) {
            throw new IllegalArgumentException("metadata " + field + " must be an integer");
        }
        try {
            return Integer.parseInt(text);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("metadata " + field + " must be an integer", e);
        }
    }

    private static boolean readBoolean(JsonObject obj, String field) {
        if (!(obj.has(field) && obj.get(field).isJsonPrimitive() && obj.getAsJsonPrimitive(field).isBoolean())) {
            throw new IllegalArgumentException("metadata " + field + " must be a boolean");
        }
        return obj.get(field).getAsBoolean();
    }

    private static boolean readOptionalBoolean(JsonObject obj, String field, boolean fallback) {
        if (!obj.has(field) || obj.get(field).isJsonNull()) {
            return fallback;
        }
        if (!obj.get(field).isJsonPrimitive() || !obj.getAsJsonPrimitive(field).isBoolean()) {
            throw new IllegalArgumentException("metadata " + field + " must be a boolean");
        }
        return obj.get(field).getAsBoolean();
    }
}
