package vazkii.botania.extrabotany.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import vazkii.botania.client.core.handler.ClientTickHandler;

public abstract class AbstractItemDisplayRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

	protected final ItemRenderer itemRenderer;

	protected AbstractItemDisplayRenderer(BlockEntityRendererProvider.Context context) {
		this.itemRenderer = context.getItemRenderer();
	}

	@Override
	public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
		ItemStack stack = getDisplayedItem(blockEntity);
		if (stack.isEmpty()) {
			return;
		}
		double time = (double) ClientTickHandler.ticksInGame + partialTick;
		poseStack.pushPose();
		applyTransform(blockEntity, time, poseStack);
		this.itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, getPackedLight(blockEntity, packedLight), packedOverlay, poseStack, buffer, blockEntity.getLevel(), 0);
		poseStack.popPose();
	}

	protected abstract ItemStack getDisplayedItem(T blockEntity);

	protected abstract void applyTransform(T blockEntity, double time, PoseStack poseStack);

	protected int getPackedLight(T blockEntity, int packedLight) {
		return packedLight;
	}
}
