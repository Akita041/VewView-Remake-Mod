package lk.vexview.client.potion;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.client.Minecraft;

/**
 * Applies server-pushed potion effects to the client player.
 */
public final class PotionManager {
    private static final Map<String, Entry> PENDING = new ConcurrentHashMap<>();

    private PotionManager() {
    }

    public static void apply(String data) {
        Entry entry = parse(data);
        if (entry == null) {
            return;
        }
        PENDING.put(entry.name, entry);
    }

    public static void clear() {
        PENDING.clear();
    }

    private static Entry parse(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        String[] parts = data.split("<&>", -1);
        if (parts.length < 5 || parts[1].isBlank()) {
            return null;
        }
        try {
            return new Entry(parts[0], parts[1], Integer.parseInt(parts[2]), Integer.parseInt(parts[3]),
                    Boolean.parseBoolean(parts[4]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        for (Map.Entry<String, Entry> pendingEntry : PENDING.entrySet()) {
            Entry entry = pendingEntry.getValue();
            try {
                Holder<MobEffect> effect = null;
                ResourceLocation id = ResourceLocation.tryParse(entry.name);
                if (id != null) {
                    effect = BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
                }
                if (effect == null) {
                    String lower = entry.name.toLowerCase();
                    String mapped = switch (lower) {
                        case String effectName when effectName.contains("speed") -> "minecraft:speed";
                        case String effectName when effectName.contains("slow") -> "minecraft:slowness";
                        case String effectName when effectName.contains("strength") -> "minecraft:strength";
                        case String effectName when effectName.contains("jump") -> "minecraft:jump_boost";
                        case String effectName when effectName.contains("regen") -> "minecraft:regeneration";
                        case String effectName when effectName.contains("resist") -> "minecraft:resistance";
                        case String effectName when effectName.contains("fire") -> "minecraft:fire_resistance";
                        case String effectName when effectName.contains("water") || effectName.contains("breath") -> "minecraft:water_breathing";
                        case String effectName when effectName.contains("invis") -> "minecraft:invisibility";
                        case String effectName when effectName.contains("night") -> "minecraft:night_vision";
                        case String effectName when effectName.contains("poison") -> "minecraft:poison";
                        case String effectName when effectName.contains("wither") -> "minecraft:wither";
                        case String effectName when effectName.contains("health") || effectName.contains("boost") -> "minecraft:health_boost";
                        case String effectName when effectName.contains("absorp") -> "minecraft:absorption";
                        case String effectName when effectName.contains("hunger") -> "minecraft:hunger";
                        case String effectName when effectName.contains("weak") -> "minecraft:weakness";
                        case String effectName when effectName.contains("blind") -> "minecraft:blindness";
                        default -> entry.isBad ? "minecraft:poison" : "minecraft:regeneration";
                    };
                    ResourceLocation mappedId = ResourceLocation.tryParse(mapped);
                    if (mappedId != null) {
                        effect = BuiltInRegistries.MOB_EFFECT.getHolder(mappedId).orElse(null);
                    }
                }
                if (effect != null) {
                    for (MobEffectInstance active : minecraft.player.getActiveEffects()) {
                        if (active.getEffect().is(effect)) {
                            minecraft.player.removeEffect(effect);
                            break;
                        }
                    }
                    minecraft.player.addEffect(new MobEffectInstance(effect, entry.time, entry.level));
                }
            } catch (Exception ex) {
                System.err.println("[VexView-Remake] PotionTools apply failed: " + ex.getMessage());
            }
        }
        PENDING.clear();
    }

    private record Entry(String url, String name, int time, int level, boolean isBad) {
    }
}
