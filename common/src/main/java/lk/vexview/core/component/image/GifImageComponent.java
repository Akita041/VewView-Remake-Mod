package lk.vexview.core.component.image;

import lk.vexview.core.component.AbstractComponent;
public class GifImageComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String data;
    private int imageWidth;
    private int imageHeight;
    private int frames;
    private int delay;

    public GifImageComponent() {
    }

    private GifImageComponent(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public GifImageComponent(String id, int x, int y, int width, int height, String data, int frames, int delay) {
        this(id, x, y, width, height);
        this.data = data;
        this.frames = frames;
        this.delay = delay;
    }

    @Override public final String getId() { return this.id; }
    @Override public final int getX() { return this.x; }
    @Override public final int getY() { return this.y; }
    @Override public final int getWidth() { return this.width; }
    @Override public final int getHeight() { return this.height; }
    
    @Override public final String getTypeTag() { return "gif_image"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }
    public final String getData() { return this.data; }
    public final void setData(String data) { this.data = data; }
    public final void setImageWidth(int imageWidth) { this.imageWidth = imageWidth; }
    public final void setImageHeight(int imageHeight) { this.imageHeight = imageHeight; }
    public final void setFrames(int frames) { this.frames = frames; }
    public final int getDelay() { return this.delay; }
    public final void setDelay(int delay) { this.delay = delay; }
}
