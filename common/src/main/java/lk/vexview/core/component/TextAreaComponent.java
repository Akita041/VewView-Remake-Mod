package lk.vexview.core.component;


public class TextAreaComponent extends AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String placeholder;
    private int maxLength;
    private int rows;
    private String value;
    private boolean focused;
    private String mainColor;
    private String sideColor;

    public TextAreaComponent() {
    }

    public TextAreaComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "text_area"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }
    public final String getPlaceholder() { return this.placeholder; }
    public final void setPlaceholder(String placeholder) { this.placeholder = placeholder; }
    public final int getMaxLength() { return this.maxLength; }
    public final void setMaxLength(int maxLength) { this.maxLength = maxLength; }
    public final int getRows() { return this.rows; }
    public final void setRows(int rows) { this.rows = rows; }
    public final String getValue() { return this.value; }
    public final void setValue(String value) { this.value = value; }
    public final void setFocused(boolean focused) { this.focused = focused; }
    public final String getMainColor() { return this.mainColor; }
    public final void setMainColor(String mainColor) { this.mainColor = mainColor; }
    public final String getSideColor() { return this.sideColor; }
    public final void setSideColor(String sideColor) { this.sideColor = sideColor; }
}
