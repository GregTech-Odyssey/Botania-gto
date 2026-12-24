/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.item.rod;

import com.suried.gtoutils.spatial.BlockRange;
import com.suried.gtoutils.spatial.LevelSectionScanner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;

import vazkii.botania.api.item.BlockProvider;
import vazkii.botania.api.mana.ManaItemHandler;
import vazkii.botania.client.fx.SparkleParticleData;
import vazkii.botania.common.handler.BotaniaSounds;
import vazkii.botania.common.lib.BotaniaTags;

import java.util.ArrayList;
import java.util.List;

public class TerraFirmaRodItem extends Item {
	private static final int COST_PER = 55;

	public TerraFirmaRodItem(Properties props) {
		super(props);
	}

	@NotNull
	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 72000;
	}

	@Override
	public void onUseTick(@NotNull Level world, @NotNull LivingEntity living, @NotNull ItemStack stack, int count) {
		if (count != getUseDuration(stack) && count % 10 == 0 && living instanceof Player player) {
			terraform(stack, world, player);
		}
	}

	@NotNull
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, @NotNull InteractionHand hand) {
		return ItemUtils.startUsingInstantly(world, player, hand);
	}

	private void terraform(ItemStack stack, Level world, Player player) {
		int range = ManaItemHandler.instance().hasProficiency(player, stack) ? 22 : 16;

		BlockPos startCenter = player.blockPosition().below();

		if (startCenter.getY() < world.getSeaLevel()) // Not below sea level
		{
			return;
		}

		List<CoordsWithBlock> blocks = new ArrayList<>();

		var exposed = new ArrayList<BlockPos>();
		var neighbor = new BlockPos.MutableBlockPos();
		LevelSectionScanner.inRange(world, startCenter, BlockRange.box(range),
				state -> !state.isAir() && state.is(BotaniaTags.Blocks.TERRAFORMABLE),
				(state, pos) -> {
					for (Direction dir : Direction.Plane.HORIZONTAL) {
						if (canTerraformInto(world.getBlockState(neighbor.setWithOffset(pos, dir)))) {
							return true;
						}
					}
					return false;
				}, Integer.MAX_VALUE, exposed);
		for (BlockPos pos : exposed) {
			if (pos.getY() > startCenter.getY()) {
				blocks.add(new CoordsWithBlock(pos, Blocks.AIR));
			} else {
				for (Direction dir : Direction.Plane.HORIZONTAL) {
					neighbor.setWithOffset(pos, dir);
					if (canTerraformInto(world.getBlockState(neighbor)) && !world.isEmptyBlock(neighbor.below())) {
						blocks.add(new CoordsWithBlock(neighbor, Blocks.DIRT));
					}
				}
			}
		}

		int cost = COST_PER * blocks.size();

		if (world.isClientSide || ManaItemHandler.instance().requestManaExactForTool(stack, player, cost, true)) {
			if (!world.isClientSide) {
				for (CoordsWithBlock block : blocks) {
					world.setBlockAndUpdate(block, block.block.defaultBlockState());
				}
			}

			if (!blocks.isEmpty()) {
				world.playSound(player, player.getX(), player.getY(), player.getZ(), BotaniaSounds.terraformRod, SoundSource.BLOCKS, 1F, 1F);
				SparkleParticleData data = SparkleParticleData.sparkle(2F, 0.35F, 0.2F, 0.05F, 5);
				for (int i = 0; i < 120; i++) {
					world.addParticle(data, startCenter.getX() - range + range * 2 * Math.random(), startCenter.getY() + 2 + (Math.random() - 0.5) * 2, startCenter.getZ() - range + range * 2 * Math.random(), 0, 0, 0);
				}
			}
		}
	}

	private static boolean canTerraformInto(BlockState state) {
		return state.isAir() || state.canBeReplaced()
				|| state.getBlock() instanceof FlowerBlock && !state.is(BotaniaTags.Blocks.SPECIAL_FLOWERS)
				|| state.getBlock() instanceof DoublePlantBlock;
	}

	private static class CoordsWithBlock extends BlockPos {

		private final Block block;

		private CoordsWithBlock(BlockPos pos, Block block) {
			super(pos);
			this.block = block;
		}

	}

	public static class BlockProviderImpl implements BlockProvider {
		@Override
		public boolean provideBlock(Player player, ItemStack requestor, Block block, boolean doit) {
			if (block == Blocks.DIRT) {
				return (doit && ManaItemHandler.instance().requestManaExactForTool(requestor, player, LandsRodItem.COST, true)) ||
						(!doit && ManaItemHandler.instance().requestManaExactForTool(requestor, player, LandsRodItem.COST, false));
			}
			return false;
		}

		@Override
		public int getBlockCount(Player player, ItemStack requestor, Block block) {
			if (block == Blocks.DIRT) {
				return ManaItemHandler.instance().getInvocationCountForTool(requestor, player, LandsRodItem.COST);
			}
			return 0;
		}

		@Override
		public Block getProvidedBlock(Player player, ItemStack requestor) {
			return Blocks.DIRT;
		}
	}
}
