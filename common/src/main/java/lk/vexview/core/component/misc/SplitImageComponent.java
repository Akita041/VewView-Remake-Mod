package lk.vexview.core.component.misc;

import lk.vexview.core.component.AbstractComponent;
public class SplitImageComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String url;
    private int sliceLeft;
    private int sliceTop;
    private int sliceRight;
    private int sliceBottom;
    private int sourceWidth;
    private int sourceHeight;
    private boolean cropped;

    public SplitImageComponent() {
    }

    public SplitImageComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "split_image"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }
    public final String getUrl() { return this.url; }
    public final void setUrl(String url) { this.url = url; }
    public final int getSliceLeft() { return this.sliceLeft; }
    public final void setSliceLeft(int sliceLeft) { this.sliceLeft = sliceLeft; }
    public final int getSliceTop() { return this.sliceTop; }
    public final void setSliceTop(int sliceTop) { this.sliceTop = sliceTop; }
    public final int getSliceRight() { return this.sliceRight; }
    public final void setSliceRight(int sliceRight) { this.sliceRight = sliceRight; }
    public final int getSliceBottom() { return this.sliceBottom; }
    public final void setSliceBottom(int sliceBottom) { this.sliceBottom = sliceBottom; }
    public final int getSourceWidth() { return this.sourceWidth; }
    public final void setSourceWidth(int sourceWidth) { this.sourceWidth = sourceWidth; }
    public final int getSourceHeight() { return this.sourceHeight; }
    public final void setSourceHeight(int sourceHeight) { this.sourceHeight = sourceHeight; }
    public final boolean isCropped() { return this.cropped; }
    public final void setCropped(boolean cropped) { this.cropped = cropped; }
}
