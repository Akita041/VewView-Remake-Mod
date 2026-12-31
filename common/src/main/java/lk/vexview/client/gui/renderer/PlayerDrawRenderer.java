package lk.vexview.client.gui.renderer;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import lk.vexview.core.component.entity.PlayerDrawComponent;
import net.minecraft.client.player.RemotePlayer;
import lk.vexview.core.protocol.v3.dto.inventory.PlayerProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PlayerDrawRenderer {
    private static final Map<PlayerProfile, RemotePlayer> CACHE = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<PlayerProfile, RemotePlayer> eldest) {
            return size() > 64;
        }
    };
    private static ClientLevel lastLevel;

    private PlayerDrawRenderer() {
    }

    public static void render(GuiGraphics graphics, PlayerDrawComponent player, int mouseX, int mouseY) {
        int x = player.getX();
        int y = player.getY();
        int width = player.getWidth() > 0 ? player.getWidth() : 50;
        int height = player.getHeight() > 0 ? player.getHeight() : 80;
        int cx = x + width / 2;
        int cy = y + height;
        float scale = (float) (player.getScale() > 0.0 ? player.getScale() : 30.0);
        try {
            ClientLevel level = Minecraft.getInstance().level;
            Object target = null;
            if (level != null) {
                PlayerProfile profile = player.getProfile();
                if (profile == null) {
                    String name = player.getPlayerName();
                    if (name != null && !name.isBlank()) {
                        for (Player candidate : level.players()) {
                            if (name.equals(candidate.getGameProfile().getName())) {
                                target = candidate;
                                break;
                            }
                        }
                    }
                } else {
                    Player candidate = level.getPlayerByUUID(profile.id());
                    if (candidate != null) {
                        target = candidate;
                    } else {
                        if (lastLevel != level) {
                            CACHE.clear();
                            lastLevel = level;
                        }
                        RemotePlayer remote = CACHE.get(profile);
                        if (remote == null) {
                            remote = new RemotePlayer(level, toProfile(profile));
                            CACHE.put(profile, remote);
                        }
                        remote.setPose(parsePose(player.getPose()));
                        target = remote;
                    }
                }
            }
            if (target != null) {
                float yaw = player.getRotationYaw();
                float pitch = player.getRotationPitch();
                if (player.isSeeMouse()) {
                    yaw = (float) Math.toDegrees(Math.atan2((double) (mouseX - cx) / 40.0, scale / 2.0f));
                    pitch = (float) Math.toDegrees(-Math.atan2((double) (mouseY - (cy - height / 2)) / 40.0, scale / 2.0f));
                }
                Quaternionf rotation = new Quaternionf().rotateY((float) Math.toRadians(yaw)).rotateX((float) Math.toRadians(pitch));
                InventoryScreen.renderEntityInInventory(graphics, cx, cy, scale, new Vector3f(), rotation,
                        new Quaternionf().rotateZ((float) Math.PI), (LivingEntity) target);
                return;
            }
        } catch (RuntimeException ignored) {
        }
        graphics.fill(x, y, x + width, y + height, -12303258);
        String label = player.getProfile() == null ? player.getPlayerName() : player.getProfile().name();
        graphics.drawCenteredString(Minecraft.getInstance().font, label == null || label.isBlank() ? "Player" : label,
                cx, y + height / 2 - 4, -1);
    }

    private static GameProfile toProfile(PlayerProfile profile) {
        GameProfile gameProfile = new GameProfile(profile.id(), profile.name());
        for (Map.Entry<String, String> entry : profile.properties().entrySet()) {
            gameProfile.getProperties().put(entry.getKey(), new Property(entry.getKey(), entry.getValue()));
        }
        return gameProfile;
    }

    private static Pose parsePose(String pose) {
        Pose result = Pose.STANDING;
        if (pose != null && !pose.isBlank()) {
            try {
                result = Pose.valueOf(pose.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return result;
    }
}
