package lk.vexview.client.chat;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lk.vexview.client.gui.renderer.GradientText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ChatScreen extends Screen {
    private static final List<String> CHANNELS = new CopyOnWriteArrayList<>();
    private static final List<String> MESSAGES = new CopyOnWriteArrayList<>();
    private EditBox input;

    public ChatScreen() {
        super(Component.literal("VexView-Remake Chat"));
    }

    public static void registerChannel(String channel) {
        if (channel != null && !channel.isBlank() && !CHANNELS.contains(channel)) {
            CHANNELS.add(channel);
        }
    }

    public static void addMessage(String message) {
        if (message != null) {
            MESSAGES.add(message);
        }
    }

    public static void clear() {
        CHANNELS.clear();
        MESSAGES.clear();
    }

    public static void showMessage(String text, String channel) {
        ChatChannel.showMessage(text, channel);
    }

    @Override
    protected void init() {
        super.init();
        this.input = new EditBox(this.font, 10, this.height - 25, this.width - 20, 20,
                Component.literal("Enter message..."));
        this.addRenderableWidget(this.input);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int y = 10;
        graphics.drawString(this.font, Component.literal("Channels:"), 10, y, -22016);
        y += 16;
        for (String channel : CHANNELS) {
            boolean selected = channel.equals(ChatChannel.getChannel());
            int color = selected ? -16711936 : -1;
            int width = GradientText.width(this.font, channel);
            graphics.fill(12, y - 1, width + 16, y + 14 - 1, selected ? -13408717 : -13421773);
            GradientText.draw(graphics, this.font, channel, 14, y, color);
            y += 16;
        }
        y += 5;
        graphics.drawString(this.font, Component.literal("Messages:"), 10, y, -22016);
        y += 16;
        for (String message : MESSAGES) {
            GradientText.draw(graphics, this.font, message, 15, y, -5592406);
            y += 12;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int y = 26;
        for (String channel : CHANNELS) {
            int width = GradientText.width(this.font, channel) + 16;
            if (mouseX >= 12.0 && mouseX <= (double) width && mouseY >= (double) (y - 1) && mouseY <= (double) (y + 14 - 1)) {
                ChatChannel.setChannel(channel);
                return true;
            }
            y += 16;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.input.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            String text = this.input.getValue();
            if (!text.isBlank()) {
                addMessage("[" + ChatChannel.getChannel() + "] " + text);
                this.input.setValue("");
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return this.input.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
