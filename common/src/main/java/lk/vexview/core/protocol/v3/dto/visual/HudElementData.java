package lk.vexview.core.protocol.v3.dto.visual;

import com.google.gson.JsonObject;
import java.math.BigDecimal;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;

public record HudElementData(String id, ComponentData component, int z, int durationTicks,
                             Double anchorX, Double anchorY, boolean rotate) {
    private static final String[] NO_ANCHOR = new String[]{"id", "component", "z", "durationTicks", "rotate"};
    private static final String[] WITH_ANCHOR = new String[]{"id", "component", "z", "durationTicks", "anchorX", "anchorY", "rotate"};

    public HudElementData {
        id = ComponentData.validateId(id);
        component = VisualJson.normalizeComponent(component);
        if (anchorX == null != (anchorY == null)) {
            throw new IllegalArgumentException("anchorX and anchorY must both be present or both be absent");
        }
        if (anchorX != null) {
            checkAnchor(anchorX, "anchorX");
            checkAnchor(anchorY, "anchorY");
        }
    }

    public static HudElementData from(JsonObject obj) {
        boolean hasAnchor = obj != null && (obj.has("anchorX") || obj.has("anchorY"));
        if (hasAnchor) {
            VisualJson.requireFields(obj, WITH_ANCHOR);
        } else {
            VisualJson.requireFields(obj, NO_ANCHOR);
        }
        return new HudElementData(VisualJson.readString(obj, "id"), VisualJson.readComponent(obj),
                VisualJson.readInt(obj, "z"), VisualJson.readInt(obj, "durationTicks"),
                hasAnchor ? readAnchor(obj, "anchorX") : null, hasAnchor ? readAnchor(obj, "anchorY") : null,
                VisualJson.readBoolean(obj, "rotate"));
    }

    private static void checkAnchor(double value, String field) {
        VisualJson.finite(value, field);
        if (value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(field + " must be in [0,1]");
        }
    }

    private static double readAnchor(JsonObject obj, String field) {
        BigDecimal decimal = VisualJson.readDecimal(obj, field);
        if (decimal.signum() < 0 || decimal.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(field + " must be in [0,1]");
        }
        return decimal.doubleValue();
    }
}
