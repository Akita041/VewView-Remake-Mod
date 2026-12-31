package lk.vexview.core.component.button;

import lk.vexview.core.component.AbstractComponent;
public class ButtonComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private String hoverText;
    private String normalUrl;
    private String function;
    private String name;
    private String webUrl;
    private String hoverUrl;
    private String disabledUrl;
    private boolean enabled;

    public ButtonComponent() {
    }

    public ButtonComponent(String id, int x, int y, int width, int height) {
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
    public String getTypeTag() {
        return "button";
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

    public final void setWidth(int width) {
        this.width = width;
    }

    public final void setHeight(int height) {
        this.height = height;
    }

    public final String getText() {
        return this.text;
    }

    public final void setText(String text) {
        this.text = text;
    }

    public final String getHoverText() {
        return this.hoverText;
    }

    public final void setHoverText(String hoverText) {
        this.hoverText = hoverText;
    }

    public final void setNormalUrl(String normalUrl) {
        this.normalUrl = normalUrl;
    }

    public final String getNormalUrl() {
        return this.normalUrl;
    }

    public final String getHoverUrl() {
        return this.hoverUrl;
    }

    public final void setHoverUrl(String hoverUrl) {
        this.hoverUrl = hoverUrl;
    }

    public final String getDisabledUrl() {
        return this.disabledUrl;
    }

    public final void setDisabledUrl(String disabledUrl) {
        this.disabledUrl = disabledUrl;
    }

    public final void setFunction(String function) {
        this.function = function;
    }

    public final String getName() {
        return this.name;
    }

    public final void setName(String name) {
        this.name = name;
    }

    public final String getWebUrl() {
        return this.webUrl;
    }

    public final void setWebUrl(String webUrl) {
        this.webUrl = webUrl;
    }

    public final boolean isEnabled() {
        return this.enabled;
    }

    public final boolean isDisabled() {
        return !this.enabled;
    }

    public final void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public final void setDisabled(boolean disabled) {
        this.enabled = !disabled;
    }
}
