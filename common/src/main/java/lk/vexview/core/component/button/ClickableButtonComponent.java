package lk.vexview.core.component.button;

public final class ClickableButtonComponent extends ButtonComponent {
    private String clickableText;
    private boolean clickable;

    public final String getClickableText() {
        return this.clickableText;
    }

    public final void setClickableText(String text) {
        this.clickableText = text;
    }

    public final boolean isClickable() {
        return this.clickable;
    }

    public final void setClickable(boolean clickable) {
        this.clickable = clickable;
    }

    @Override
    public final String getTypeTag() {
        return "clickable_button";
    }
}
