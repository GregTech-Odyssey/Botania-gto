/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.block.block_entity.red_string;

import com.suried.gtoutils.spatial.BlockRange;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import vazkii.botania.common.block.block_entity.BotaniaBlockEntities;
import vazkii.botania.common.handler.BotaniaBlockEntityIndexes;
import vazkii.botania.common.handler.BotaniaSounds;

import java.util.ArrayList;

public class RedStringInterceptorBlockEntity extends RedStringBlockEntity {

	public RedStringInterceptorBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaBlockEntities.RED_STRING_INTERCEPTOR, pos, state);
	}

	public static void commonTick(Level level, BlockPos worldPosition, BlockState state, RedStringInterceptorBlockEntity self) {
		RedStringBlockEntity.commonTick(level, worldPosition, state, self);
	}

	@Override
	public boolean acceptBlock(BlockPos pos) {
		return level.getBlockEntity(pos) != null;
	}

	public static InteractionResult onInteract(Player player, Level world, BlockPos pos, InteractionHand hand) {
		if (world.isClientSide) {
			return InteractionResult.PASS;
		}

		var matches = new ArrayList<RedStringInterceptorBlockEntity>();
		BotaniaBlockEntityIndexes.INTERCEPTORS.query(world, pos, BlockRange.box(DEFAULT_RANGE),
				inter -> pos.equals(inter.getBinding()), matches);
		boolean did = false;
		for (RedStringInterceptorBlockEntity inter : matches) {
			if (inter.isRemoved() || world.getBlockEntity(inter.getBlockPos()) != inter || !pos.equals(inter.getBinding())) {
				continue;
			}
			Block block = inter.getBlockState().getBlock();
			world.setBlockAndUpdate(inter.getBlockPos(), world.getBlockState(inter.getBlockPos()).setValue(BlockStateProperties.POWERED, true));
			world.scheduleTick(inter.getBlockPos(), block, 2);
			did = true;
		}

		if (did) {
			player.swing(hand);
			world.playSound(null, pos, BotaniaSounds.redStringInterceptorClick, SoundSource.BLOCKS, 1F, 1F);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

}
