package lk.vexview.core.component;

public class CheckboxComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private boolean checked;
    private String checkColor;
    private String checkedUrl;
    private String uncheckedUrl;

    public CheckboxComponent() {
    }

    public CheckboxComponent(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public final String getId() {
        return this.id;
    }

    @Override
    public final int getX() {
        return this.x;
    }

    @Override
    public final int getY() {
        return this.y;
    }

    @Override
    public final int getWidth() {
        return this.width;
    }

    @Override
    public final int getHeight() {
        return this.height;
    }

    

    @Override
    public final String getTypeTag() {
        return "checkbox";
    }

    public final void setId(String id) {
        this.id = id;
    }

    public final void setX(int x) {
        this.x = x;
    }

    public final void setY(int y) {
        this.y = y;
    }

    public final String getText() {
        return this.text;
    }

    public final void setText(String text) {
        this.text = text;
    }

    public final boolean isChecked() {
        return this.checked;
    }

    public final void setChecked(boolean checked) {
        this.checked = checked;
    }

    public final void setCheckColor(String checkColor) {
        this.checkColor = checkColor;
    }

    public final String getCheckedUrl() {
        return this.checkedUrl;
    }

    public final void setCheckedUrl(String checkedUrl) {
        this.checkedUrl = checkedUrl;
    }

    public final String getUncheckedUrl() {
        return this.uncheckedUrl;
    }

    public final void setUncheckedUrl(String uncheckedUrl) {
        this.uncheckedUrl = uncheckedUrl;
    }
}
