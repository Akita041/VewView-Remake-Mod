package lk.vexview.core.protocol.v3.dto.visual;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;

public record TagData(String scope, double x, double y, double z, Direction direction,
                      boolean background, float worldWidth, float worldHeight, ComponentData component) {
    private static final String[] FIELDS = new String[]{"scope", "x", "y", "z", "direction", "background", "worldWidth", "worldHeight", "component"};

    public TagData {
        scope = ComponentData.validateId(scope);
        VisualJson.finite(x, "x");
        VisualJson.finite(y, "y");
        VisualJson.finite(z, "z");
        if (!Float.isFinite(worldWidth) || !Float.isFinite(worldHeight)) {
            throw new IllegalArgumentException("worldWidth and worldHeight must be finite");
        }
        direction = Objects.requireNonNull(direction, "direction");
        component = VisualJson.normalizeComponent(component);
    }

    public static TagData from(JsonObject obj) {
        VisualJson.requireFields(obj, FIELDS);
        return new TagData(VisualJson.readString(obj, "scope"),
                VisualJson.readDecimal(obj, "x").doubleValue(),
                VisualJson.readDecimal(obj, "y").doubleValue(),
                VisualJson.readDecimal(obj, "z").doubleValue(),
                Direction.from(VisualJson.asObject(obj, "direction")),
                VisualJson.readBoolean(obj, "background"),
                VisualJson.readDecimal(obj, "worldWidth").floatValue(),
                VisualJson.readDecimal(obj, "worldHeight").floatValue(),
                VisualJson.readComponent(obj));
    }

    public record Direction(float angleX, float angleY, float angleZ, boolean forPlayer, boolean playerCanSee) {
        private static final String[] FIELDS = new String[]{"angleX", "angleY", "angleZ", "forPlayer", "playerCanSee"};

        public Direction {
            if (!(Float.isFinite(angleX) && Float.isFinite(angleY) && Float.isFinite(angleZ))) {
                throw new IllegalArgumentException("direction angles must be finite");
            }
        }

        public static Direction from(JsonObject obj) {
            VisualJson.requireFields(obj, FIELDS);
            return new Direction(VisualJson.readDecimal(obj, "angleX").floatValue(),
                    VisualJson.readDecimal(obj, "angleY").floatValue(),
                    VisualJson.readDecimal(obj, "angleZ").floatValue(),
                    VisualJson.readBoolean(obj, "forPlayer"),
                    VisualJson.readBoolean(obj, "playerCanSee"));
        }
    }
}
