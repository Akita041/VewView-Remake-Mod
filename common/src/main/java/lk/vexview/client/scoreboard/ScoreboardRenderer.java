package lk.vexview.client.scoreboard;

import lk.vexview.VexKeyBinding;
import lk.vexview.client.gui.renderer.GradientText;
import lk.vexview.client.resource.TextureManager;
import lk.vexview.core.component.text.TextComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class ScoreboardRenderer {
    private static TextComponent page;
    private static boolean visible = true;
    private static String background;

    private ScoreboardRenderer() {}

    public static void clear() {
        visible = true;
        page = null;
        background = null;
    }

    static void update(TextComponent text, String image) {
        if (text.getLines() == null || text.getLines().isEmpty()) {
            text.setLines(java.util.List.of(text.getText().replace("\\n", "\n").split("\\R", -1)));
        }
        page = text;
        if (image == null) return; // A page refresh retains the current skin.
        background = null;
        String[] parts = image.split("<&>", -1);
        if (parts.length != 5) return;
        try {
            int w = Integer.parseInt(parts[3]), h = Integer.parseInt(parts[4]);
            if (w > 0 && h > 0 && w <= 8192 && h <= 8192) {
                background = parts[0];
            }
        } catch (NumberFormatException ignored) {
            // Keep the text visible even if the image descriptor is invalid.
        }
    }

    public static void tick() {
        if (VexKeyBinding.SCOREBOARD.consumeClick()) visible = !visible;
    }

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (!visible || page == null || mc.player == null) return;
        int center = graphics.guiWidth() / 2;
        var lines = page.getLines();
        int panelWidth = lines.stream().mapToInt(line -> GradientText.width(mc.font, line)).max().orElse(0) + 20;
        int panelHeight = (lines.size() + 1) * 12 + 8;
        int left = center - panelWidth / 2;
        var texture = TextureManager.getTexture(background);
        if (texture != null) {
            graphics.blit(texture, left, 10, 0f, 0f, panelWidth, panelHeight, panelWidth, panelHeight);
        } else {
            graphics.fill(left, 10, center + panelWidth / 2, 10 + panelHeight, 0x80000000);
        }
        // V3 reserves the title row at y=12. The first page line starts at y=24.
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (GradientText.hasGradient(line)) {
                graphics.drawCenteredString(mc.font, GradientText.component(line), center, 24 + 12 * i, -1);
            } else {
                graphics.drawCenteredString(mc.font, line, center, 24 + 12 * i, -1);
            }
        }
    }
}
