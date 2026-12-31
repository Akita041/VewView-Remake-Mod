package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Objects;
import lk.vexview.core.component.entity.PlayerDrawComponent;
import lk.vexview.core.protocol.v3.dto.inventory.PlayerProfile;

public record PlayerDrawData(String id, int x, int y, int width, int height, String playerName,
                             double scale, int rotationYaw, int rotationPitch, String pose,
                             PlayerProfile profile, boolean seeMouse) implements ComponentData {

    public PlayerDrawData {
        id = ComponentData.validateId(id);
        ComponentJson.validateSize(width, height, "player_draw");
        playerName = ComponentJson.emptyIfNull(playerName);
        pose = ComponentJson.emptyIfNull(pose);
        if (profile != null) {
            if (!playerName.isEmpty() && !playerName.equals(profile.name())) {
                throw new IllegalArgumentException("player name must match profile name");
            }
            playerName = profile.name();
        }
        if (!Double.isFinite(scale) || scale < 0.0) {
            throw new IllegalArgumentException("player scale must be finite and non-negative");
        }
    }

    @Override public String kind() { return "player_draw"; }

    @Override
    public JsonElement payload() {
        JsonObject obj = new JsonObject();
        ComponentJson.writeXYWH(obj, this.x, this.y, this.width, this.height);
        obj.addProperty("playerName", this.playerName);
        if (this.profile != null) {
            obj.add("profile", this.profile.toJson());
        }
        obj.addProperty("scale", BigDecimal.valueOf(this.scale));
        obj.addProperty("rotationYaw", this.rotationYaw);
        obj.addProperty("rotationPitch", this.rotationPitch);
        obj.addProperty("pose", this.pose);
        obj.addProperty("seeMouse", this.seeMouse);
        return obj;
    }

    public PlayerDrawComponent toComponent() {
        PlayerDrawComponent comp = new PlayerDrawComponent(this.id, this.x, this.y, this.width, this.height);
        comp.setPlayerName(this.playerName);
        comp.setProfile(this.profile);
        comp.setScale(this.scale);
        comp.setRotationYaw(this.rotationYaw);
        comp.setRotationPitch(this.rotationPitch);
        comp.setPose(this.pose);
        comp.setSeeMouse(this.seeMouse);
        return comp;
    }

    public static PlayerDrawData from(ComponentData data) {
        Objects.requireNonNull(data, "data");
        if (!"player_draw".equals(data.kind()) && !"playerdraw".equals(data.kind())) {
            throw new IllegalArgumentException("component kind is not player_draw: " + data.kind());
        }
        JsonObject obj = ComponentJson.asObject(data.payload());
        PlayerProfile profile = obj.has("profile") ? PlayerProfile.from(obj.get("profile")) : null;
        return new PlayerDrawData(data.id(), ComponentJson.getInt(obj, "x", 0), ComponentJson.getInt(obj, "y", 0),
                ComponentJson.getInt(obj, "width", 0), ComponentJson.getInt(obj, "height", 0),
                ComponentJson.getString(obj, "playerName", ComponentJson.getString(obj, "player", "")),
                ComponentJson.getDouble(obj, "scale", 1.0), ComponentJson.getInt(obj, "rotationYaw", 0),
                ComponentJson.getInt(obj, "rotationPitch", 0), ComponentJson.getString(obj, "pose", ""),
                profile, ComponentJson.getBoolean(obj, "seeMouse", true));
    }
}
