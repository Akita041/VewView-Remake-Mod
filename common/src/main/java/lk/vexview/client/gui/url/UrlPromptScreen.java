package lk.vexview.client.gui.url;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class UrlPromptScreen extends Screen {
    private final String url;
    private final Screen previous;

    public UrlPromptScreen(String url, Screen previous) {
        super(Component.translatable("screen.vexview.open_url.screen"));
        this.url = url;
        this.previous = previous;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.vexview.open_url.open"), button -> {
            Util.getPlatform().openUri(this.url);
            Minecraft.getInstance().setScreen(this.previous);
        }).pos(cx - 80, cy + 10).size(70, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.vexview.open_url.cancel"), button ->
                Minecraft.getInstance().setScreen(this.previous)).pos(cx + 10, cy + 10).size(70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, Component.translatable("screen.vexview.open_url.title"),
                this.width / 2, this.height / 2 - 20, -43691);
        graphics.drawCenteredString(this.font, Component.literal(this.url), this.width / 2, this.height / 2 - 5, -5592321);
    }
}
