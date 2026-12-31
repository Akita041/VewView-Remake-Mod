package lk.vexview.client.gui.renderer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lk.vexview.core.component.AbstractComponent;
import lk.vexview.core.component.HoverTextComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class HoverTextRenderer {
    private static final Map<String, Long> SHOWN = new HashMap<>();

    private HoverTextRenderer() {
    }

    public static void render(GuiGraphics graphics, HoverTextComponent hover, int mouseX, int mouseY) {
        String id = hover.getId() == null ? "" : hover.getId();
        boolean inside = mouseX >= hover.getX() && mouseX <= hover.getX() + hover.getWidth()
                && mouseY >= hover.getY() && mouseY <= hover.getY() + hover.getHeight();
        if (!inside) {
            SHOWN.remove(id);
            return;
        }
        if (!SHOWN.containsKey(id)) {
            SHOWN.put(id, System.currentTimeMillis());
        }
        int delay = hover.getShowDelay();
        if (delay <= 0) {
            delay = 500;
        }
        if (System.currentTimeMillis() - SHOWN.get(id) < delay) {
            return;
        }
        if (hover.getLines() == null || hover.getLines().isEmpty()) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        for (Object line : hover.getLines()) {
            lines.add(GradientText.component(line != null ? line.toString() : ""));
        }
        graphics.renderTooltip(Minecraft.getInstance().font, lines, Optional.empty(), mouseX, mouseY);
    }
}
