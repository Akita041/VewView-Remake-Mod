package lk.vexview.client.hud;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.Arrays;
import lk.vexview.core.component.AbstractComponent;
import lk.vexview.client.gui.renderer.ComponentRenderer;
import lk.vexview.client.gui.renderer.GradientText;
import lk.vexview.core.component.button.ButtonComponent;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.core.protocol.v3.dto.component.ComponentFactory;
import lk.vexview.core.protocol.v3.dto.visual.HudElementData;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.network.NetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

/**
 * Renders server-pushed HUD elements (buttons / text / images).
 */
public class HudRenderer {
    private static final List<Element> ELEMENTS = new CopyOnWriteArrayList<>();
    private static final Map<UUID, List<Element>> PER_PLAYER = Collections.synchronizedMap(new HashMap<>());
    private static final Map<String, Boolean> VANILLA_VISIBLE = new ConcurrentHashMap<>();

    private HudRenderer() {
    }

    public static void addElement(HudElementData data) {
        AbstractComponent component = ComponentFactory.create(data.component());
        if (component == null) {
            return;
        }
        ButtonElement element = new ButtonElement(data, component);
        add(element);
        ELEMENTS.removeIf(other -> other != element && other.id.equals(data.id()));
        synchronized (PER_PLAYER) {
            for (List<Element> list : PER_PLAYER.values()) {
                list.removeIf(other -> other.id.equals(data.id()));
            }
        }
    }

    private static void add(Element element) {
        if (element.player == null) {
            ELEMENTS.add(element);
        } else {
            PER_PLAYER.computeIfAbsent(element.player, ignored -> new CopyOnWriteArrayList<>()).add(element);
        }
    }

    public static void removeElement(String id) {
        ELEMENTS.removeIf(element -> element.id.equals(id));
        synchronized (PER_PLAYER) {
            for (List<Element> list : PER_PLAYER.values()) {
                list.removeIf(element -> element.id.equals(id));
            }
        }
    }

    public static void showText(String text, int x, int y, int color, int bgColor, String id) {
        TextElement element = new TextElement(text, x, y, color, bgColor, id);
        ELEMENTS.removeIf(other -> other.id.equals(id));
        add(element);
    }

    public static void setVanillaVisible(String name, boolean visible) {
        VANILLA_VISIBLE.put(name, visible);
    }

    public static boolean isVisible(String name) {
        return VANILLA_VISIBLE.getOrDefault(name, Boolean.TRUE);
    }

    public static void reset() {
        ELEMENTS.clear();
        synchronized (PER_PLAYER) {
            PER_PLAYER.clear();
        }
        VANILLA_VISIBLE.clear();
    }

    public static void tick() {
        lk.vexview.client.gamemenu.VersionChecker.tick();
        lk.vexview.VexKeyBinding.tick();
        for (Element element : ELEMENTS) {
            element.tick();
        }
        synchronized (PER_PLAYER) {
            for (List<Element> list : PER_PLAYER.values()) {
                for (Element element : list) {
                    element.tick();
                }
            }
        }
        ELEMENTS.removeIf(Element::expired);
        synchronized (PER_PLAYER) {
            for (List<Element> list : PER_PLAYER.values()) {
                list.removeIf(Element::expired);
            }
            PER_PLAYER.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        }
    }

    private static List<Element> visible(Minecraft minecraft) {
        List<Element> visible = new ArrayList<>(ELEMENTS);
        List<Element> perPlayer = PER_PLAYER.get(minecraft.player.getUUID());
        if (perPlayer != null) visible.addAll(perPlayer);
        visible.sort(Comparator.comparingInt(element -> element.z));
        return visible;
    }

    public static void openCursor() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.screen == null && !mc.options.hideGui
                && visible(mc).stream().anyMatch(element -> element instanceof ButtonElement buttonElement && buttonElement.component instanceof ButtonComponent)) {
            mc.setScreen(new CursorScreen());
        }
    }

    // A real screen releases the mouse and keeps a HUD click from attacking in the world.
    private static final class CursorScreen extends Screen {
        CursorScreen() { super(Component.translatable("key.vexview.cursor")); }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}
        @Override public boolean mouseClicked(double mx, double my, int key) {
            if (key != 0 || minecraft.player == null || minecraft.options.hideGui) return false;
            List<Element> elements = visible(minecraft);
            for (int i = elements.size() - 1; i >= 0; i--) {
                if (!(elements.get(i) instanceof ButtonElement buttonElement) || buttonElement.expired()
                        || !(buttonElement.component instanceof ButtonComponent button) || !button.isEnabled()) continue;
                if (button instanceof lk.vexview.core.component.button.ClickableButtonComponent cb && !cb.isClickable()) continue;
                int w = ComponentRenderer.width(button), h = ComponentRenderer.height(button);
                int x = resolve(buttonElement.x, buttonElement.anchorX, width, w), y = resolve(buttonElement.y, buttonElement.anchorY, height, h);
                if (mx >= x && mx < x + w && my >= y && my < y + h) {
                    NetManager.sendToServer(new VexPacket("hud_button", "click", buttonElement.id));
                    onClose();
                    return true;
                }
            }
            return false;
        }
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || (ELEMENTS.isEmpty() && PER_PLAYER.isEmpty())) return;
        List<Element> visible = visible(minecraft);
        boolean cursor = minecraft.screen instanceof CursorScreen;
        var window = minecraft.getWindow();
        double mouseX = cursor ? minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth() : -1000000;
        double mouseY = cursor ? minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight() : -1000000;
        for (Element element : visible) {
            if (element.expired()) {
                continue;
            }
            if (element instanceof ButtonElement button) {
                AbstractComponent component = button.component;
                int w = ComponentRenderer.width(component);
                int h = ComponentRenderer.height(component);
                int x = resolve(button.x, button.anchorX, minecraft.getWindow().getGuiScaledWidth(), w);
                int y = resolve(button.y, button.anchorY, minecraft.getWindow().getGuiScaledHeight(), h);
                graphics.pose().pushPose();
                graphics.pose().translate(x - component.getX(), y - component.getY(), button.z);
                if (component instanceof lk.vexview.core.component.image.Base64ImageComponent base64) {
                    lk.vexview.client.gui.renderer.Base64ImageRenderer.render(graphics, base64, Channel.BASE64_HUD);
                } else {
                    ComponentRenderer.render(graphics, component, (int) mouseX - (x - component.getX()), (int) mouseY - (y - component.getY()));
                }
                graphics.pose().popPose();
            } else if (element instanceof TextElement text) {
                float alpha = text.maxLife <= 0 ? 1.0f : Math.min(1.0f, (1.0f - (float) text.life / (float) text.maxLife) * 2.0f);
                int color = Math.round(alpha * 255.0f) << 24 | text.color & 0xFFFFFF;
                int lineHeight = text.lineHeight > 0 ? (int) (10.0 * text.lineHeight) : 10;
                int y = resolve(text.y, text.anchorY, minecraft.getWindow().getGuiScaledHeight(), text.lines.size() * lineHeight);
                for (int i = 0; i < text.lines.size(); i++) {
                    String line = text.lines.get(i);
                    int x = resolve(text.x, text.anchorX, minecraft.getWindow().getGuiScaledWidth(),
                            GradientText.width(minecraft.font, line));
                    GradientText.draw(graphics, minecraft.font, line, x, y + i * lineHeight, color);
                }
            }
        }
        graphics.flush();
    }

    private static int resolve(int value, double anchor, int extent, int size) {
        if (anchor == 1.0) {
            return extent - size;
        }
        if (anchor >= 0.0 && anchor <= 1.0) {
            return (int) Math.round(Math.max(0, extent - size) * anchor);
        }
        if (value < -1) {
            return extent + value;
        }
        if (value == -1) {
            return (extent - size) / 2;
        }
        return value;
    }

    private static class Element {
        int x;
        int y;
        int z;
        String id;
        UUID player;
        int maxLife;
        int life;
        double anchorX = -1.0;
        double anchorY = -1.0;

        void tick() {
            this.life++;
        }

        boolean expired() {
            return this.maxLife > 0 && this.life >= this.maxLife;
        }
    }

    private static final class ButtonElement extends Element {
        final AbstractComponent component;

        ButtonElement(HudElementData data, AbstractComponent component) {
            this.component = component;
            this.x = component.getX();
            this.y = component.getY();
            this.z = data.z();
            this.id = data.id();
            this.maxLife = data.durationTicks();
            this.anchorX = data.anchorX() != null ? data.anchorX() : -1.0;
            this.anchorY = data.anchorY() != null ? data.anchorY() : -1.0;
        }
    }

    private static final class TextElement extends Element {
        List<String> lines;
        int color;
        double lineHeight = 1.0;

        TextElement(String text, int x, int y, int color, int bgColor, String id) {
            this.lines = text != null ? Arrays.asList(text.split("\n")) : Collections.emptyList();
            this.color = color;
            this.x = x;
            this.y = y;
            this.z = 0;
            this.id = id;
            this.maxLife = -1;
        }
    }
}
