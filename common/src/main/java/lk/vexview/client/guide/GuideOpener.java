package lk.vexview.client.guide;

import lk.vexview.client.guide.GuideScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class GuideOpener {
    private GuideOpener() {
    }

    public static void open(String content) {
        Minecraft.getInstance().execute(() -> {
            if (content != null && !content.isBlank() && !"null".equalsIgnoreCase(content)) {
                GuideScreen.setContent(content);
            } else {
                GuideScreen.setContent("");
            }
            Minecraft.getInstance().setScreen(new GuideScreen());
        });
    }
}
