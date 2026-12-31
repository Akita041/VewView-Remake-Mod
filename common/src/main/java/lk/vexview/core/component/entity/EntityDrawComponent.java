package lk.vexview.core.component.entity;

import lk.vexview.core.component.AbstractComponent;
public class EntityDrawComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String entityType;
    private double scale;
    private int rotationYaw;
    private int rotationPitch;
    private byte[] nbt;
    private boolean seeMouse;

    public EntityDrawComponent() {
    }

    public EntityDrawComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "entity_draw"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }

    public final String getEntityType() { return this.entityType; }
    public final void setEntityType(String entityType) { this.entityType = entityType; }
    public final double getScale() { return this.scale; }
    public final void setScale(double scale) { this.scale = scale; }
    public final int getRotationYaw() { return this.rotationYaw; }
    public final void setRotationYaw(int rotationYaw) { this.rotationYaw = rotationYaw; }
    public final int getRotationPitch() { return this.rotationPitch; }
    public final void setRotationPitch(int rotationPitch) { this.rotationPitch = rotationPitch; }
    public final byte[] getNbt() { return this.nbt; }
    public final void setNbt(byte[] nbt) { this.nbt = nbt; }
    public final boolean isSeeMouse() { return this.seeMouse; }
    public final void setSeeMouse(boolean seeMouse) { this.seeMouse = seeMouse; }
}
