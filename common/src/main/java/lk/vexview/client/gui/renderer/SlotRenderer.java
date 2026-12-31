package lk.vexview.client.gui.renderer;

import java.util.Locale;
import lk.vexview.client.gui.action.ItemFactory;
import lk.vexview.core.component.SlotComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class SlotRenderer {
    private SlotRenderer() {
    }

    public static void render(GuiGraphics graphics, SlotComponent slot, int mouseX, int mouseY) {
        int x = slot.getX();
        int y = slot.getY();
        boolean hovered = mouseX >= x && mouseX <= x + 18 && mouseY >= y && mouseY <= y + 18;
        graphics.fill(x, y, x + 18, y + 18, hovered ? -2130706433 : 0x40606060);
        graphics.renderOutline(x, y, 18, 18, -11184811);
        ItemStack stack = resolve(slot);
        if (!stack.isEmpty()) {
            graphics.renderItem(stack, x + 1, y + 1);
            graphics.renderItemDecorations(Minecraft.getInstance().font, stack, x + 1, y + 1);
        }
        if (hovered && !stack.isEmpty()) {
            graphics.renderTooltip(Minecraft.getInstance().font, stack, mouseX, mouseY);
        }
    }

    private static ItemStack resolve(SlotComponent slot) {
        if (slot.getItemData() != null) {
            try {
                return ItemFactory.toStack(slot.getItemData());
            } catch (RuntimeException e) {
                return ItemStack.EMPTY;
            }
        }
        String itemId = slot.getItemId();
        if (itemId == null || itemId.isBlank()) {
            return ItemStack.EMPTY;
        }
        try {
            String id = itemId.toLowerCase(Locale.ROOT);
            if (!id.contains(":")) {
                id = "minecraft:" + id;
            }
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null) {
                return ItemStack.EMPTY;
            }
            return BuiltInRegistries.ITEM.getOptional(location).map(ItemStack::new).orElse(ItemStack.EMPTY);
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
        }
    }
}
