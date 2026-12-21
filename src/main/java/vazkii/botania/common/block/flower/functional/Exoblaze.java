package vazkii.botania.common.block.flower.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import vazkii.botania.api.block_entity.FunctionalFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;

public class Exoblaze extends FunctionalFlowerBlockEntity {
	public static final int MAX_TICK_TO_NEXT_CHECK = 10;
	public static final int MANA_PER_BREW = 50;

	private transient int tickToNextCheck = 0;

	public Exoblaze(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public int getMaxMana() {
		return 300;
	}

	@Override
	public int getColor() {
		return 0xFFFF22;
	}

	@Override
	public int getComparatorSignal() {
		return getMana() > 0 ? 1 + (int) ((getMana() / (double) getMaxMana()) * 14) : 0;
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (level != null && !level.isClientSide) {
			if (tickToNextCheck > 0) {
				tickToNextCheck -= 1;
				return;
			}
			tickToNextCheck = MAX_TICK_TO_NEXT_CHECK;
			BlockPos basePos = getEffectivePos().immutable();
			boolean worked = false;
			outer:
			for (int xd = -3; xd <= 3; xd++) {
				for (int yd = -1; yd <= 1; yd++) {
					for (int zd = -3; zd <= 3; zd++) {
						if (getMana() < MANA_PER_BREW) {
							break outer;
						}
						BlockEntity te = level.getBlockEntity(basePos.offset(xd, yd, zd));
						if (te instanceof BrewingStandBlockEntity stand && stand.fuel < 20) {
							addMana(-MANA_PER_BREW);
							stand.fuel += 1;
							te.setChanged();
							worked = true;
						}
					}
				}
			}
			if (worked) {
				sync();
			}
		}
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), 3);
	}
}
