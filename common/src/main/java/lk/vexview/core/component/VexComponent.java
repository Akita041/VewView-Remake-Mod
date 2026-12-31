package lk.vexview.core.component;

/**
 * Common component contract. Mirrors the plugin-side VexComponent.
 */
public interface VexComponent {
    String getId();

    int getX();

    int getY();

    int getWidth();

    int getHeight();

    String getTypeTag();
}
