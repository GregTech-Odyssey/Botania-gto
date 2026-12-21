package vazkii.botania.common.block.flower.generating;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block_entity.GeneratingFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.api.mana.ManaCollector;

// Shared base for MythicBotany generating flowers preserving their 10-block link radius and per-tick export cap.
public abstract class MythicGeneratingFlowerBlockEntity extends GeneratingFlowerBlockEntity {
	protected MythicGeneratingFlowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public int getMaxTransfer() {
		return 30;
	}

	@Override
	public int getMaxMana() {
		return 300;
	}

	@Override
	public int getBindingRadius() {
		return 10;
	}

	@Override
	public int getComparatorSignal() {
		return getMana() > 0 ? 1 + (int) ((getMana() / (double) getMaxMana()) * 14) : 0;
	}

	@Override
	public @Nullable RadiusDescriptor getRadius() {
		return null;
	}

	@Override
	public void emptyManaIntoCollector() {
		ManaCollector collector = findBoundTile();
		if (collector != null && !collector.isFull() && getMana() > 0) {
			int manaval = Math.min(getMaxTransfer(), Math.min(getMana(), collector.getMaxMana() - collector.getCurrentMana()));
			if (manaval > 0) {
				addMana(-manaval);
				collector.receiveMana(manaval);
				sync();
			}
		}
	}
}
