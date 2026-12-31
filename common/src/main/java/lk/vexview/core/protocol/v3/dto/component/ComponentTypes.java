package lk.vexview.core.protocol.v3.dto.component;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class ComponentTypes {
    private static final Set<String> TYPES = Collections.unmodifiableSet(new LinkedHashSet<>(Set.of(
            "text", "button", "clickable_button", "checkbox", "hover_text", "text_field", "text_area",
            "image", "base64_image", "gif_image", "mc_image", "split_image", "entity_draw", "player_draw",
            "slot", "list", "scrolling_list")));

    private ComponentTypes() {
    }

    public static boolean isSupported(String type) {
        return type != null && TYPES.contains(type);
    }

    public static String requireSupported(String type) {
        if (!isSupported(type)) {
            throw new IllegalArgumentException("unsupported renderer kind: " + type);
        }
        return type;
    }
}
