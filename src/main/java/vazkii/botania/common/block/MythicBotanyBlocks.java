package vazkii.botania.common.block;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

import vazkii.botania.common.block.flower.functional.Aquapanthus;
import vazkii.botania.common.block.flower.functional.Exoblaze;
import vazkii.botania.common.block.flower.functional.Hellebore;
import vazkii.botania.common.block.flower.functional.Petrunia;
import vazkii.botania.common.block.flower.generating.Feysythia;
import vazkii.botania.common.block.flower.generating.Raindeletia;
import vazkii.botania.common.block.flower.generating.WitherAconite;
import vazkii.botania.common.item.block.BlockItemWithSpecialRenderer;
import vazkii.botania.common.registry.FlowerEntry;
import vazkii.botania.common.registry.FlowerSpec;
import vazkii.botania.mythicbotany.alfheim.content.BlockAlfheimLeaves;
import vazkii.botania.mythicbotany.alfheim.teleporter.BlockReturnPortal;
import vazkii.botania.mythicbotany.collector.BlockManaCollector;
import vazkii.botania.mythicbotany.infuser.BlockManaInfuser;
import vazkii.botania.mythicbotany.mimir.BlockYggdrasilBranch;
import vazkii.botania.mythicbotany.mjoellnir.BlockMjoellnir;
import vazkii.botania.mythicbotany.mjoellnir.ItemMjoellnir;
import vazkii.botania.mythicbotany.pylon.BlockAlfsteelPylon;
import vazkii.botania.mythicbotany.rune.BlockCentralRuneHolder;
import vazkii.botania.mythicbotany.rune.BlockRuneHolder;

import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

public class MythicBotanyBlocks {
	public static final Block manaInfuser = MYTHICBOTANY.blockWithItem("mana_infuser", new BlockManaInfuser(Properties.of().strength(20)), new Item.Properties());
	public static final Block alfsteelBlock = MYTHICBOTANY.blockWithItem("alfsteel_block", new Block(Properties.copy(Blocks.EMERALD_BLOCK).strength(20).requiresCorrectToolForDrops()), new Item.Properties());
	public static final Block alfsteelPylon = MYTHICBOTANY.blockWithItem("alfsteel_pylon", new BlockAlfsteelPylon(Properties.copy(BotaniaBlocks.naturaPylon).strength(5.5f).sound(SoundType.METAL).lightLevel(s -> 7)), b -> new BlockItemWithSpecialRenderer(b, new Item.Properties()));
	public static final Block manaCollector = MYTHICBOTANY.blockWithItem("mana_collector", new BlockManaCollector(Properties.of().strength(5)), new Item.Properties());

	public static final FlowerEntry<Exoblaze> EXOBLAZE = MYTHICBOTANY.flower("exoblaze",
			FlowerSpec.functionalTyped(Exoblaze::new).floatingSuffix("_floating").splitFloatingBlockEntity().comparator());
	public static final FlowerEntry<WitherAconite> WITHER_ACONITE = MYTHICBOTANY.flower("wither_aconite",
			FlowerSpec.generatingTyped(WitherAconite::new).floatingSuffix("_floating").splitFloatingBlockEntity().comparator());
	public static final FlowerEntry<Aquapanthus> AQUAPANTHUS = MYTHICBOTANY.flower("aquapanthus",
			FlowerSpec.functionalTyped(Aquapanthus::new).floatingSuffix("_floating").splitFloatingBlockEntity().comparator());
	public static final FlowerEntry<Hellebore> HELLEBORE = MYTHICBOTANY.flower("hellebore",
			FlowerSpec.functionalTyped(Hellebore::new).floatingSuffix("_floating").splitFloatingBlockEntity().comparator());
	public static final FlowerEntry<Raindeletia> RAINDELETIA = MYTHICBOTANY.flower("raindeletia",
			FlowerSpec.generatingTyped(Raindeletia::new).floatingSuffix("_floating").splitFloatingBlockEntity().comparator());
	public static final FlowerEntry<Feysythia> FEYSYTHIA = MYTHICBOTANY.flower("feysythia",
			FlowerSpec.generatingTyped(Feysythia::new).floatingSuffix("_floating").splitFloatingBlockEntity().comparator());
	public static final FlowerEntry<Petrunia> PETRUNIA = MYTHICBOTANY.flower("petrunia",
			FlowerSpec.functionalTyped(Petrunia::new).floatingSuffix("_floating").splitFloatingBlockEntity().comparator());

	public static final Block exoblaze = EXOBLAZE.block();
	public static final Block exoblazeFloating = EXOBLAZE.floating();
	public static final Block witherAconite = WITHER_ACONITE.block();
	public static final Block witherAconiteFloating = WITHER_ACONITE.floating();
	public static final Block aquapanthus = AQUAPANTHUS.block();
	public static final Block aquapanthusFloating = AQUAPANTHUS.floating();
	public static final Block hellebore = HELLEBORE.block();
	public static final Block helleboreFloating = HELLEBORE.floating();
	public static final Block raindeletia = RAINDELETIA.block();
	public static final Block raindeletiaFloating = RAINDELETIA.floating();
	public static final Block feysythia = FEYSYTHIA.block();
	public static final Block feysythiaFloating = FEYSYTHIA.floating();
	public static final Block petrunia = PETRUNIA.block();
	public static final Block petruniaFloating = PETRUNIA.floating();

	public static final BlockEntityType<Exoblaze> EXOBLAZE_BE = EXOBLAZE.blockEntityType();
	public static final BlockEntityType<WitherAconite> WITHER_ACONITE_BE = WITHER_ACONITE.blockEntityType();
	public static final BlockEntityType<Aquapanthus> AQUAPANTHUS_BE = AQUAPANTHUS.blockEntityType();
	public static final BlockEntityType<Hellebore> HELLEBORE_BE = HELLEBORE.blockEntityType();
	public static final BlockEntityType<Raindeletia> RAINDELETIA_BE = RAINDELETIA.blockEntityType();
	public static final BlockEntityType<Feysythia> FEYSYTHIA_BE = FEYSYTHIA.blockEntityType();
	public static final BlockEntityType<Petrunia> PETRUNIA_BE = PETRUNIA.blockEntityType();

	public static final Block yggdrasilBranch = MYTHICBOTANY.blockWithItem("yggdrasil_branch", new BlockYggdrasilBranch(Properties.of().strength(4).sound(SoundType.WOOD)), b -> new BlockItemWithSpecialRenderer(b, new Item.Properties()));
	public static final Block runeHolder = MYTHICBOTANY.blockWithItem("rune_holder", new BlockRuneHolder(Properties.copy(Blocks.IRON_BARS).strength(3).sound(SoundType.METAL)), new Item.Properties());
	public static final Block centralRuneHolder = MYTHICBOTANY.blockWithItem("central_rune_holder", new BlockCentralRuneHolder(Properties.copy(Blocks.IRON_BARS).strength(3).sound(SoundType.METAL)), new Item.Properties());
	public static final BlockMjoellnir mjoellnir = MYTHICBOTANY.blockWithItem("mjoellnir", new BlockMjoellnir(Properties.of().strength(-1.0F, 3600000.0F).noLootTable()), b -> new ItemMjoellnir(b, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
	public static final BlockAlfheimLeaves dreamwoodLeaves = MYTHICBOTANY.blockWithItem("dreamwood_leaves", new BlockAlfheimLeaves(), new Item.Properties());
	public static final Block elementiumOre = MYTHICBOTANY.blockWithItem("elementium_ore", new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE).strength(4, 4).requiresCorrectToolForDrops()), new Item.Properties());
	public static final Block dragonstoneOre = MYTHICBOTANY.blockWithItem("dragonstone_ore", new Block(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE).strength(5, 5).requiresCorrectToolForDrops()), new Item.Properties());
	public static final Block goldOre = MYTHICBOTANY.blockWithItem("gold_ore", new Block(BlockBehaviour.Properties.copy(Blocks.GOLD_ORE).strength(3, 3).requiresCorrectToolForDrops()), new Item.Properties());
	public static final Block rawElementiumBlock = MYTHICBOTANY.blockWithItem("raw_elementium_block", new Block(Properties.copy(Blocks.RAW_IRON_BLOCK).requiresCorrectToolForDrops()), new Item.Properties());
	public static final Block returnPortal = MYTHICBOTANY.block("return_portal", new BlockReturnPortal(BlockBehaviour.Properties.of().noCollission().noLootTable().strength(-1.0F).sound(SoundType.GLASS).lightLevel(state -> 4)));

	public static void init() {}
}
