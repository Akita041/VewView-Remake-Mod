package lk.vexview.client.gui.action;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lk.vexview.core.protocol.v3.dto.inventory.ItemData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class ItemFactory {
    private ItemFactory() {
    }

    public static ItemStack toStack(ItemData data) {
        if (data == null) {
            throw new IllegalArgumentException("item data must not be null");
        }
        ResourceLocation id = ResourceLocation.tryParse(data.itemId());
        if (id == null) {
            throw new IllegalArgumentException("invalid item id: " + data.itemId());
        }
        ItemStack stack = BuiltInRegistries.ITEM.getOptional(id)
                .map(item -> new ItemStack(item, data.count()))
                .orElseThrow(() -> new IllegalArgumentException("unknown item id: " + data.itemId()));
        for (Map.Entry<String, JsonElement> entry : data.dataComponents().entrySet()) {
            switch (entry.getKey()) {
                case "minecraft:custom_name" -> stack.set(DataComponents.CUSTOM_NAME,
                        Component.literal(string(entry.getValue(), entry.getKey())));
                case "minecraft:lore" -> stack.set(DataComponents.LORE, new ItemLore(lore(entry.getValue(), entry.getKey())));
                case "minecraft:enchantments" -> {
                    JsonElement el = entry.getValue();
                    if (!el.isJsonObject()) {
                        throw new IllegalArgumentException(entry.getKey() + " must be an object");
                    }
                    ItemEnchantments.Mutable ench = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                    for (Map.Entry<String, JsonElement> propertyEntry : el.getAsJsonObject().entrySet()) {
                        ResourceLocation enchId = ResourceLocation.tryParse(propertyEntry.getKey());
                        if (enchId == null) {
                            throw new IllegalArgumentException("invalid enchantment: " + propertyEntry.getKey());
                        }
                        if (Minecraft.getInstance().level == null) {
                            throw new IllegalArgumentException("enchantment registry is unavailable");
                        }
                        Registry<Enchantment> registry = Minecraft.getInstance().level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
                        Holder<Enchantment> holder = registry.getHolder(enchId)
                                .orElseThrow(() -> new IllegalArgumentException("unknown enchantment: " + propertyEntry.getKey()));
                        ench.set(holder, number(propertyEntry.getValue(), propertyEntry.getKey()));
                    }
                    stack.set(DataComponents.ENCHANTMENTS, ench.toImmutable());
                }
                case "minecraft:damage" -> stack.set(DataComponents.DAMAGE, number(entry.getValue(), entry.getKey()));
                default -> throw new IllegalArgumentException("unsupported item component: " + entry.getKey());
            }
        }
        if (!data.persistentData().isEmpty()) {
            CompoundTag tag = new CompoundTag();
            for (Map.Entry<String, JsonElement> entry : data.persistentData().entrySet()) {
                JsonElement value = entry.getValue();
                if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    tag.putString(entry.getKey(), value.getAsString());
                } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                    tag.putBoolean(entry.getKey(), value.getAsBoolean());
                } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                        && value.getAsString().matches("-?[0-9]+")) {
                    tag.putInt(entry.getKey(), value.getAsInt());
                } else if (value.isJsonObject()) {
                    tag.putByte(entry.getKey(), ItemData.byteValue(value));
                } else {
                    throw new IllegalArgumentException("unsupported persistent data value: " + entry.getKey());
                }
            }
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return stack;
    }

    private static String string(JsonElement el, String field) {
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return el.getAsString();
    }

    private static int number(JsonElement el, String field) {
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(field + " must be a number");
        }
        int value = el.getAsInt();
        if (value < 0) {
            throw new IllegalArgumentException(field + " must not be negative");
        }
        return value;
    }

    private static List<Component> lore(JsonElement el, String field) {
        if (el == null || !el.isJsonArray()) {
            throw new IllegalArgumentException(field + " must be an array");
        }
        List<Component> out = new ArrayList<>();
        for (JsonElement child : el.getAsJsonArray()) {
            out.add(Component.literal(string(child, field + " entry")));
        }
        return out;
    }
}
