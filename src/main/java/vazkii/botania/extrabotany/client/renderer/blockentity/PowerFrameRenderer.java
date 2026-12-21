package vazkii.botania.extrabotany.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

import vazkii.botania.extrabotany.common.block.block_entity.PowerFrameBlockEntity;

public class PowerFrameRenderer extends AbstractItemDisplayRenderer<PowerFrameBlockEntity> {

	public PowerFrameRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected ItemStack getDisplayedItem(PowerFrameBlockEntity charger) {
		return charger.getItem();
	}

	@Override
	protected void applyTransform(PowerFrameBlockEntity charger, double time, PoseStack poseStack) {
		poseStack.translate(0.5F, 0.6F, 0.5F);
		poseStack.mulPose(Axis.YP.rotationDegrees((float) ((time * 2.0) % 360.0)));
		poseStack.scale(0.5F, 0.5F, 0.5F);
	}

	@Override
	protected int getPackedLight(PowerFrameBlockEntity charger, int packedLight) {
		return 15728640;
	}
}
