package vazkii.botania.mythicbotany.mimir;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import vazkii.botania.client.render.block_entity.TEISR;
import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.common.item.BotaniaItems;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Supplier;

public class RenderYggdrasilBranch implements BlockEntityRenderer<TileYggdrasilBranch> {

    private final Supplier<ItemStack> twig = Suppliers.memoize(() -> new ItemStack(BotaniaItems.livingwoodTwig));

    @Override
    public void render(@Nullable TileYggdrasilBranch tile, float partialTicks, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource buffer, int light, int overlay) {
        BlockState state = tile == null ? MythicBotanyBlocks.yggdrasilBranch.defaultBlockState() : tile.getBlockState();
        Level level = tile == null ? null : tile.getLevel();
        poseStack.pushPose();
        float rot = state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180;
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-rot));
        poseStack.translate(-0.5D, -0.5D, -0.5D);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.9, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(90));
        poseStack.mulPose(Axis.ZP.rotationDegrees(160));
        poseStack.scale(0.8f, 0.8f, 0.8f);
        Minecraft.getInstance().getItemRenderer().renderStatic(this.twig.get(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, poseStack, buffer, level, 0);
        poseStack.popPose();
        if (tile != null) {
            ItemStack stack = tile.getDisplayHorn();
            if (!stack.isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(0.5, 0.1, 0.25);
                poseStack.mulPose(Axis.YP.rotationDegrees(90));
                Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, poseStack, buffer, level, 0);
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }

    public static class ItemRenderer extends TEISR {
        public ItemRenderer(Block block) {
            super(block);
        }

        @Override
        public void render(ItemStack stack, ItemDisplayContext mode, PoseStack ms, MultiBufferSource buffers, int light, int overlay) {
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(), ms, buffers, light, overlay);
            super.render(stack, mode, ms, buffers, light, overlay);
        }
    }
}
