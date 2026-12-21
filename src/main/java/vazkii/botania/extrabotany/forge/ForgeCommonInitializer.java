package vazkii.botania.extrabotany.forge;

import com.google.common.base.Suppliers;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.item.Relic;
import vazkii.botania.api.mana.ManaItem;
import vazkii.botania.common.block.ExtraBotanyBlocks;
import vazkii.botania.common.block.ExtrabotanyFlowerBlocks;
import vazkii.botania.common.block.block_entity.ExtraBotanyBlockEntities;
import vazkii.botania.common.brew.ExtraBotanyBrews;
import vazkii.botania.common.brew.ExtraBotanyMobEffects;
import vazkii.botania.common.crafting.ExtraBotanyRecipeTypes;
import vazkii.botania.common.entity.ExtraBotanyEntityType;
import vazkii.botania.common.entity.ExtraBotanyMemoryType;
import vazkii.botania.common.handler.ExtraBotanySounds;
import vazkii.botania.common.item.ExtraBotanyItems;
import vazkii.botania.extrabotany.api.ExtrabotanyForgeCapabilities;
import vazkii.botania.extrabotany.api.item.NatureEnergyItem;
import vazkii.botania.extrabotany.common.advancements.ExtrabotanyCriteriaTriggers;
import vazkii.botania.extrabotany.common.impl.WindImpl;
import vazkii.botania.extrabotany.common.item.brew.InfiniteWineItem;
import vazkii.botania.extrabotany.common.item.equipment.bauble.NatureOrbItem;
import vazkii.botania.extrabotany.common.item.equipment.tool.hammer.RheinHammerItem;
import vazkii.botania.extrabotany.common.item.relic.*;
import vazkii.botania.extrabotany.common.item.relic.void_archives.VoidArchivesItem;
import vazkii.botania.extrabotany.common.item.relic.voidcore.CoreOfTheVoidItem;
import vazkii.botania.extrabotany.common.lib.LibMisc;
import vazkii.botania.extrabotany.common.loot.RewardBagManager;
import vazkii.botania.extrabotany.forge.network.ForgePacketHandler;
import vazkii.botania.forge.CapabilityUtil;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

@Mod(LibMisc.MOD_ID)
public class ForgeCommonInitializer {
	public ForgeCommonInitializer() {
		ModLoadingContext context = ModLoadingContext.get();
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

		ForgeExtrabotanyConfig.setup(context);
		registryInit(modBus);
		modBus.addListener(this::commonSetup);
	}

	public void commonSetup(FMLCommonSetupEvent evt) {
		ForgePacketHandler.init();
		registerEvents();
		evt.enqueueWork(EXTRABOTANY::registerFlowerPots);
	}

	private void registryInit(IEventBus modBus) {
		EXTRABOTANY.onRegisterInit(() -> {
			ExtraBotanySounds.init();
			ExtraBotanyBlocks.init();
			ExtraBotanyBlockEntities.init();
			ExtraBotanyItems.init();
			ExtraBotanyMobEffects.init();
			ExtrabotanyFlowerBlocks.init();
			ExtraBotanyRecipeTypes.init();
			ExtraBotanyEntityType.init();
			ExtraBotanyMemoryType.init();
			ExtraBotanyBrews.init();
		});
		ExtrabotanyCriteriaTriggers.init();

		EXTRABOTANY.creativeTab(() -> CreativeModeTab.builder()
				.title(Component.translatable("itemGroup.extrabotany").withStyle(style -> style.withColor(ChatFormatting.WHITE)))
				.hideTitle()
				.icon(() -> new ItemStack(ExtraBotanyItems.zadkiel))
				.backgroundSuffix("extrabotany.png")
				.build());
		EXTRABOTANY.attach(modBus);
	}

	private void registerEvents() {
		IEventBus bus = MinecraftForge.EVENT_BUS;
		bus.addGenericListener(ItemStack.class, this::attachItemCaps);
		bus.addListener((TickEvent.LevelTickEvent event) -> WindImpl.EventHandler.onLevelTick(event.level));
		RewardBagManager.registerListener();
	}

	private void attachItemCaps(AttachCapabilitiesEvent<ItemStack> e) {
		var stack = e.getObject();

		var makeManaItem = MANA_ITEM.get().get(stack.getItem());
		if (makeManaItem != null) {
			e.addCapability(EXTRABOTANY.id("mana_item"),
					CapabilityUtil.makeProvider(BotaniaForgeCapabilities.MANA_ITEM, makeManaItem.apply(stack)));
		}

		var makeNatureEnergyItem = NATURE_ENERGY_ITEM.get().get(stack.getItem());
		if (makeNatureEnergyItem != null) {
			e.addCapability(EXTRABOTANY.id("nature_energy_item"),
					CapabilityUtil.makeProvider(ExtrabotanyForgeCapabilities.NATURE_ENERGY_ITEM, makeNatureEnergyItem.apply(stack)));
		}

		var makeRelic = RELIC.get().get(stack.getItem());
		if (makeRelic != null) {
			e.addCapability(EXTRABOTANY.id("relic"),
					CapabilityUtil.makeProvider(BotaniaForgeCapabilities.RELIC, makeRelic.apply(stack)));
		}
	}

	private static final Supplier<Map<Item, Function<ItemStack, NatureEnergyItem>>> NATURE_ENERGY_ITEM = Suppliers.memoize(() -> Map.of(
			ExtraBotanyItems.natureOrb, NatureOrbItem.NatureEnergyImpl::new
	));

	private static final Supplier<Map<Item, Function<ItemStack, ManaItem>>> MANA_ITEM = Suppliers.memoize(() -> Map.of(
			ExtraBotanyItems.manaRingMaster, MasterBandOfManaItem.ExtendManaItemImpl::new
	));

	private static final Supplier<Map<Item, Function<ItemStack, Relic>>> RELIC = Suppliers.memoize(() -> Map.of(
			ExtraBotanyItems.manaRingMaster, MasterBandOfManaItem::makeRelic,
			ExtraBotanyItems.camera, CameraItem::makeRelic,
			ExtraBotanyItems.failnaught, FailnaughtItem::makeRelic,
			ExtraBotanyItems.excalibur, ExcaliburItem::makeRelic,
			ExtraBotanyItems.coreOfTheVoid, CoreOfTheVoidItem::makeRelic,
			ExtraBotanyItems.pandorasBox, PandorasBoxItem::makeRelic,
			ExtraBotanyItems.infiniteWine, InfiniteWineItem::makeRelic,
			ExtraBotanyItems.voidArchives, VoidArchivesItem::makeRelic,
			ExtraBotanyItems.rheinHammer, RheinHammerItem::makeRelic,
			ExtraBotanyItems.achillesShield, AchillesShieldItem::makeRelic
	));
}
