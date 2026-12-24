package vazkii.botania.mythicbotany.alfheim.teleporter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.suried.gtorenders.geometry.SpriteQuads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.client.core.helper.RenderHelper;

import javax.annotation.Nonnull;

import java.util.Objects;

public class RenderReturnPortal implements BlockEntityRenderer<TileReturnPortal> {

	private static final ResourceLocation SWIRL_SPRITE = new ResourceLocation("botania", "block/alfheim_portal_swirl");
	private final TextureAtlasSprite portalSprite;

	public RenderReturnPortal(BlockEntityRendererProvider.Context ctx) {
		this.portalSprite = Objects.requireNonNull(
				Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(SWIRL_SPRITE)
		);
	}

	@Override
	public void render(@Nonnull TileReturnPortal blockEntity, float partialTicks, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
		double time = (double) ClientTickHandler.ticksInGame + partialTicks;
		float alpha = (float) Math.min(1.0, (Math.sin(time / 8.0 + 1.0) / 7.0) + 0.7);
		int argb = ((int) (alpha * 255.0F) & 0xFF) << 24 | 0xFFFFFF;
		VertexConsumer vertex = buffer.getBuffer(RenderHelper.ICON_OVERLAY);
		SpriteQuads.face(vertex, poseStack.last().pose(), this.portalSprite, Direction.UP, 0, 32f / 3f, 0, 16, 32f / 3f, 16, argb, 0xF000F0);
		SpriteQuads.face(vertex, poseStack.last().pose(), this.portalSprite, Direction.DOWN, 0, 8f, 0, 16, 8f, 16, argb, 0xF000F0);
	}
}
