package vazkii.botania.mythicbotany.pylon;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import vazkii.botania.client.core.helper.RenderHelper;
import vazkii.botania.client.model.BotaniaModelLayers;
import vazkii.botania.client.model.NaturaPylonModel;
import vazkii.botania.client.render.block_entity.PylonBlockEntityRenderer;
import vazkii.botania.client.render.block_entity.TEISR;
import vazkii.botania.mythicbotany.MythicBotany;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class RenderAlfsteelPylon implements BlockEntityRenderer<TileAlfsteelPylon> {

	public static final ResourceLocation TEXTURE = MythicBotany.resource("textures/model/pylon_alfsteel.png");

	private final NaturaPylonModel model;
	private static ItemDisplayContext forceTransform = ItemDisplayContext.NONE;

	public RenderAlfsteelPylon(BlockEntityRendererProvider.Context ctx) {
		this.model = new NaturaPylonModel(ctx.bakeLayer(BotaniaModelLayers.PYLON_NATURA));
	}

	@Override
	public void render(@Nullable TileAlfsteelPylon blockEntity, float partialTicks, @Nonnull PoseStack matrixStack, @Nonnull MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
		this.doRender(blockEntity, partialTicks, matrixStack, buffer, combinedLight, combinedOverlay);
	}

	public void doRender(@Nullable TileAlfsteelPylon pylon, float pticks, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
		boolean direct = pylon == null && (forceTransform == ItemDisplayContext.GUI || forceTransform.firstPerson());
		RenderType glow = direct ? RenderHelper.ALFSTEEL_PYLON_GLOW_DIRECT : RenderHelper.ALFSTEEL_PYLON_GLOW;
		PylonBlockEntityRenderer.renderPylon(this.model, TEXTURE, glow, pylon == null ? null : pylon.getBlockPos(), pticks, poseStack, buffer, light, overlay);
	}

	public static class ItemRenderer extends TEISR {
		public ItemRenderer(Block block) {
			super(block);
		}

		@Override
		public void render(ItemStack stack, ItemDisplayContext mode, PoseStack ms, MultiBufferSource buffers, int light, int overlay) {
			if (Block.byItem(stack.getItem()) instanceof BlockAlfsteelPylon) {
				RenderAlfsteelPylon.forceTransform = mode;
				super.render(stack, mode, ms, buffers, light, overlay);
			}
		}
	}
}
