package vazkii.botania.common.block.block_entity;

import net.minecraft.world.level.block.entity.BlockEntityType;

import vazkii.botania.api.block.WandHUD;
import vazkii.botania.mythicbotany.alfheim.teleporter.TileReturnPortal;
import vazkii.botania.mythicbotany.base.BlockEntityMana;
import vazkii.botania.mythicbotany.collector.TileManaCollector;
import vazkii.botania.mythicbotany.infuser.TileManaInfuser;
import vazkii.botania.mythicbotany.mimir.TileYggdrasilBranch;
import vazkii.botania.mythicbotany.mjoellnir.TileMjoellnir;
import vazkii.botania.mythicbotany.pylon.TileAlfsteelPylon;
import vazkii.botania.mythicbotany.rune.TileCentralRuneHolder;
import vazkii.botania.mythicbotany.rune.TileRuneHolder;

import static vazkii.botania.common.block.MythicBotanyBlocks.alfsteelPylon;
import static vazkii.botania.common.block.MythicBotanyBlocks.centralRuneHolder;
import static vazkii.botania.common.block.MythicBotanyBlocks.manaCollector;
import static vazkii.botania.common.block.MythicBotanyBlocks.manaInfuser;
import static vazkii.botania.common.block.MythicBotanyBlocks.mjoellnir;
import static vazkii.botania.common.block.MythicBotanyBlocks.returnPortal;
import static vazkii.botania.common.block.MythicBotanyBlocks.runeHolder;
import static vazkii.botania.common.block.MythicBotanyBlocks.yggdrasilBranch;
import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

public class MythicBotanyBlockEntities {
	public static final BlockEntityType<TileManaInfuser> MANA_INFUSER = MYTHICBOTANY.blockEntity("mana_infuser", TileManaInfuser::new, manaInfuser);
	public static final BlockEntityType<TileAlfsteelPylon> ALFSTEEL_PYLON = MYTHICBOTANY.blockEntity("alfsteel_pylon", TileAlfsteelPylon::new, alfsteelPylon);
	public static final BlockEntityType<TileManaCollector> MANA_COLLECTOR = MYTHICBOTANY.blockEntity("mana_collector", TileManaCollector::new, manaCollector);
	public static final BlockEntityType<TileYggdrasilBranch> YGGDRASIL_BRANCH = MYTHICBOTANY.blockEntity("yggdrasil_branch", TileYggdrasilBranch::new, yggdrasilBranch);
	public static final BlockEntityType<TileRuneHolder> RUNE_HOLDER = MYTHICBOTANY.blockEntity("rune_holder", TileRuneHolder::new, runeHolder);
	public static final BlockEntityType<TileCentralRuneHolder> CENTRAL_RUNE_HOLDER = MYTHICBOTANY.blockEntity("central_rune_holder", TileCentralRuneHolder::new, centralRuneHolder);
	public static final BlockEntityType<TileMjoellnir> MJOELLNIR = MYTHICBOTANY.blockEntity("mjoellnir", TileMjoellnir::new, mjoellnir);
	public static final BlockEntityType<TileReturnPortal> RETURN_PORTAL = MYTHICBOTANY.blockEntity("return_portal", TileReturnPortal::new, returnPortal);

	public static void init() {}

	public static void registerWandHudCaps(BotaniaBlockEntities.BECapConsumer<WandHUD> consumer) {
		consumer.accept(be -> new BlockEntityMana.WandHud((BlockEntityMana) be), ALFSTEEL_PYLON, MANA_COLLECTOR, YGGDRASIL_BRANCH);
	}
}
