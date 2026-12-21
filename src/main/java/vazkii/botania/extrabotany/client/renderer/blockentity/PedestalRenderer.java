package vazkii.botania.extrabotany.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

import vazkii.botania.extrabotany.common.block.block_entity.PedestalBlockEntity;

public class PedestalRenderer extends AbstractItemDisplayRenderer<PedestalBlockEntity> {

	public PedestalRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected ItemStack getDisplayedItem(PedestalBlockEntity pedestal) {
		return pedestal.getItem();
	}

	@Override
	protected void applyTransform(PedestalBlockEntity pedestal, double time, PoseStack poseStack) {
		poseStack.translate(0.5F, 1.35F, 0.5F);
		poseStack.mulPose(Axis.YP.rotationDegrees((float) ((time * 2.0) % 360.0)));
		poseStack.translate(0F, (float) (Math.sin(time * 0.1) * 0.05), 0F);
		poseStack.scale(0.5F, 0.5F, 0.5F);
	}
}
