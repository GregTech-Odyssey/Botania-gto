package vazkii.botania.common.block.flower.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block_entity.FunctionalFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.mythicbotany.rune.TileCentralRuneHolder;

public class Petrunia extends FunctionalFlowerBlockEntity {
	@Nullable
	private BlockPos currentPos = null;
	private int storedMana = 0;

	public Petrunia(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public int getMaxMana() {
		return 300;
	}

	@Override
	public int getColor() {
		return 0xB71A1A;
	}

	@Override
	public int getComparatorSignal() {
		return getMana() > 0 ? 1 + (int) ((getMana() / (double) getMaxMana()) * 14) : 0;
	}

	@Override
	public @Nullable RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), 3);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (level != null && !level.isClientSide) {
			if (currentPos == null) {
				BlockPos origin = getEffectivePos();
				find:
				for (int x = -3; x <= 3; x++) {
					for (int y = -1; y <= 1; y++) {
						for (int z = -3; z <= 3; z++) {
							BlockPos pos = origin.offset(x, y, z);
							if (level.getBlockState(pos).getBlock() == MythicBotanyBlocks.centralRuneHolder) {
								currentPos = pos.immutable();
								break find;
							}
						}
					}
				}
			}
			if (currentPos != null) {
				BlockState state = level.getBlockState(currentPos);
				BlockEntity te = level.getBlockEntity(currentPos);
				if (state.getBlock() != MythicBotanyBlocks.centralRuneHolder || !(te instanceof TileCentralRuneHolder tile)) {
					currentPos = null;
				} else {
					tile.tryStartRitual(
							msg -> {},
							m -> {
								if (storedMana >= m) {
									return true;
								}
								int transfer = Math.min(Math.max(0, m - storedMana), getMana());
								if (transfer > 0) {
									storedMana += transfer;
									addMana(-transfer);
								}
								return storedMana >= m;
							},
							m -> {
								storedMana = Math.max(0, storedMana - m);
								setChanged();
								sync();
							}
					);
				}
			}
		}
	}

	@Override
	public void readFromPacketNBT(CompoundTag nbt) {
		super.readFromPacketNBT(nbt);
		storedMana = nbt.getInt("StoredMana");
		currentPos = nbt.contains("CurrentRuneTargetPos") ? NbtUtils.readBlockPos(nbt.getCompound("CurrentRuneTargetPos")) : null;
	}

	@Override
	public void writeToPacketNBT(CompoundTag nbt) {
		super.writeToPacketNBT(nbt);
		nbt.putInt("StoredMana", storedMana);
		if (currentPos != null) {
			nbt.put("CurrentRuneTargetPos", NbtUtils.writeBlockPos(currentPos));
		}
	}
}
