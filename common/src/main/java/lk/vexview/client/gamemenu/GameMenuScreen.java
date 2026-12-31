package lk.vexview.client.gamemenu;

import lk.vexview.client.gui.url.UrlPromptScreen;
import lk.vexview.client.gui.renderer.GradientText;
import net.minecraft.client.Minecraft;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lk.vexview.core.protocol.PacketType;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.network.NetManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GameMenuScreen extends Screen {
    private static final ResourceLocation LOGO = ResourceLocation.fromNamespaceAndPath("vexview", "textures/broad.png");
    private static volatile boolean enabled = false;
    private static long nextReport;
    private static String website = "";
    private static String title = "";
    private static List<String> lines = new ArrayList<>();
    private boolean hasLogo;

    public GameMenuScreen() {
        super(Component.literal("VexView-Remake Menu"));
    }

    public static void setContent(String data) {
        if (data == null || "NO".equals(data)) {
            reset();
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof GameMenuScreen) mc.setScreen(new PauseScreen(true));
            return;
        }
        enabled = true;
        website = "";
        title = "";
        lines = new ArrayList<>();
        String[] parts = data.split("<##>", -1);
        int start = parts.length > 0 && "<GameMenu>".equals(parts[0]) ? 1 : 0;
        if (parts.length > start) {
            website = parts[start];
        }
        if (parts.length > start + 1) {
            title = parts[start + 1];
        }
        if (parts.length > start + 2) {
            lines.addAll(Arrays.asList(parts[start + 2].split("<#>", -1)));
        }
        // The player may already be paused when the server finishes version verification.
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof GameMenuScreen) {
            mc.setScreen(new GameMenuScreen());
        } else {
            Screen replacement = tryOpenOnPause(mc.screen);
            if (replacement != null) mc.setScreen(replacement);
        }
    }

    public static void reset() {
        enabled = false;
        nextReport = 0;
        website = "";
        title = "";
        lines.clear();
    }

    private static boolean hasWebsite() {
        if (website == null || website.isBlank() || "none".equalsIgnoreCase(website)) {
            return false;
        }
        try {
            URI uri = new URI(website);
            return uri.getHost() != null && ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns a new {@link GameMenuScreen} if a pause screen should be replaced,
     * otherwise {@code null}. Called by the loader's screen-open hook.
     */
    public static Screen tryOpenOnPause(Screen current) {
        if (enabled && current instanceof PauseScreen pause && pause.showsPauseMenu()
                && Minecraft.getInstance().getConnection() != null) {
            long now = net.minecraft.Util.getMillis();
            if (now >= nextReport) {
                nextReport = now + 3000L;
                try {
                    NetManager.sendToServer(new VexPacket(PacketType.GAME_MENU, "open", ""));
                } catch (RuntimeException e) {
                    com.mojang.logging.LogUtils.getLogger().warn("[VV] ESC notification failed", e);
                }
            }
            return new GameMenuScreen();
        }
        return null;
    }

    @Override
    protected void init() {
        super.init();
        hasLogo = minecraft.getResourceManager().getResource(LOGO).isPresent();
        int x = this.width / 2 - 110;
        int y = this.height / 2 - 55;
        this.addRenderableWidget(Button.builder(Component.translatable("menu.returnToGame"),
                button -> this.minecraft.setScreen(null)).pos(x, y).size(100, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("menu.vexview.website"), button -> {
            if (hasWebsite()) minecraft.setScreen(new UrlPromptScreen(website, this));
        }).pos(x, y + 22).size(100, 20).build()).active = hasWebsite();
        this.addRenderableWidget(Button.builder(Component.translatable("menu.options"), button ->
                this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))).pos(x, y + 44).size(100, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("menu.disconnect"), button -> {
            button.active = false;
            leaveServer();
        }).pos(x, y + 66).size(100, 20).build());
    }

    private void leaveServer() {
        Minecraft mc = this.minecraft;
        boolean local = mc.isLocalServer();
        var server = mc.getCurrentServer();
        reset();
        // As in PauseScreen, close the world, unload it, then replace the progress screen.
        if (mc.level != null) mc.level.disconnect();
        if (local) {
            mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
        } else {
            mc.disconnect();
        }
        TitleScreen home = new TitleScreen();
        if (local) mc.setScreen(home);
        else if (server != null && server.isRealm()) mc.setScreen(new RealmsMainScreen(home));
        else mc.setScreen(new JoinMultiplayerScreen(home));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Screen.render already draws the background and widgets in 1.21.1.
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = this.width / 2 + 10;
        int y = this.height / 2 - 55;
        if (GradientText.hasGradient(title)) {
            graphics.drawCenteredString(this.font, GradientText.component(title), this.width / 2, 28, 0xFFFFFF);
        } else {
            graphics.drawCenteredString(this.font, title, this.width / 2, 28, 0xFFFFFF);
        }
        if (hasLogo) {
            graphics.blit(LOGO, x, y, 0, 0.0f, 0.0f, 150, 152, 150, 152);
        } else {
            // Neither reference archive bundles broad.png. Keep text readable without a resource pack.
            graphics.fill(x, y, x + 150, y + 152, 0x80000000);
        }
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (!line.isEmpty()) GradientText.draw(graphics, this.font, line, x + 4, y + 4 + i * 10, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
