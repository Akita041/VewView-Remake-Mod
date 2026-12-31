package lk.vexview.core.component.text;

import lk.vexview.core.component.AbstractComponent;
import java.util.List;

public class TextComponent extends lk.vexview.core.component.AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private String color;
    private double scale = 1.0;
    private boolean shadow;
    private String align = "left";
    private List<String> lines;
    private List<String> hoverLines;

    public TextComponent() {
    }

    public TextComponent(String id, int x, int y, int width, int height) {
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
        return "text";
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

    public final String getColor() {
        return this.color;
    }

    public final void setColor(String color) {
        this.color = color;
    }

    public final double getScale() {
        return this.scale;
    }

    public final void setScale(double scale) {
        this.scale = scale;
    }

    public final boolean isShadow() {
        return this.shadow;
    }

    public final void setShadow(boolean shadow) {
        this.shadow = shadow;
    }

    public final String getAlign() {
        return this.align;
    }

    public final void setAlign(String align) {
        this.align = align;
    }

    public final List<String> getLines() {
        return this.lines;
    }

    public final void setLines(List<String> lines) {
        this.lines = lines;
    }

    public final List<String> getHoverLines() {
        return this.hoverLines;
    }

    public final void setHoverLines(List<String> hoverLines) {
        this.hoverLines = hoverLines;
    }
}
