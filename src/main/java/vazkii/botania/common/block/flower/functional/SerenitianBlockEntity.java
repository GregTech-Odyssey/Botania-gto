package vazkii.botania.common.block.flower.functional;

import com.suried.gtoutils.spatial.LevelSectionScanner;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block_entity.FunctionalFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.api.block_entity.SpecialFlowerBlockEntity;
import vazkii.botania.common.block.ExtrabotanyFlowerBlocks;
import vazkii.botania.extrabotany.xplat.ExtraBotanyConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SerenitianBlockEntity extends FunctionalFlowerBlockEntity {
	private static final int COOLDOWN = 20;

	public static final int RANGE = 3;

	private static final String INHIBITION_TAG = "passiveDecayTicks";

	public SerenitianBlockEntity(BlockPos pos, BlockState state) {
		super(ExtrabotanyFlowerBlocks.SERENITIAN, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (getLevel().isClientSide()) {
			return;
		}
		if (ticksExisted % COOLDOWN != 0) {
			return;
		}

		var flowers = getSpecialFlowerNearby();

		for (var flower : flowers) {
			var cmp = new CompoundTag();
			flower.saveAdditional(cmp);
			if (!cmp.contains(INHIBITION_TAG)) {
				continue;
			}
			cmp.putInt(INHIBITION_TAG, 0);
			flower.readFromPacketNBT(cmp);
		}
	}

	public List<SpecialFlowerBlockEntity> getSpecialFlowerNearby() {
		BlockPos base = getEffectivePos();
		int range = getRange();
		List<BlockPos> candidates = new ArrayList<>();
		LevelSectionScanner.betweenClosed(getLevel(), base.offset(-range, 0, -range), base.offset(range, 0, range),
				BlockState::hasBlockEntity, Integer.MAX_VALUE, candidates);
		var flowers = new ArrayList<SpecialFlowerBlockEntity>();
		for (BlockPos candidate : candidates) {
			if (getLevel().getBlockEntity(candidate) instanceof SpecialFlowerBlockEntity flower) {
				flowers.add(flower);
			}
		}
		return Collections.unmodifiableList(flowers);
	}

	@Override
	public int getMaxMana() {
		return 0;
	}

	@Override
	public int getColor() {
		return 0x8A68BF;
	}

	@Override
	public @Nullable RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), getRange());
	}

	public int getRange() {
		return ExtraBotanyConfig.common().serenitianRange();
	}
}
