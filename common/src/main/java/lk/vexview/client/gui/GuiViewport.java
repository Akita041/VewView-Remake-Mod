package lk.vexview.client.gui;

import java.util.List;
import lk.vexview.core.component.VexComponent;

/** Uniform transform in Minecraft GUI units, shared by rendering and input. */
record GuiViewport(float x, float y, float scale) {
    static GuiViewport fit(int sw, int sh, int width, int height, List<VexComponent> components, boolean auto) {
        if (sw <= 0 || sh <= 0) return new GuiViewport(0, 0, 1);
        float left = 0, top = 0, right = width, bottom = height;
        for (VexComponent part : components) {
            left = Math.min(left, part.getX());
            top = Math.min(top, part.getY());
            right = Math.max(right, (float) part.getX() + Math.max(0, part.getWidth()));
            bottom = Math.max(bottom, (float) part.getY() + Math.max(0, part.getHeight()));
        }
        // Minecraft already applied its integer GUI scale. Only apply the remaining fraction.
        float preferred = auto ? Math.min(sw / 320f, sh / 240f) : 1f;
        float padding = Math.min(4f * preferred, Math.min(sw, sh) / 8f);
        float scale = Math.min(preferred, Math.min(
                (sw - 2 * padding) / Math.max(1, right - left),
                (sh - 2 * padding) / Math.max(1, bottom - top)));
        // Keep the panel centered unless an overhanging control would be clipped.
        float x = Math.max(padding - left * scale, Math.min((sw - width * scale) / 2, sw - padding - right * scale));
        float y = Math.max(padding - top * scale, Math.min((sh - height * scale) / 2, sh - padding - bottom * scale));
        return new GuiViewport(x, y, scale);
    }

    int localX(double screenX) { return (int) Math.floor((screenX - x) / scale); }
    int localY(double screenY) { return (int) Math.floor((screenY - y) / scale); }
}
