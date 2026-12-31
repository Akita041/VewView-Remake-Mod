package lk.vexview.core.component;


public class TextFieldComponent extends AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String placeholder;
    private int maxLength;
    private String value;
    private boolean focused;
    private boolean masked;
    private String mainColor;
    private String sideColor;

    public TextFieldComponent() {
    }

    public TextFieldComponent(String id, int x, int y, int width, int height) {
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
    
    @Override public final String getTypeTag() { return "text_field"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final void setWidth(int width) { this.width = width; }
    public final void setHeight(int height) { this.height = height; }
    public final String getPlaceholder() { return this.placeholder; }
    public final void setPlaceholder(String placeholder) { this.placeholder = placeholder; }
    public final int getMaxLength() { return this.maxLength; }
    public final void setMaxLength(int maxLength) { this.maxLength = maxLength; }
    public final String getValue() { return this.value; }
    public final void setValue(String value) { this.value = value; }
    public final boolean isFocused() { return this.focused; }
    public final void setFocused(boolean focused) { this.focused = focused; }
    public final boolean isMasked() { return this.masked; }
    public final void setMasked(boolean masked) { this.masked = masked; }
    public final String getMainColor() { return this.mainColor; }
    public final void setMainColor(String mainColor) { this.mainColor = mainColor; }
    public final String getSideColor() { return this.sideColor; }
    public final void setSideColor(String sideColor) { this.sideColor = sideColor; }
}
