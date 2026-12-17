package vazkii.botania.client.render.block_entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.jetbrains.annotations.NotNull;
import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.common.block.block_entity.AbandonedApothecaryBlockEntity;

public final class AbandonedApothecaryRenderer implements BlockEntityRenderer<AbandonedApothecaryBlockEntity> {

    @Override
    public void render(@NotNull AbandonedApothecaryBlockEntity bowl, float partialTick, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffers, int light, int overlay) {
        int count = bowl.petalCount();
        if (count == 0) return;
        var renderer = Minecraft.getInstance().getItemRenderer();
        pose.pushPose();
        pose.translate(0.5, 0.96, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(ClientTickHandler.ticksInGame + partialTick));
        for (int i = 0; i < count; i++) {
            pose.mulPose(Axis.YP.rotationDegrees(360F / count));
            pose.pushPose();
            pose.translate(0.16, 0, 0);
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.scale(0.22F, 0.22F, 0.22F);
            renderer.renderStatic(bowl.petal(i), ItemDisplayContext.FIXED, light, overlay, pose, buffers, bowl.getLevel(), i);
            pose.popPose();
        }
        pose.popPose();
    }
}
