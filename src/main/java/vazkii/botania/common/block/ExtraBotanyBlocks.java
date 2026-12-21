package vazkii.botania.common.block;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import vazkii.botania.common.block.decor.stairs.BotaniaStairBlock;
import vazkii.botania.common.item.ExtraBotanyItems;
import vazkii.botania.extrabotany.common.block.PedestalBlock;
import vazkii.botania.extrabotany.common.block.mana.DimensionCatalystBlock;
import vazkii.botania.extrabotany.common.block.mana.ManaChargerBlock;
import vazkii.botania.extrabotany.common.block.mana.PowerFrameBlock;
import vazkii.botania.extrabotany.common.lib.LibBlockNames;

import java.util.Locale;

import static vazkii.botania.common.lib.LibBlockNames.SLAB_SUFFIX;
import static vazkii.botania.common.lib.LibBlockNames.STAIR_SUFFIX;
import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public final class ExtraBotanyBlocks {
	public static final Block shadowiumBlock = block(LibBlockNames.SHADOWIUM_BLOCK, new BotaniaBlock(BlockBehaviour.Properties.of()
			.strength(3, 10)
			.sound(SoundType.METAL)
			.instrument(NoteBlockInstrument.IRON_XYLOPHONE)
			.mapColor(MapColor.COLOR_BLACK)
			.requiresCorrectToolForDrops()));
	public static final Block photoniumBlock = block(LibBlockNames.PHOTONIUM_BLOCK, new BotaniaBlock(BlockBehaviour.Properties.copy(shadowiumBlock)
			.mapColor(MapColor.TERRACOTTA_WHITE)
			.lightLevel(state -> 15)));
	public static final Block aerialiteBlock = block(LibBlockNames.AERIALITE_BLOCK, new BotaniaBlock(BlockBehaviour.Properties.copy(shadowiumBlock)
			.mapColor(MapColor.LAPIS)));
	public static final Block orichalcosBlock = EXTRABOTANY.blockWithItem(LibBlockNames.ORICHALCOS_BLOCK, new BotaniaBlock(BlockBehaviour.Properties.of()
			.strength(10, 1200.0F)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.mapColor(MapColor.TERRACOTTA_PURPLE)), ExtraBotanyItems.defaultBuilder().rarity(Rarity.EPIC));
	public static final Block dimensionCatalyst = block(LibBlockNames.DIMENSION_CATALYST, new DimensionCatalystBlock(BlockBehaviour.Properties.copy(BotaniaBlocks.livingrock)));
	public static final Block livingrockPedestal = block(LibBlockNames.PEDESTAL_PREFIX + PedestalBlock.Variant.LIVINGROCK.name().toLowerCase(Locale.ROOT),
			new PedestalBlock(PedestalBlock.Variant.LIVINGROCK, BlockBehaviour.Properties.of()
					.strength(3.5F)
					.sound(SoundType.STONE)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.requiresCorrectToolForDrops()
					.mapColor(MapColor.TERRACOTTA_WHITE)));
	public static final Block calcitePedestal = block(LibBlockNames.PEDESTAL_PREFIX + PedestalBlock.Variant.CALCITE.name().toLowerCase(Locale.ROOT),
			new PedestalBlock(PedestalBlock.Variant.CALCITE, BlockBehaviour.Properties.copy(livingrockPedestal).sound(SoundType.CALCITE)));
	public static final Block[] ALL_PEDESTALS = new Block[] { livingrockPedestal, calcitePedestal };
	public static final Block powerFrame = block(LibBlockNames.POWER_FRAME, new PowerFrameBlock(BlockBehaviour.Properties.copy(Blocks.SPAWNER)));
	public static final Block manaCharger = block(LibBlockNames.MANA_CHARGER, new ManaChargerBlock(BlockBehaviour.Properties.copy(BotaniaBlocks.livingwood)
			.explosionResistance(1.0F)
			.mapColor(MapColor.TERRACOTTA_WHITE)));

	public static final Block gaiaQuartzBlock = block(LibBlockNames.GAIA_QUARTZ + "_block", new BotaniaBlock(BlockBehaviour.Properties.copy(Blocks.QUARTZ_BLOCK).mapColor(MapColor.COLOR_LIGHT_GREEN)));
	public static final Block gaiaQuartzStairs = block(LibBlockNames.GAIA_QUARTZ + STAIR_SUFFIX, new BotaniaStairBlock(gaiaQuartzBlock.defaultBlockState(), BlockBehaviour.Properties.copy(gaiaQuartzBlock)));
	public static final Block gaiaQuartzSlab = block(LibBlockNames.GAIA_QUARTZ + SLAB_SUFFIX, new SlabBlock(BlockBehaviour.Properties.copy(gaiaQuartzBlock)));
	public static final Block chiseledGaiaQuartzBlock = block("chiseled_" + LibBlockNames.GAIA_QUARTZ + "_block", new BotaniaBlock(BlockBehaviour.Properties.copy(gaiaQuartzBlock)));
	public static final Block gaiaQuartzBricks = block(LibBlockNames.GAIA_QUARTZ + "_bricks", new BotaniaBlock(BlockBehaviour.Properties.copy(gaiaQuartzBlock)));
	public static final Block gaiaQuartzPillar = block(LibBlockNames.GAIA_QUARTZ + "_pillar", new RotatedPillarBlock(BlockBehaviour.Properties.copy(gaiaQuartzBlock)));
	public static final Block smoothGaiaQuartz = block("smooth_" + LibBlockNames.GAIA_QUARTZ, new BotaniaBlock(BlockBehaviour.Properties.copy(gaiaQuartzBlock)));
	public static final Block smoothGaiaQuartzStairs = block("smooth_" + LibBlockNames.GAIA_QUARTZ + STAIR_SUFFIX, new BotaniaStairBlock(smoothGaiaQuartz.defaultBlockState(), BlockBehaviour.Properties.copy(smoothGaiaQuartz)));
	public static final Block smoothGaiaQuartzSlab = block("smooth_" + LibBlockNames.GAIA_QUARTZ + SLAB_SUFFIX, new SlabBlock(BlockBehaviour.Properties.copy(smoothGaiaQuartz)));

	public static final Block elementiumQuartzBlock = block(LibBlockNames.ELEMENTIUM_QUARTZ + "_block", new BotaniaBlock(BlockBehaviour.Properties.copy(Blocks.QUARTZ_BLOCK).mapColor(MapColor.COLOR_PINK)));
	public static final Block elementiumQuartzStairs = block(LibBlockNames.ELEMENTIUM_QUARTZ + STAIR_SUFFIX, new BotaniaStairBlock(elementiumQuartzBlock.defaultBlockState(), BlockBehaviour.Properties.copy(elementiumQuartzBlock)));
	public static final Block elementiumQuartzSlab = block(LibBlockNames.ELEMENTIUM_QUARTZ + SLAB_SUFFIX, new SlabBlock(BlockBehaviour.Properties.copy(elementiumQuartzBlock)));
	public static final Block chiseledElementiumQuartzBlock = block("chiseled_" + LibBlockNames.ELEMENTIUM_QUARTZ + "_block", new BotaniaBlock(BlockBehaviour.Properties.copy(elementiumQuartzBlock)));
	public static final Block elementiumQuartzBricks = block(LibBlockNames.ELEMENTIUM_QUARTZ + "_bricks", new BotaniaBlock(BlockBehaviour.Properties.copy(elementiumQuartzBlock)));
	public static final Block elementiumQuartzPillar = block(LibBlockNames.ELEMENTIUM_QUARTZ + "_pillar", new RotatedPillarBlock(BlockBehaviour.Properties.copy(elementiumQuartzBlock)));
	public static final Block smoothElementiumQuartz = block("smooth_" + LibBlockNames.ELEMENTIUM_QUARTZ, new BotaniaBlock(BlockBehaviour.Properties.copy(elementiumQuartzBlock)));
	public static final Block smoothElementiumQuartzStairs = block("smooth_" + LibBlockNames.ELEMENTIUM_QUARTZ + STAIR_SUFFIX, new BotaniaStairBlock(smoothElementiumQuartz.defaultBlockState(), BlockBehaviour.Properties.copy(smoothElementiumQuartz)));
	public static final Block smoothElementiumQuartzSlab = block("smooth_" + LibBlockNames.ELEMENTIUM_QUARTZ + SLAB_SUFFIX, new SlabBlock(BlockBehaviour.Properties.copy(smoothElementiumQuartz)));

	public static final Block[] ALL_QUARTZ = new Block[] {
			gaiaQuartzBlock, gaiaQuartzStairs, gaiaQuartzSlab,
			chiseledGaiaQuartzBlock, gaiaQuartzBricks, gaiaQuartzPillar,
			smoothGaiaQuartz, smoothGaiaQuartzStairs, smoothGaiaQuartzSlab,
			elementiumQuartzBlock, elementiumQuartzStairs, elementiumQuartzSlab,
			chiseledElementiumQuartzBlock, elementiumQuartzBricks, elementiumQuartzPillar,
			smoothElementiumQuartz, smoothElementiumQuartzStairs, smoothElementiumQuartzSlab
	};

	private static <T extends Block> T block(String path, T block) {
		return EXTRABOTANY.blockWithItem(path, block, ExtraBotanyItems.defaultBuilder());
	}

	public static void init() {}
}
