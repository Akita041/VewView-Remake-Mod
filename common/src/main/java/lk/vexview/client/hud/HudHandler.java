package lk.vexview.client.hud;

import com.google.gson.JsonObject;
import lk.vexview.client.hud.HudRenderer;
import lk.vexview.core.protocol.v3.dto.visual.HudElementData;

public final class HudHandler {
    private HudHandler() {
    }

    public static void handle(String subType, JsonObject data) {
        switch (subType) {
            case "normal", "super" -> HudRenderer.addElement(HudElementData.from(data));
            case "remove" -> {
                String id = requireString(data, "id");
                HudRenderer.removeElement(id);
            }
            case "removeall" -> {
                HudRenderer.reset();
                HudImageManager.reset();
                lk.vexview.network.Base64ImageStore.removeAll(lk.vexview.core.protocol.v3.Channel.BASE64_HUD);
            }
            case "minecraft" -> {
                String name = requireString(data, "name");
                if (!(data.has("visible") && data.get("visible").isJsonPrimitive()
                        && data.getAsJsonPrimitive("visible").isBoolean())) {
                    throw new IllegalArgumentException("visible must be a boolean");
                }
                HudRenderer.setVanillaVisible(name, data.get("visible").getAsBoolean());
            }
            default -> throw new IllegalArgumentException("unsupported HUD subtype: " + subType);
        }
    }

    private static String requireString(JsonObject obj, String field) {
        if (!(obj.has(field) && obj.get(field).isJsonPrimitive() && obj.getAsJsonPrimitive(field).isString())) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return obj.get(field).getAsString();
    }
}
