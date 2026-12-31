package lk.vexview.client.gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lk.vexview.core.component.AbstractComponent;
import lk.vexview.client.gui.renderer.ComponentRenderer;
import lk.vexview.client.gui.renderer.ChatOverlayRenderer;
import lk.vexview.client.gui.renderer.UiShape;
import lk.vexview.client.gui.style.UiStyle;
import lk.vexview.client.gui.url.UrlPromptScreen;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.CheckboxComponent;
import lk.vexview.core.component.SlotComponent;
import lk.vexview.core.component.TextAreaComponent;
import lk.vexview.core.component.TextFieldComponent;
import lk.vexview.core.component.ScrollingListComponent;
import lk.vexview.core.component.button.ButtonComponent;
import lk.vexview.core.component.button.ClickableButtonComponent;
import lk.vexview.core.component.misc.ListComponent;
import lk.vexview.core.component.text.TextComponent;
import lk.vexview.core.protocol.v3.dto.component.ActionJson;
import lk.vexview.core.protocol.v3.dto.component.ComponentData;
import lk.vexview.core.protocol.v3.dto.component.ComponentFactory;
import lk.vexview.core.protocol.v3.dto.component.ComponentHitTest;
import lk.vexview.core.protocol.v3.dto.component.ComponentLayout;
import lk.vexview.core.protocol.v3.dto.component.ComponentTypes;
import lk.vexview.core.protocol.v3.dto.component.GuiMetadata;
import lk.vexview.core.protocol.v3.dto.component.GuiUpdate;
import lk.vexview.core.protocol.v3.dto.component.SeqGate;
import lk.vexview.network.NetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GuiScreen extends Screen {
    private final List<VexComponent> components = new ArrayList<>();
    private final int width;
    private final int height;
    private int offsetX;
    private int offsetY;
    private boolean closable = true;
    private boolean inventory;
    private boolean chatOverlay;
    private UiStyle style = UiStyle.NONE;
    private net.minecraft.world.item.ItemStack cursor = net.minecraft.world.item.ItemStack.EMPTY;
    private UUID viewInstanceId;
    private long actionSeq;
    private boolean closed;
    private boolean replaced;
    private final SeqGate gate = new SeqGate();
    private String parentId;
    private ResourceLocation background;
    private String backgroundRef;
    private VexComponent focused;
    private VexComponent hovered;

    public GuiScreen(String title, int width, int height) {
        super(Component.literal(title));
        this.width = width;
        this.height = height;
    }

    public void addComponent(VexComponent component) {
        if (component != null) {
            this.components.add(component);
        }
    }

    public void setBackground(ResourceLocation location) {
        this.background = location;
    }

    public void setMetadata(GuiMetadata metadata, UUID viewInstanceId) {
        if (metadata == null) {
            throw new IllegalArgumentException("metadata must not be null");
        }
        this.backgroundRef = metadata.background();
        this.offsetX = metadata.offsetX();
        this.offsetY = metadata.offsetY();
        this.closable = metadata.closable();
        this.inventory = metadata.inventory();
        this.chatOverlay = metadata.chatOverlay();
        this.style = UiStyle.parse(metadata.style());
        this.viewInstanceId = viewInstanceId;
    }

    public List<VexComponent> components() {
        return this.components;
    }

    public boolean acceptsActionKeys() {
        return focused == null;
    }

    /** Login-style full-screen GUIs should not be covered by Minecraft's tutorial/system toasts. */
    public boolean hidesToasts() {
        return this.chatOverlay && this.style.modern;
    }

    public void closeIfCurrent(String id) {
        if (viewInstanceId != null && viewInstanceId.toString().equals(id)) onClose();
    }

    public void markReplaced() {
        this.replaced = true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        GuiViewport view = viewport();
        int lx = view.localX(mouseX);
        int ly = view.localY(mouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(view.x(), view.y(), 0.0f);
        graphics.pose().scale(view.scale(), view.scale(), 1.0f);
        if (backgroundRef != null && !backgroundRef.isBlank()) {
            background = lk.vexview.client.resource.TextureManager.getTexture(backgroundRef);
        }
        boolean splitLayout = this.style.split && this.style.cardEnabled;
        if (this.background != null) {
            if (splitLayout) {
                drawSplitBackground(graphics);
            } else {
                graphics.blit(this.background, 0, 0, 0.0f, 0.0f, this.width, this.height, this.width, this.height);
            }
        }
        if (this.style.modern) {
            if ((this.style.scrim >>> 24) != 0 || (this.style.scrimBottom >>> 24) != 0) {
                graphics.fillGradient(0, 0, this.width, this.height, this.style.scrim, this.style.scrimBottom);
            }
            if (this.style.cardEnabled) {
                if (splitLayout && this.style.cardX > 0) {
                    graphics.fill(this.style.cardX - 3, 0, this.style.cardX, this.height, 0x55000000);
                }
                UiShape.panel(graphics, this.style.cardX, this.style.cardY, this.style.cardWidth, this.style.cardHeight,
                        this.style.cardRadius, this.style.cardBorderColor, this.style.cardColor, this.style.cardShadow,
                        this.style.cardBevel, this.style.cardBorderWidth);
            }
        }
        this.hovered = null;
        for (VexComponent component : this.components) {
            graphics.pose().pushPose();
            ComponentRenderer.render(graphics, component, lx, ly, this.style);
            graphics.pose().popPose();
            if (contains(lx, ly, component)) {
                this.hovered = component;
            }
        }
        String tooltip = null;
        if (this.hovered instanceof lk.vexview.core.component.text.TextComponent text) {
            if (text.getHoverLines() != null && !text.getHoverLines().isEmpty()) {
                tooltip = String.join("\n", text.getHoverLines());
            }
        } else if (this.hovered instanceof ButtonComponent button) {
            if (button.getHoverText() != null && !button.getHoverText().isEmpty()) {
                tooltip = button.getHoverText();
            }
        }
        int formTop = this.height;
        for (VexComponent component : this.components) {
            if (component != null) {
                formTop = Math.min(formTop, component.getY());
            }
        }
        if (this.chatOverlay) {
            int chatX = splitLayout ? this.style.cardX : 0;
            int chatY = splitLayout ? this.style.cardY : 0;
            int chatWidth = splitLayout ? this.style.cardWidth : this.width;
            int chatHeight = splitLayout ? Math.max(1, formTop) : this.height;
            ChatOverlayRenderer.render(graphics, chatX, chatY, chatWidth, chatHeight, this.style.chat);
        }
        graphics.pose().popPose();
        if (tooltip != null && !tooltip.isEmpty()) {
            graphics.renderTooltip(Minecraft.getInstance().font, Component.literal(tooltip), mouseX, mouseY);
        }
        if (inventory && !cursor.isEmpty()) {
            graphics.renderItem(cursor, mouseX - 8, mouseY - 8);
            graphics.renderItemDecorations(this.font, cursor, mouseX - 8, mouseY - 8);
        }
    }

    /**
     * Draws the background into the left hero pane using object-fit: cover, preserving the
     * image's aspect ratio and keeping a centered logo fully visible.
     */
    private void drawSplitBackground(GuiGraphics graphics) {
        int heroWidth = Math.max(1, this.style.cardX);
        int[] size = backgroundSize();
        if (size == null) {
            graphics.blit(this.background, 0, 0, 0.0f, 0.0f, heroWidth, this.height, heroWidth, this.height);
            return;
        }
        int imageWidth = size[0];
        int imageHeight = size[1];
        double scale = Math.max((double) heroWidth / imageWidth, (double) this.height / imageHeight);
        int sourceWidth = Math.min(imageWidth, (int) Math.round(heroWidth / scale));
        int sourceHeight = Math.min(imageHeight, (int) Math.round(this.height / scale));
        int sourceX = Math.max(0, (imageWidth - sourceWidth) / 2);
        int sourceY = Math.max(0, (imageHeight - sourceHeight) / 2);
        graphics.blit(this.background, 0, 0, heroWidth, this.height, (float) sourceX, (float) sourceY,
                sourceWidth, sourceHeight, imageWidth, imageHeight);
    }

    private int[] backgroundSize() {
        if (this.background == null) {
            return null;
        }
        var texture = Minecraft.getInstance().getTextureManager().getTexture(this.background);
        if (texture instanceof net.minecraft.client.renderer.texture.DynamicTexture dynamic) {
            var pixels = dynamic.getPixels();
            if (pixels != null) {
                return new int[]{pixels.getWidth(), pixels.getHeight()};
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        GuiViewport view = viewport();
        int lx = view.localX(mouseX);
        int ly = view.localY(mouseY);
        ComponentHitTest.Hit hit = ComponentHitTest.hit(this.components, lx, ly).orElse(null);
        if (hit != null && hit.component() != null) {
            String parent = hit.parentComponentId();
            VexComponent component = hit.component();
            JsonObject obj = new JsonObject();
            if (parent != null) {
                obj.addProperty("parentComponentId", parent);
            }
            switch (component.getTypeTag()) {
                case "button", "clickable_button" -> {
                    ButtonComponent btn = (ButtonComponent) component;
                    if (btn instanceof ClickableButtonComponent clickable && !clickable.isClickable()) {
                        return true;
                    }
                    if (btn.isDisabled()) {
                        return true;
                    }
                    String buttonId = btn.getId();
                    if (buttonId != null && buttonId.startsWith("vexview_toggle_password:")) {
                        VexComponent target = find(buttonId.substring("vexview_toggle_password:".length()));
                        if (target instanceof TextFieldComponent field) {
                            field.setMasked(!field.isMasked());
                            btn.setText(field.isMasked() ? "显示密码" : "隐藏密码");
                        }
                        return true;
                    }
                    if ("vexview_leave_server".equals(buttonId)) {
                        ClientPacketListener connection = Minecraft.getInstance().getConnection();
                        if (connection != null) {
                            connection.getConnection().disconnect(Component.literal("已离开服务器"));
                        }
                        return true;
                    }
                    if (this.viewInstanceId == null) {
                        return true;
                    }
                    TextFieldComponent login = LOGIN_BUTTON.equals(buttonId) ? loginField() : null;
                    if (login != null) {
                        submitLogin(login);
                        return true;
                    }
                    NetManager.sendGuiAction(this.viewInstanceId, btn.getId(), ++this.actionSeq, obj);
                    openUrl(btn);
                    return true;
                }
                case "checkbox" -> {
                    CheckboxComponent box = (CheckboxComponent) component;
                    box.setChecked(!box.isChecked());
                    if (this.viewInstanceId == null) {
                        return true;
                    }
                    NetManager.sendGuiInput("checkbox", this.viewInstanceId, component.getId(), ++this.actionSeq,
                            ActionJson.checkbox(box.isChecked(), parent));
                    return true;
                }
                case "slot" -> {
                    SlotComponent slot = (SlotComponent) component;
                    if (this.viewInstanceId == null) {
                        return true;
                    }
                    NetManager.sendGuiInventoryAction(this.viewInstanceId, slot.getId(), ++this.actionSeq, parent,
                            slot.getSlotIndex(), button == 0 ? "left" : button == 1 ? "right" : "middle");
                    return true;
                }
                case "text_field", "text_area" -> {
                    focus(component, parent);
                    return true;
                }
            }
            return true;
        }
        focus(null, null);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void openUrl(ButtonComponent button) {
        String url = button.getWebUrl();
        if (url != null && !url.isEmpty() && !"null".equals(url) && url.contains("http")) {
            this.replaced = true;
            Minecraft.getInstance().setScreen(new UrlPromptScreen(url, this));
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.focused instanceof TextFieldComponent field) {
            String value = field.getValue() == null ? "" : field.getValue();
            if (keyCode == 259) {
                String updated = removeLast(value);
                if (!updated.equals(value)) {
                    field.setValue(updated);
                    sendInput("text_field", updated);
                }
                return true;
            }
            if (keyCode == 257 || keyCode == 335) {
                if (field == loginField()) {
                    submitLogin(field);
                } else {
                    focus(null, null);
                }
                return true;
            }
        } else if (this.focused instanceof TextAreaComponent area) {
            String value = area.getValue() == null ? "" : area.getValue();
            if (keyCode == 259) {
                String updated = removeLast(value);
                if (!updated.equals(value)) {
                    area.setValue(updated);
                    sendInput("text_area", updated);
                }
                return true;
            }
            if (keyCode == 257 || keyCode == 335) {
                String updated = value + "\n";
                if (!updated.equals(value)) {
                    area.setValue(updated);
                    sendInput("text_area", updated);
                }
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (Character.isISOControl(codePoint)) {
            return this.focused instanceof TextFieldComponent || this.focused instanceof TextAreaComponent;
        }
        if (this.focused instanceof TextFieldComponent field) {
            String value = field.getValue() == null ? "" : field.getValue();
            String updated = append(value, String.valueOf(codePoint), field.getMaxLength());
            if (!updated.equals(value)) {
                field.setValue(updated);
                sendInput("text_field", updated);
            }
            return true;
        }
        if (this.focused instanceof TextAreaComponent area) {
            String value = area.getValue() == null ? "" : area.getValue();
            String updated = append(value, String.valueOf(codePoint), area.getMaxLength());
            if (!updated.equals(value)) {
                area.setValue(updated);
                sendInput("text_area", updated);
            }
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        GuiViewport view = viewport();
        int lx = view.localX(mouseX);
        int ly = view.localY(mouseY);
        for (VexComponent component : this.components) {
            if (component instanceof ListComponent list && contains(lx, ly, list)) {
                int max = Math.max(0, list.getContentHeight() - Math.max(0, list.getHeight()));
                list.setScrollPosition(clamp(list.getScrollPosition() + scrollStep(scrollY) * 12, 0, max));
                return true;
            }
            if (component instanceof ScrollingListComponent scrolling && contains(lx, ly, scrolling)) {
                int itemHeight = scrolling.getItemHeight() > 0 ? scrolling.getItemHeight() : 20;
                int visible = Math.max(1, scrolling.getHeight() / itemHeight);
                int rows = 0;
                if (scrolling.getChildren() != null && !scrolling.getChildren().isEmpty()) {
                    int maxY = 0;
                    for (VexComponent child : scrolling.getChildren()) {
                        if (child != null) {
                            maxY = Math.max(maxY, child.getY() + child.getHeight());
                        }
                    }
                    rows = maxY == 0 ? 0 : 1 + (maxY - 1) / itemHeight;
                } else {
                    rows = scrolling.getItems() == null ? 0 : scrolling.getItems().size();
                }
                scrolling.setScrollPosition(clamp(scrolling.getScrollPosition() + scrollStep(scrollY), 0, Math.max(0, rows - visible)));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void focus(VexComponent component, String parentId) {
        if (this.focused instanceof TextFieldComponent field) {
            field.setFocused(false);
        }
        if (this.focused instanceof TextAreaComponent area) {
            area.setFocused(false);
        }
        this.focused = component;
        this.parentId = parentId;
        if (this.focused instanceof TextFieldComponent field) {
            field.setFocused(true);
        }
        if (this.focused instanceof TextAreaComponent area) {
            area.setFocused(true);
        }
    }

    private static final String LOGIN_BUTTON = "vexview_login_button";
    private static final String LOGIN_FIELD = "190001";

    private TextFieldComponent loginField() {
        if (closable || !chatOverlay || !(find(LOGIN_BUTTON) instanceof ButtonComponent)) return null;
        return find(LOGIN_FIELD) instanceof TextFieldComponent field ? field : null;
    }

    private void submitLogin(TextFieldComponent field) {
        if (viewInstanceId == null || field == null || field.getValue() == null || field.getValue().isEmpty()) return;
        JsonObject input = new JsonObject();
        input.addProperty("password", field.getValue());
        NetManager.sendGuiAction(viewInstanceId, LOGIN_BUTTON, ++actionSeq, input);
        field.setValue("");
        field.setMasked(true);
        if (find("vexview_toggle_password:" + LOGIN_FIELD) instanceof ButtonComponent toggle) {
            toggle.setText("显示密码");
        }
        focus(field, null);
    }

    private void sendInput(String subType, String value) {
        if (focused instanceof TextFieldComponent && focused == loginField()) return;
        if (this.viewInstanceId != null && this.focused != null) {
            JsonElement payload = ActionJson.value(value, this.parentId);
            NetManager.sendGuiInput(subType, this.viewInstanceId, this.focused.getId(), ++this.actionSeq, payload);
        }
    }

    public void applyUpdate(GuiUpdate update) {
        if (update == null || this.viewInstanceId == null) {
            return;
        }
        if (!this.viewInstanceId.equals(update.viewInstanceId())) {
            return;
        }
        if (!this.gate.accept(update.updateSeq())) {
            return;
        }
        switch (update.operation()) {
            case "add" -> {
                if (find(update.componentId()) != null) {
                    return;
                }
                ComponentData data = layoutUpdate(update);
                AbstractComponent built = ComponentFactory.create(data);
                if (built == null || !update.componentId().equals(built.getId())) {
                    return;
                }
                addChild(built, update.parentComponentId());
            }
            case "remove" -> {
                VexComponent target = find(update.componentId());
                if (target == null || !removeChild(target, update.parentComponentId())) {
                    return;
                }
            }
            case "replace" -> {
                ComponentData data = layoutUpdate(update);
                AbstractComponent built = ComponentFactory.create(data);
                VexComponent target = find(update.componentId());
                if (built == null || target == null || !update.componentId().equals(built.getId())
                        || !removeChild(target, update.parentComponentId())
                        || !addChild(built, update.parentComponentId())) {
                    return;
                }
            }
            case "patch" -> patch(find(update.componentId()), update.fields());
            default -> {
            }
        }
    }

    private ComponentData layoutUpdate(GuiUpdate update) {
        VexComponent parent = find(update.parentComponentId());
        return parent == null ? ComponentLayout.layout(update.component(), this.width, this.height)
                : ComponentLayout.layout(update.component(), parent.getWidth(), parent.getHeight());
    }

    private void patch(VexComponent component, JsonObject fields) {
        if (component == null || fields == null) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : fields.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (component instanceof TextComponent text) {
                if (("text".equals(key) || "content".equals(key)) && value.isJsonPrimitive()
                        && value.getAsJsonPrimitive().isString()) {
                    text.setText(value.getAsString());
                    text.setLines(List.of());
                }
            }
            if (component instanceof ButtonComponent button) {
                if ("text".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    button.setText(value.getAsString());
                } else if ("enabled".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                    button.setEnabled(value.getAsBoolean());
                }
            }
            if (component instanceof ClickableButtonComponent clickable) {
                if ("clickable".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                    clickable.setClickable(value.getAsBoolean());
                }
            }
            if (component instanceof CheckboxComponent box) {
                if ("checked".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                    box.setChecked(value.getAsBoolean());
                }
            }
            if ((component instanceof TextFieldComponent field || component instanceof TextAreaComponent area)
                    && "value".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                if (component instanceof TextFieldComponent textField) {
                    textField.setValue(value.getAsString());
                } else {
                    ((TextAreaComponent) component).setValue(value.getAsString());
                }
            }
            if (component instanceof ListComponent list && "scrollPosition".equals(key)
                    && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
                list.setScrollPosition(clamp(value.getAsInt(), 0, Math.max(0, list.getContentHeight() - list.getHeight())));
            }
            if (component instanceof ScrollingListComponent scrolling) {
                if ("scrollPosition".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                        && value.getAsInt() >= 0) {
                    scrolling.setScrollPosition(value.getAsInt());
                } else if ("items".equals(key) && value.isJsonArray()) {
                    List<String> items = new ArrayList<>();
                    for (JsonElement child : value.getAsJsonArray()) {
                        if (!child.isJsonPrimitive() || !child.getAsJsonPrimitive().isString()) {
                            return;
                        }
                        items.add(child.getAsString());
                    }
                    scrolling.setItems(items);
                }
            }
            if (component instanceof SlotComponent slot) {
                if ("cursor".equals(key) && inventory) {
                    cursor = value.isJsonNull() ? net.minecraft.world.item.ItemStack.EMPTY
                            : lk.vexview.client.gui.action.ItemFactory.toStack(
                                    lk.vexview.core.protocol.v3.dto.inventory.ItemData.from(value));
                } else if ("item".equals(key)) {
                    slot.setItemData(value.isJsonNull() ? null : lk.vexview.core.protocol.v3.dto.inventory.ItemData.from(value));
                }
            }
        }
    }

    private VexComponent find(String id) {
        for (VexComponent component : this.components) {
            VexComponent found = findRecursive(component, id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private VexComponent findRecursive(VexComponent component, String id) {
        if (component == null || id == null) {
            return null;
        }
        if (id.equals(component.getId())) {
            return component;
        }
        if (component instanceof ListComponent list && list.getChildren() != null) {
            for (VexComponent child : list.getChildren()) {
                VexComponent found = findRecursive(child, id);
                if (found != null) {
                    return found;
                }
            }
        }
        if (component instanceof ScrollingListComponent scrolling && scrolling.getChildren() != null) {
            for (VexComponent child : scrolling.getChildren()) {
                VexComponent found = findRecursive(child, id);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private boolean addChild(VexComponent component, String parentId) {
        if (parentId == null) {
            this.components.add(component);
            return true;
        }
        VexComponent parent = find(parentId);
        if (parent instanceof ListComponent list) {
            if (list.getChildren() == null) {
                list.setChildren(new ArrayList<>());
            }
            list.getChildren().add(component);
            return true;
        }
        if (parent instanceof ScrollingListComponent scrolling) {
            scrolling.getChildren().add(component);
            return true;
        }
        return false;
    }

    private boolean removeChild(VexComponent component, String parentId) {
        if (parentId == null) {
            return this.components.remove(component);
        }
        VexComponent parent = find(parentId);
        if (parent instanceof ListComponent list && list.getChildren() != null) {
            return list.getChildren().remove(component);
        }
        if (parent instanceof ScrollingListComponent scrolling) {
            return scrolling.getChildren().remove(component);
        }
        return false;
    }

    private static boolean contains(int lx, int ly, VexComponent component) {
        return lx >= component.getX() && lx < component.getX() + component.getWidth()
                && ly >= component.getY() && ly < component.getY() + component.getHeight();
    }

    private GuiViewport viewport() {
        if (inventory || offsetX != -1 || offsetY != -1) {
            return new GuiViewport(ComponentLayout.resolve(offsetX, width, super.width),
                    ComponentLayout.resolve(offsetY, height, super.height), 1f);
        }
        return GuiViewport.fit(super.width, super.height, width, height, components,
                minecraft.options.guiScale().get() == 0);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return this.closable;
    }

    @Override
    public void onClose() {
        close();
        super.onClose();
    }

    @Override
    public void removed() {
        if (!this.replaced) {
            close();
        }
        this.replaced = false;
        super.removed();
    }

    private void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (this.viewInstanceId != null && connection != null && connection.getConnection().isConnected()) {
            NetManager.sendGuiClose(this.viewInstanceId, ++this.actionSeq);
        }
        lk.vexview.network.Base64ImageStore.clear();
        lk.vexview.client.gui.renderer.Base64ImageRenderer.clear();
        lk.vexview.client.gui.renderer.GifImageRenderer.clear();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static String append(String value, String addition, int maxLength) {
        String base = value == null ? "" : value;
        if (addition == null || addition.isEmpty()) {
            return base;
        }
        if (maxLength <= 0) {
            return base + addition;
        }
        int remaining = maxLength - base.codePointCount(0, base.length());
        if (remaining <= 0) {
            return base;
        }
        int count = addition.codePointCount(0, addition.length());
        int cut = addition.offsetByCodePoints(0, Math.min(remaining, count));
        return base + addition.substring(0, cut);
    }

    private static String removeLast(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        int len = value.length();
        return value.substring(0, value.offsetByCodePoints(len, -1));
    }

    private static int scrollStep(double delta) {
        if (delta == 0.0) {
            return 0;
        }
        int step = Math.max(1, (int) Math.ceil(Math.abs(delta)));
        return delta < 0.0 ? step : -step;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
