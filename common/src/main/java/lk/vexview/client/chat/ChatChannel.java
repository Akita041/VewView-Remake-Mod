package lk.vexview.client.chat;

import lk.vexview.client.hud.HudRenderer;

public final class ChatChannel {
    private static String channel = "global";

    private ChatChannel() {
    }

    public static String getChannel() {
        return channel;
    }

    public static void setChannel(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        channel = value;
        HudRenderer.showText("[Chat: " + channel + "]", 5, 5, -22016, -1, "vexview_chat_channel");
    }

    public static void showMessage(String text, String channelName) {
        net.minecraft.client.Minecraft.getInstance().execute(() -> {
            String ch = channelName == null || channelName.isBlank() ? "global" : channelName;
            String msg = text == null ? "" : text;
            if (net.minecraft.client.Minecraft.getInstance().player != null) {
                net.minecraft.client.Minecraft.getInstance().player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("[" + ch + "] " + msg), false);
            }
            ChatScreen.addMessage("[" + ch + "] " + msg);
        });
    }
}
