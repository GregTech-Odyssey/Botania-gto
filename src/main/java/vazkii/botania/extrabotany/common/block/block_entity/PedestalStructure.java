package vazkii.botania.extrabotany.common.block.block_entity;

import com.google.common.base.Suppliers;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;

import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import vazkii.botania.extrabotany.api.gaia.BlockPatternExtend;
import vazkii.botania.extrabotany.api.gaia.BlockPatternExtendBuilder;
import vazkii.botania.extrabotany.api.gaia.BlockTagPredicate;
import vazkii.botania.extrabotany.common.lib.ExtraBotanyTags;
import vazkii.patchouli.api.IMultiblock;
import vazkii.patchouli.api.PatchouliAPI;

import java.util.function.Predicate;
import java.util.function.Supplier;

public final class PedestalStructure {

	public static final BlockPos[] POOL_LOCATIONS = {
			new BlockPos(3, 0, 3), new BlockPos(-3, 0, 3), new BlockPos(3, 0, -3), new BlockPos(-3, 0, -3)
	};

	public static final String[][] TIER1_PATTERN = {
			{
					"P___P",
					"_____",
					"__0__",
					"_____",
					"P___P",
			}
	};

	public static final String[][] TIER2_PATTERN = {
			{
					"P_____P",
					"_______",
					"_______",
					"_______",
					"_______",
					"_______",
					"P_____P",
			},
			{
					"M_____M",
					"_P___P_",
					"_______",
					"___0___",
					"_______",
					"_P___P_",
					"M_____M",
			},
			{
					"_______",
					"_SSSSS_",
					"_S___S_",
					"_S___S_",
					"_S___S_",
					"_SSSSS_",
					"_______",
			},
	};

	public static final Supplier<IMultiblock> TIER_1_PATCHOULI = Suppliers.memoize(() -> {
		var pedestal = PatchouliAPI.get().tagMatcher(ExtraBotanyTags.Blocks.PEDESTALS);
		return PatchouliAPI.get().makeMultiblock(
				TIER1_PATTERN,
				'P', BotaniaBlocks.naturaPylon,
				'0', pedestal
		);
	});

	public static final Supplier<IMultiblock> TIER_2_PATCHOULI = Suppliers.memoize(() -> {
		var pedestal = PatchouliAPI.get().tagMatcher(ExtraBotanyTags.Blocks.PEDESTALS);
		var manaPool = PatchouliAPI.get().tagMatcher(ExtraBotanyTags.Blocks.MANA_POOLS);
		return PatchouliAPI.get().makeMultiblock(
				TIER2_PATTERN,
				'P', BotaniaBlocks.naturaPylon,
				'0', pedestal,
				'S', BotaniaBlocks.shimmerrock,
				'M', manaPool
		);
	});

	private static final Predicate<BlockInWorld>[][][] TIER_1_PREDICATES = BlockPatternExtendBuilder.start()
			.aisle(TIER1_PATTERN[0])
			.where('_', BlockInWorld.hasState(BlockStatePredicate.ANY))
			.where('0', BlockInWorld.hasState(BlockTagPredicate.forTag(ExtraBotanyTags.Blocks.PEDESTALS)))
			.where('P', BlockInWorld.hasState(BlockStatePredicate.forBlock(BotaniaBlocks.naturaPylon)))
			.createPattern();

	private static final Predicate<BlockInWorld>[][][] TIER_2_PREDICATES = BlockPatternExtendBuilder.start()
			.aisle(TIER2_PATTERN[0])
			.aisle(TIER2_PATTERN[1])
			.aisle(TIER2_PATTERN[2])
			.where('_', BlockInWorld.hasState(BlockStatePredicate.ANY))
			.where('0', BlockInWorld.hasState(BlockTagPredicate.forTag(ExtraBotanyTags.Blocks.PEDESTALS)))
			.where('P', BlockInWorld.hasState(BlockStatePredicate.forBlock(BotaniaBlocks.naturaPylon)))
			.where('S', BlockInWorld.hasState(BlockStatePredicate.forBlock(BotaniaBlocks.shimmerrock)))
			.where('M', BlockInWorld.hasState(BlockTagPredicate.forTag(ExtraBotanyTags.Blocks.MANA_POOLS)))
			.createPattern();

	private static final BlockPatternExtend TIER_1_MATCHER = new BlockPatternExtend(TIER_1_PREDICATES);
	private static final BlockPatternExtend TIER_2_MATCHER = new BlockPatternExtend(TIER_2_PREDICATES);

	private PedestalStructure() {}

	public static int detectTier(Level level, BlockPos pos) {
		int tier = 0;
		if (TIER_1_MATCHER.findFlat(level, pos) != null) {
			tier = 1;
		}
		if (TIER_2_MATCHER.findFlat(level, pos) != null) {
			tier = 2;
		}
		return tier;
	}

	public static int collectChargeAmount(Level level, BlockPos center, int tier) {
		int amount = 0;
		if (tier >= 1) {
			amount += 4;
		}
		if (tier >= 2) {
			amount += 5;
			for (BlockPos offset : POOL_LOCATIONS) {
				BlockEntity tile = level.getBlockEntity(center.offset(offset.getX(), offset.getY(), offset.getZ()));
				if (tile instanceof ManaPoolBlockEntity pool && pool.getCurrentMana() >= 10) {
					pool.receiveMana(-10);
					amount += 2;
				}
			}
		}
		return amount;
	}
}
