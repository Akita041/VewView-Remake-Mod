package lk.vexview.core.component.entity;

import lk.vexview.core.component.AbstractComponent;
import lk.vexview.core.protocol.v3.dto.inventory.PlayerProfile;

public class PlayerDrawComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String playerName;
    private PlayerProfile profile;
    private double scale;
    private int rotationYaw;
    private int rotationPitch;
    private String pose;
    private boolean seeMouse = true;

    public PlayerDrawComponent() {
    }

    public PlayerDrawComponent(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override public final String getId() { return this.id; }
    @Override public final int getX() { return this.x; }
    @Override public final int getY() { return this.y; }
    @Override public final int getWidth() { return this.width; }
    @Override public final int getHeight() { return this.height; }
    
    @Override public final String getTypeTag() { return "player_draw"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }

    public final String getPlayerName() { return this.playerName; }
    public final void setPlayerName(String playerName) {
        this.playerName = playerName;
        if (this.profile != null && !this.profile.name().equals(playerName)) {
            this.profile = null;
        }
    }

    public final PlayerProfile getProfile() { return this.profile; }
    public final void setProfile(PlayerProfile profile) {
        this.profile = profile;
        if (profile != null) {
            this.playerName = profile.name();
        }
    }

    public final double getScale() { return this.scale; }
    public final void setScale(double scale) { this.scale = scale; }
    public final int getRotationYaw() { return this.rotationYaw; }
    public final void setRotationYaw(int rotationYaw) { this.rotationYaw = rotationYaw; }
    public final int getRotationPitch() { return this.rotationPitch; }
    public final void setRotationPitch(int rotationPitch) { this.rotationPitch = rotationPitch; }

    public final String getPose() { return this.pose; }
    public final void setPose(String pose) { this.pose = pose; }
    public final boolean isSeeMouse() { return this.seeMouse; }
    public final void setSeeMouse(boolean seeMouse) { this.seeMouse = seeMouse; }
}
