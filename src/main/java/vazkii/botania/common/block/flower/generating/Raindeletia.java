package vazkii.botania.common.block.flower.generating;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.mythicbotany.config.MythicConfig;

public class Raindeletia extends MythicGeneratingFlowerBlockEntity {
	public Raindeletia(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public int getColor() {
		return 0x1E1CD8;
	}

	@Override
	public boolean isOvergrowthAffected() {
		return false;
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (level != null && !level.isClientSide) {
			BlockPos origin = getEffectivePos();
			float multiplier = 0;
			if (level.isRainingAt(origin)) {
				multiplier = level.isThundering() ? MythicConfig.flowers.raindeletia.thunder : MythicConfig.flowers.raindeletia.rain;
			}
			if (multiplier <= 0) {
				return;
			}
			var below = level.getBlockState(origin.below()).getBlock();
			if (below == BotaniaBlocks.enchantedSoil) {
				multiplier *= MythicConfig.flowers.raindeletia.enchanted_soil;
			} else if (below == BotaniaBlocks.vividGrass) {
				multiplier *= MythicConfig.flowers.raindeletia.vivid_grass;
			} else if (below == BotaniaBlocks.dryGrass) {
				multiplier *= MythicConfig.flowers.raindeletia.dry_grass;
			}

			int manaTransfer = Math.round(multiplier * MythicConfig.flowers.raindeletia.base);
			if (manaTransfer > 0) {
				addMana(manaTransfer);
				sync();
			}
		}
	}
}
