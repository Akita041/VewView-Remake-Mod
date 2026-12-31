package lk.vexview.core.component.image;

import lk.vexview.core.component.AbstractComponent;
public class Base64ImageComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String data;
    private int imageWidth;
    private int imageHeight;

    public Base64ImageComponent() {
    }

    public Base64ImageComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "base64_image"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }
    public final String getData() { return this.data; }
    public final void setData(String data) { this.data = data; }
    public final void setImageWidth(int imageWidth) { this.imageWidth = imageWidth; }
    public final void setImageHeight(int imageHeight) { this.imageHeight = imageHeight; }
}
