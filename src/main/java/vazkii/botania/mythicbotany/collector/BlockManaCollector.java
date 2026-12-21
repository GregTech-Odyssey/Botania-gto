package vazkii.botania.mythicbotany.collector;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import vazkii.botania.common.block.BotaniaBlock;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockManaCollector extends BotaniaBlock implements EntityBlock {

	public BlockManaCollector(Properties properties) {
		super(properties);
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
		return new TileManaCollector(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@Nonnull Level level, @Nonnull BlockState state, @Nonnull BlockEntityType<T> type) {
		return createTickerHelper(type, MythicBotanyBlockEntities.MANA_COLLECTOR, TileManaCollector::commonTick);
	}
}
