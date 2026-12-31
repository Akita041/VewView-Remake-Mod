package lk.vexview.core.component;

/**
 * Base class for all client components.
 */
public abstract class AbstractComponent implements VexComponent {
    @Override
    public abstract String getTypeTag();

    @Override
    public String getId() {
        return getTypeTag();
    }

    @Override
    public int getWidth() {
        return 0;
    }

    @Override
    public int getHeight() {
        return 0;
    }
}
