package lk.vexview.client.tag;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;

public class TagRenderHook {
    private TagRenderHook() {
    }

    public static void renderWorld() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        Camera camera = minecraft.gameRenderer.getMainCamera();
        PoseStack poseStack = new PoseStack();
        TagManager.render(poseStack, camera);
    }

    public static void reset() {
        TagManager.clear();
    }
}
