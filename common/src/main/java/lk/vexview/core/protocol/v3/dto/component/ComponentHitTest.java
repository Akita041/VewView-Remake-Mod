package lk.vexview.core.protocol.v3.dto.component;

import java.util.List;
import java.util.Optional;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.ScrollingListComponent;
import lk.vexview.core.component.misc.ListComponent;

public final class ComponentHitTest {
    private ComponentHitTest() {
    }

    public static Optional<Hit> hit(List<? extends VexComponent> components, double x, double y) {
        if (components == null) {
            return Optional.empty();
        }
        for (int i = components.size() - 1; i >= 0; i--) {
            Hit hit = hit(components.get(i), x, y, 0, 0, null);
            if (hit != null) {
                return Optional.of(hit);
            }
        }
        return Optional.empty();
    }

    private static Hit hit(VexComponent component, double x, double y, int offX, int offY, String parentId) {
        if (component == null) {
            return null;
        }
        if (!contains(offX + component.getX(), offY + component.getY(), component.getWidth(), component.getHeight(), x, y)) {
            return null;
        }
        if (component instanceof ListComponent list && list.getChildren() != null) {
            int scroll = list.getScrollPosition();
            for (int i = list.getChildren().size() - 1; i >= 0; i--) {
                Object child = list.getChildren().get(i);
                if (!(child instanceof VexComponent childComponent)) {
                    continue;
                }
                Hit nested = hit(childComponent, x, y, offX + list.getX(), offY + list.getY() - scroll, list.getId());
                if (nested != null) {
                    return nested;
                }
            }
            return null;
        }
        if (component instanceof ScrollingListComponent scrolling && scrolling.getChildren() != null) {
            int itemHeight = scrolling.getItemHeight() > 0 ? scrolling.getItemHeight() : 20;
            int scroll = Math.max(0, scrolling.getScrollPosition()) * itemHeight;
            for (int i = scrolling.getChildren().size() - 1; i >= 0; i--) {
                Object child = scrolling.getChildren().get(i);
                Hit nested = hit((VexComponent) child, x, y, offX + scrolling.getX(), offY + scrolling.getY() - scroll, scrolling.getId());
                if (nested != null) {
                    return nested;
                }
            }
            return null;
        }
        return new Hit(component, parentId, (int) Math.floor(x), (int) Math.floor(y));
    }

    private static boolean contains(int x, int y, int width, int height, double px, double py) {
        return width >= 0 && height >= 0 && px >= (double) x && py >= (double) y
                && px < (double) (x + width) && py < (double) (y + height);
    }

    public record Hit(VexComponent component, String parentComponentId, int absoluteX, int absoluteY) {
    }
}
