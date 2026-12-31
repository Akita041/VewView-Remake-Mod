package lk.vexview.core.component;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.core.component.VexComponent;

public class ScrollingListComponent extends AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private List<String> items;
    private int scrollPosition;
    private int visibleItemCount;
    private int itemHeight;
    private String itemColor;
    private List<VexComponent> children = new ArrayList<>();

    public ScrollingListComponent() {
    }

    public ScrollingListComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "scrolling_list"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }
    public final List<String> getItems() { return this.items; }
    public final void setItems(List<String> items) { this.items = items; }
    public final int getScrollPosition() { return this.scrollPosition; }
    public final void setScrollPosition(int scrollPosition) { this.scrollPosition = scrollPosition; }
    public final int getVisibleItemCount() { return this.visibleItemCount; }
    public final void setVisibleItemCount(int visibleItemCount) { this.visibleItemCount = visibleItemCount; }
    public final int getItemHeight() { return this.itemHeight; }
    public final void setItemHeight(int itemHeight) { this.itemHeight = itemHeight; }
    public final void setItemColor(String itemColor) { this.itemColor = itemColor; }
    public final List<VexComponent> getChildren() { return this.children; }
}
