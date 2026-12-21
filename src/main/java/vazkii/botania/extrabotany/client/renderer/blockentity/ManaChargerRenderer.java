package vazkii.botania.extrabotany.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

import vazkii.botania.extrabotany.common.block.block_entity.ManaChargerBlockEntity;

public class ManaChargerRenderer extends AbstractItemDisplayRenderer<ManaChargerBlockEntity> {

	public ManaChargerRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected ItemStack getDisplayedItem(ManaChargerBlockEntity charger) {
		return charger.getItem();
	}

	@Override
	protected void applyTransform(ManaChargerBlockEntity charger, double time, PoseStack poseStack) {
		poseStack.translate(0.5F, 0.2F, 0.5F);
		poseStack.mulPose(Axis.XP.rotationDegrees(90));
		poseStack.scale(0.5F, 0.5F, 0.5F);
	}
}
