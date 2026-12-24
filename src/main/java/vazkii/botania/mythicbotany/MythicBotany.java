package vazkii.botania.mythicbotany;

import com.google.common.base.Suppliers;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DataPackRegistryEvent;
import net.minecraftforge.registries.ForgeRegistries;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.block.Wandable;
import vazkii.botania.api.mana.ManaItem;
import vazkii.botania.api.mana.ManaReceiver;
import vazkii.botania.api.mana.spark.SparkAttachable;
import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.common.crafting.MythicBotanyRecipeTypes;
import vazkii.botania.common.enchantment.MythicBotanyEnchantments;
import vazkii.botania.common.entity.MythicBotanyEntities;
import vazkii.botania.common.item.MythicBotanyItems;
import vazkii.botania.common.item.equipment.tool.terrasteel.TerraShattererItem;
import vazkii.botania.common.world.MythicBotanyFeatures;
import vazkii.botania.forge.CapabilityUtil;
import vazkii.botania.mythicbotany.advancement.ModCriteria;
import vazkii.botania.mythicbotany.alfheim.teleporter.AlfheimPortalHandler;
import vazkii.botania.mythicbotany.alfheim.worldgen.placement.AlfheimGroundModifier;
import vazkii.botania.mythicbotany.alfheim.worldgen.tree.RandomFoliagePlacer;
import vazkii.botania.mythicbotany.alfheim.worldgen.tree.ShatteredTrunkPlacer;
import vazkii.botania.mythicbotany.alftools.GreatestManaRing;
import vazkii.botania.mythicbotany.config.ClientConfig;
import vazkii.botania.mythicbotany.config.MythicConfig;
import vazkii.botania.mythicbotany.kvasir.WanderingTraderRuneInput;
import vazkii.botania.mythicbotany.libx.loot.AdditionLootModifier;
import vazkii.botania.mythicbotany.libx.loot.AllLootEntry;
import vazkii.botania.mythicbotany.libx.sandbox.EmptySurfaceRule;
import vazkii.botania.mythicbotany.libx.sandbox.SandBox;
import vazkii.botania.mythicbotany.libx.sandbox.density.DensityClamp;
import vazkii.botania.mythicbotany.libx.sandbox.density.DensityDebug;
import vazkii.botania.mythicbotany.libx.sandbox.density.DensityInfluence;
import vazkii.botania.mythicbotany.libx.sandbox.density.DensityLerp;
import vazkii.botania.mythicbotany.libx.sandbox.density.DensitySmash;
import vazkii.botania.mythicbotany.libx.sandbox.generator.BiomeLayer;
import vazkii.botania.mythicbotany.libx.sandbox.generator.ExtendedNoiseChunkGenerator;
import vazkii.botania.mythicbotany.libx.sandbox.generator.LayeredBiomeSource;
import vazkii.botania.mythicbotany.libx.sandbox.placement.HeightPlacementFilter;
import vazkii.botania.mythicbotany.libx.sandbox.placement.InvertPlacementFilter;
import vazkii.botania.mythicbotany.libx.sandbox.surface.BiomeSurface;
import vazkii.botania.mythicbotany.libx.sandbox.surface.SurfaceRuleSet;
import vazkii.botania.mythicbotany.loot.AlfsteelDisposeModifier;
import vazkii.botania.mythicbotany.loot.FimbultyrModifier;
import vazkii.botania.mythicbotany.mjoellnir.MjoellnirRuneOutput;
import vazkii.botania.mythicbotany.network.MythicNetwork;
import vazkii.botania.mythicbotany.pylon.PylonRepairables;
import vazkii.botania.mythicbotany.rune.RuneRitualRecipe;

import javax.annotation.Nonnull;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

@Mod(MythicBotany.MOD_ID)
public final class MythicBotany {
	public static final String MOD_ID = "mythicbotany";
	public static final Logger logger = LoggerFactory.getLogger(MOD_ID);

	private static MythicBotany instance;
	private static MythicNetwork network;

	public MythicBotany() {
		instance = this;
		network = new MythicNetwork();

		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MythicConfig.COMMON_CONFIG);
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.CLIENT_CONFIG);

		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		modBus.addListener((ModConfigEvent e) -> {
			if (e.getConfig().getSpec() == MythicConfig.COMMON_CONFIG) {
				MythicConfig.syncFromSpec();
			}
		});
		modBus.addListener(this::createDatapackRegistries);
		modBus.addListener(this::commonSetup);
		modBus.addListener(this::sendIMC);
		modBus.addListener(MythicBotanyEntities::createSpawnPlacement);

		registryInit(modBus);

		MinecraftForge.EVENT_BUS.addListener(this::serverStart);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, this::datapacksReloaded);
		MinecraftForge.EVENT_BUS.register(new EventListener());
		MinecraftForge.EVENT_BUS.addListener(AlfheimPortalHandler::serverStarted);
		MinecraftForge.EVENT_BUS.addListener(AlfheimPortalHandler::endTick);
	}

	@Nonnull
	public static MythicBotany getInstance() {
		return instance;
	}

	@Nonnull
	public static MythicNetwork getNetwork() {
		return network;
	}

	public static ResourceLocation resource(String path) {
		return MYTHICBOTANY.id(path);
	}

	private void registryInit(IEventBus modBus) {
		MYTHICBOTANY.onRegisterInit(() -> {
			MythicBotanyBlocks.init();
			MythicBotanyBlockEntities.init();
			MythicBotanyItems.init();
			MythicBotanyEntities.init();
			MythicBotanyRecipeTypes.init();
			MythicBotanyFeatures.init();
			MythicBotanyEnchantments.init();

			MYTHICBOTANY.register(Registries.FOLIAGE_PLACER_TYPE, "random_foliage", RandomFoliagePlacer.TYPE);
			MYTHICBOTANY.register(Registries.TRUNK_PLACER_TYPE, "shattered_trunk", ShatteredTrunkPlacer.TYPE);
			MYTHICBOTANY.register(Registries.PLACEMENT_MODIFIER_TYPE, "alfheim_ground", AlfheimGroundModifier.TYPE);
			MYTHICBOTANY.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "dispose", AlfsteelDisposeModifier.CODEC);
			MYTHICBOTANY.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "fimbultyr", FimbultyrModifier.CODEC);

			if (!ModList.get().isLoaded("libx")) {
				MYTHICBOTANY.register(Registries.LOOT_POOL_ENTRY_TYPE, AllLootEntry.ID, AllLootEntry.TYPE);
				MYTHICBOTANY.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, new ResourceLocation("libx", "addition"), AdditionLootModifier.CODEC);
				MYTHICBOTANY.register(Registries.MATERIAL_RULE, new ResourceLocation("libx", "empty"), EmptySurfaceRule.CODEC);
				MYTHICBOTANY.register(Registries.CHUNK_GENERATOR, new ResourceLocation("libx", "noise"), ExtendedNoiseChunkGenerator.CODEC);
				MYTHICBOTANY.register(Registries.BIOME_SOURCE, new ResourceLocation("libx", "layered"), LayeredBiomeSource.CODEC);
				MYTHICBOTANY.register(Registries.PLACEMENT_MODIFIER_TYPE, new ResourceLocation("libx", "inverted"), InvertPlacementFilter.TYPE);
				MYTHICBOTANY.register(Registries.PLACEMENT_MODIFIER_TYPE, new ResourceLocation("libx", "height_filter"), HeightPlacementFilter.TYPE);
				MYTHICBOTANY.registerSupplier(Registries.DENSITY_FUNCTION_TYPE, new ResourceLocation("libx", "smash"), DensitySmash.CODEC::codec);
				MYTHICBOTANY.registerSupplier(Registries.DENSITY_FUNCTION_TYPE, new ResourceLocation("libx", "influence"), DensityInfluence.CODEC::codec);
				MYTHICBOTANY.registerSupplier(Registries.DENSITY_FUNCTION_TYPE, new ResourceLocation("libx", "debug"), DensityDebug.CODEC::codec);
				MYTHICBOTANY.registerSupplier(Registries.DENSITY_FUNCTION_TYPE, new ResourceLocation("libx", "lerp"), DensityLerp.CODEC::codec);
				MYTHICBOTANY.registerSupplier(Registries.DENSITY_FUNCTION_TYPE, new ResourceLocation("libx", "clamp"), DensityClamp.CODEC::codec);
			}
		});

		MYTHICBOTANY.creativeTab(() -> CreativeModeTab.builder()
				.title(Component.translatable("itemGroup.mythicbotany"))
				.icon(() -> new ItemStack(MythicBotanyItems.alfsteelSword))
				.build());
		MYTHICBOTANY.attach(modBus);
	}

	private void createDatapackRegistries(DataPackRegistryEvent.NewRegistry event) {
		if (!ModList.get().isLoaded("libx")) {
			event.dataPackRegistry(SandBox.SURFACE_RULE_SET, SurfaceRuleSet.DIRECT_CODEC, null);
			event.dataPackRegistry(SandBox.BIOME_SURFACE, BiomeSurface.DIRECT_CODEC, null);
			event.dataPackRegistry(SandBox.BIOME_LAYER, BiomeLayer.DIRECT_CODEC, null);
		}
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		logger.info("Loading MythicBotany (merged into Botania-gto)");
		registerEvents();
		event.enqueueWork(() -> {
			ModCriteria.setup();
			PylonRepairables.register(new PylonRepairables.ItemPylonRepairable(), PylonRepairables.PRIORITY_ITEM_WITH_INTERFACE);
			PylonRepairables.register(new PylonRepairables.MendingPylonRepairable(), PylonRepairables.PRIORITY_MENDING);
			RuneRitualRecipe.registerSpecialInput(WanderingTraderRuneInput.INSTANCE);
			RuneRitualRecipe.registerSpecialOutput(MjoellnirRuneOutput.INSTANCE);
		});
	}

	private void registerEvents() {
		IEventBus bus = MinecraftForge.EVENT_BUS;
		bus.addGenericListener(BlockEntity.class, this::attachBeCaps);
		bus.addGenericListener(ItemStack.class, this::attachItemCaps);
	}

	private static final Supplier<Map<Item, Function<ItemStack, ManaItem>>> MANA_ITEM = Suppliers.memoize(() -> Map.of(
			MythicBotanyItems.alfsteelPick, TerraShattererItem.ManaItemImpl::new,
			MythicBotanyItems.manaRingGreatest, GreatestManaRing.GreatestManaItemImpl::new
	));

	private void attachItemCaps(AttachCapabilitiesEvent<ItemStack> e) {
		var stack = e.getObject();
		var makeManaItem = MANA_ITEM.get().get(stack.getItem());
		if (makeManaItem != null) {
			e.addCapability(MYTHICBOTANY.id("mana_item"),
					CapabilityUtil.makeProvider(BotaniaForgeCapabilities.MANA_ITEM, makeManaItem.apply(stack)));
		}
	}

	private void attachBeCaps(AttachCapabilitiesEvent<BlockEntity> e) {
		var be = e.getObject();
		var type = be.getType();
		if (type == MythicBotanyBlockEntities.MANA_INFUSER
				|| type == MythicBotanyBlockEntities.ALFSTEEL_PYLON
				|| type == MythicBotanyBlockEntities.YGGDRASIL_BRANCH
				|| type == MythicBotanyBlockEntities.MANA_COLLECTOR) {
			e.addCapability(MYTHICBOTANY.id("mana_receiver"),
					CapabilityUtil.makeProvider(BotaniaForgeCapabilities.MANA_RECEIVER, (ManaReceiver) be));
		}
		if (type == MythicBotanyBlockEntities.ALFSTEEL_PYLON
				|| type == MythicBotanyBlockEntities.YGGDRASIL_BRANCH
				|| type == MythicBotanyBlockEntities.MANA_COLLECTOR) {
			e.addCapability(MYTHICBOTANY.id("wandable"),
					CapabilityUtil.makeProvider(BotaniaForgeCapabilities.WANDABLE, (Wandable) be));
		}
		if (type == MythicBotanyBlockEntities.MANA_INFUSER
				|| type == MythicBotanyBlockEntities.MANA_COLLECTOR) {
			e.addCapability(MYTHICBOTANY.id("spark_attachable"),
					CapabilityUtil.makeProvider(BotaniaForgeCapabilities.SPARK_ATTACHABLE, (SparkAttachable) be));
		}
	}

	private void sendIMC(InterModEnqueueEvent event) {
		InterModComms.sendTo("apotheosis", "set_ench_hard_cap", () -> new EnchantmentInstance(MythicBotanyEnchantments.hammerMobility, 5));
		InterModComms.sendTo("apotheosis", "loot_category_override", () -> Map.entry(MythicBotanyBlocks.mjoellnir.asItem(), "sword"));
	}

	private void serverStart(ServerStartingEvent event) {
		RecipeRemover.removeRecipes(event.getServer().getRecipeManager());
	}

	private void datapacksReloaded(OnDatapackSyncEvent event) {
		RecipeRemover.removeRecipes(event.getPlayerList().getServer().getRecipeManager());
	}
}
