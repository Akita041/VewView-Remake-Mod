package lk.vexview.core.component.misc;

import lk.vexview.core.component.AbstractComponent;
import java.util.List;
import lk.vexview.core.component.VexComponent;

public class ListComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private List<VexComponent> children;
    private int contentHeight;
    private int scrollPosition;

    public ListComponent() {
    }

    public ListComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "list"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final List<VexComponent> getChildren() { return this.children; }
    public final void setChildren(List<VexComponent> children) { this.children = children; }
    public final int getContentHeight() {
        if (this.contentHeight > 0) {
            return this.contentHeight;
        }
        return this.height;
    }
    public final void setContentHeight(int contentHeight) { this.contentHeight = contentHeight; }
    public final int getScrollPosition() { return this.scrollPosition; }
    public final void setScrollPosition(int scrollPosition) { this.scrollPosition = Math.max(0, scrollPosition); }
}
