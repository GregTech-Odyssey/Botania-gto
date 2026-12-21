package vazkii.botania.common.block.block_entity;

import net.minecraft.world.level.block.entity.BlockEntityType;

import vazkii.botania.extrabotany.common.block.block_entity.ManaChargerBlockEntity;
import vazkii.botania.extrabotany.common.block.block_entity.PedestalBlockEntity;
import vazkii.botania.extrabotany.common.block.block_entity.PowerFrameBlockEntity;
import vazkii.botania.extrabotany.common.lib.LibBlockNames;

import static vazkii.botania.common.block.ExtraBotanyBlocks.ALL_PEDESTALS;
import static vazkii.botania.common.block.ExtraBotanyBlocks.manaCharger;
import static vazkii.botania.common.block.ExtraBotanyBlocks.powerFrame;
import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public class ExtraBotanyBlockEntities {
	public static final BlockEntityType<PedestalBlockEntity> PEDESTAL = EXTRABOTANY.blockEntity(LibBlockNames.PEDESTAL, PedestalBlockEntity::new, ALL_PEDESTALS);
	public static final BlockEntityType<ManaChargerBlockEntity> MANA_CHARGER = EXTRABOTANY.blockEntity(LibBlockNames.MANA_CHARGER, ManaChargerBlockEntity::new, manaCharger);
	public static final BlockEntityType<PowerFrameBlockEntity> POWER_FRAME = EXTRABOTANY.blockEntity(LibBlockNames.POWER_FRAME, PowerFrameBlockEntity::new, powerFrame);

	public static void init() {}
}
