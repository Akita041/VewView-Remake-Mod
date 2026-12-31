package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

final class ComponentJson {
    private ComponentJson() {
    }

    static JsonObject asObject(JsonElement element) {
        if (element != null && element.isJsonObject()) {
            return element.getAsJsonObject();
        }
        return new JsonObject();
    }

    static String getString(JsonObject obj, String key, String def) {
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return el.getAsString();
        }
        return def;
    }

    static int getInt(JsonObject obj, String key, int def) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            return def;
        }
        try {
            return el.getAsInt();
        } catch (RuntimeException e) {
            return def;
        }
    }

    static boolean getBoolean(JsonObject obj, String key, boolean def) {
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isBoolean()) {
            return el.getAsBoolean();
        }
        return def;
    }

    static double getDouble(JsonObject obj, String key, double def) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            return def;
        }
        try {
            return el.getAsDouble();
        } catch (RuntimeException e) {
            return def;
        }
    }

    static String emptyIfNull(String value) {
        return value == null ? "" : value;
    }

    static void writeXYWH(JsonObject obj, int x, int y, int width, int height) {
        obj.addProperty("x", x);
        obj.addProperty("y", y);
        obj.addProperty("width", width);
        obj.addProperty("height", height);
    }

    static void validateSize(int width, int height, String kind) {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException(kind + " width/height must be non-negative");
        }
    }
}
