package lk.vexview.client.guide;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.client.gui.renderer.GradientText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class GuideScreen extends Screen {
    private static final List<Page> PAGES = new ArrayList<>();
    private static int index = 0;
    private static boolean open = false;
    private Button next;
    private Button prev;

    public GuideScreen() {
        super(Component.literal("Guide"));
    }

    public static void setContent(String content) {
        PAGES.clear();
        PAGES.add(new Page(content == null ? "" : content));
        index = 0;
        open = true;
    }

    public static void clear() {
        PAGES.clear();
        index = 0;
        open = false;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> {
            clear();
            this.minecraft.setScreen(null);
        }).pos(this.width - 80, this.height - 30).size(70, 20).build());
        this.next = this.addRenderableWidget(Button.builder(Component.literal("Next ->"), button -> {
            if (index < PAGES.size() - 1) {
                index++;
            }
        }).pos(this.width / 2 + 5, this.height - 30).size(70, 20).build());
        this.prev = this.addRenderableWidget(Button.builder(Component.literal("<- Prev"), button -> {
            if (index > 0) {
                index--;
            }
        }).pos(this.width / 2 - 75, this.height - 30).size(70, 20).build());
    }

    private static Page current() {
        if (PAGES.isEmpty() || index < 0 || index >= PAGES.size()) {
            return null;
        }
        return PAGES.get(index);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!open) {
            return;
        }
        this.next.active = index < PAGES.size() - 1;
        this.prev.active = index > 0;
        super.render(graphics, mouseX, mouseY, partialTick);
        Page page = current();
        if (page == null) {
            return;
        }
        int cx = this.width / 2;
        int cy = this.height / 2;
        String[] lines = page.text.split("\n");
        cy -= lines.length * 15 / 2;
        for (int i = 0; i < lines.length; i++) {
            if (GradientText.hasGradient(lines[i])) {
                graphics.drawCenteredString(this.font, GradientText.component(lines[i]), cx, cy + i * 15, -1);
            } else {
                graphics.drawCenteredString(this.font, lines[i], cx, cy + i * 15, -1);
            }
        }
        graphics.drawCenteredString(this.font, Component.literal("Page " + (index + 1) + " / " + PAGES.size()),
                cx, 10, -5592406);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        clear();
        super.onClose();
    }

    public static final class Page {
        public final String text;

        public Page(String text) {
            this.text = text;
        }
    }
}
