package lk.vexview.core.component;

import java.util.List;

public class HoverTextComponent extends AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private List<String> lines;
    private int showDelay;
    private String color;

    public HoverTextComponent() {
    }

    public HoverTextComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "hover_text"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final List<String> getLines() { return this.lines; }
    public final void setLines(List<String> lines) { this.lines = lines; }
    public final int getShowDelay() { return this.showDelay; }
    public final void setShowDelay(int showDelay) { this.showDelay = showDelay; }
    public final void setColor(String color) { this.color = color; }
}
