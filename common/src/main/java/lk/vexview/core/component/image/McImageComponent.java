package lk.vexview.core.component.image;

import lk.vexview.core.component.AbstractComponent;
public class McImageComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String location;
    private int imageWidth;
    private int imageHeight;
    private int u;
    private int v;
    private int cropWidth;
    private int cropHeight;

    public McImageComponent() {
    }

    public McImageComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "mc_image"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }
    public final String getLocation() { return this.location; }
    public final void setLocation(String location) { this.location = location; }
    public final int getImageWidth() { return this.imageWidth; }
    public final void setImageWidth(int imageWidth) { this.imageWidth = imageWidth; }
    public final int getImageHeight() { return this.imageHeight; }
    public final void setImageHeight(int imageHeight) { this.imageHeight = imageHeight; }
    public final int getU() { return this.u; }
    public final void setU(int u) { this.u = u; }
    public final int getV() { return this.v; }
    public final void setV(int v) { this.v = v; }
    public final int getCropWidth() { return this.cropWidth; }
    public final void setCropWidth(int cropWidth) { this.cropWidth = cropWidth; }
    public final int getCropHeight() { return this.cropHeight; }
    public final void setCropHeight(int cropHeight) { this.cropHeight = cropHeight; }
}
