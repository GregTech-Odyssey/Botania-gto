package vazkii.botania.common.block;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import vazkii.botania.api.block.WandHUD;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntities;
import vazkii.botania.common.block.flower.functional.*;
import vazkii.botania.common.block.flower.generating.*;
import vazkii.botania.common.brew.BotaniaMobEffects;
import vazkii.botania.common.brew.ExtraBotanyMobEffects;
import vazkii.botania.common.item.ExtraBotanyItems;
import vazkii.botania.common.registry.FlowerEntry;
import vazkii.botania.common.registry.FlowerSpec;
import vazkii.botania.extrabotany.common.lib.LibBlockNames;

import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public class ExtrabotanyFlowerBlocks {
	public static final FlowerEntry<TradeOrchidBlockEntity> TRADE_ORCHID_ENTRY = EXTRABOTANY.flower(LibBlockNames.TRADE_ORCHID,
			FlowerSpec.functional(TradeOrchidBlockEntity::new).stew(MobEffects.HERO_OF_THE_VILLAGE, 5 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<WoodieniaBlockEntity> WOODIENIA_ENTRY = EXTRABOTANY.flower(LibBlockNames.WOODIENIA,
			FlowerSpec.functional(WoodieniaBlockEntity::new).stew(MobEffects.HUNGER, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<ReikarlilyBlockEntity> REIKARLILY_ENTRY = EXTRABOTANY.flower(LibBlockNames.REIKARLILY,
			FlowerSpec.generating(ReikarlilyBlockEntity::new).stew(MobEffects.FIRE_RESISTANCE, 30 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<BellflowerBlockEntity> BELLFLOWER_ENTRY = EXTRABOTANY.flower(LibBlockNames.BELLFLOWER,
			FlowerSpec.generating(BellflowerBlockEntity::new).stew(MobEffects.MOVEMENT_SPEED, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<AnnoyingFlowerBlockEntity> ANNOYINGFLOWER_ENTRY = EXTRABOTANY.flower(LibBlockNames.ANNOYINGFLOWER,
			FlowerSpec.functional(AnnoyingFlowerBlockEntity::new).stew(MobEffects.LUCK, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<StonesiaBlockEntity> STONESIA_ENTRY = EXTRABOTANY.flower(LibBlockNames.STONESIA,
			FlowerSpec.generating(StonesiaBlockEntity::new).stew(MobEffects.DIG_SPEED, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<EdelweissBlockEntity> EDELWEISS_ENTRY = EXTRABOTANY.flower(LibBlockNames.EDELWEISS,
			FlowerSpec.generating(EdelweissBlockEntity::new).stew(ExtraBotanyMobEffects.WARM, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<ResoncundBlockEntity> RESONCUND_ENTRY = EXTRABOTANY.flower(LibBlockNames.RESONCUND,
			FlowerSpec.generating(ResoncundBlockEntity::new).stew(MobEffects.MOVEMENT_SPEED, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<SunshineLilyBlockEntity> SUNSHINE_LILY_ENTRY = EXTRABOTANY.flower(LibBlockNames.SUNSHINE_LILY,
			FlowerSpec.generating(SunshineLilyBlockEntity::new).stew(MobEffects.GLOWING, 10 * 20).potted(15).itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<MoonlightLilyBlockEntity> MOONLIGHT_LILY_ENTRY = EXTRABOTANY.flower(LibBlockNames.MOONLIGHT_LILY,
			FlowerSpec.generating(MoonlightLilyBlockEntity::new).stew(MobEffects.BAD_OMEN, 10 * 60).potted(8).itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<SerenitianBlockEntity> SERENITIAN_ENTRY = EXTRABOTANY.flower(LibBlockNames.SERENITIAN,
			FlowerSpec.functional(SerenitianBlockEntity::new).stew(ExtraBotanyMobEffects.IMMOBILIZE, 10 * 10).potted().rarity(Rarity.EPIC).itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<TwinstarBlockEntity> TWINSTAR_ENTRY = EXTRABOTANY.flower(LibBlockNames.TWINSTAR,
			FlowerSpec.generating(TwinstarBlockEntity::new).stew(MobEffects.LUCK, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<OmnivioletBlockEntity> OMNIVIOLET_ENTRY = EXTRABOTANY.flower(LibBlockNames.OMNIVIOLET,
			FlowerSpec.generating(OmnivioletBlockEntity::new).stew(MobEffects.NIGHT_VISION, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<TinkleBlockEntity> TINKLE_ENTRY = EXTRABOTANY.flower(LibBlockNames.TINKLE,
			FlowerSpec.generating(TinkleBlockEntity::new).stew(MobEffects.JUMP, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<BloodEnchantressBlockEntity> BLOOD_ENCHANTRESS_ENTRY = EXTRABOTANY.flower(LibBlockNames.BLOOD_ENCHANTRESS,
			FlowerSpec.generating(BloodEnchantressBlockEntity::new).stew(BotaniaMobEffects.bloodthrst, 10 * 60).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<MirrowtuniaBlockEntity> MIRROWTUNIA_ENTRY = EXTRABOTANY.flower(LibBlockNames.MIRROWTUNIA,
			FlowerSpec.functional(MirrowtuniaBlockEntity::new).stew(ExtraBotanyMobEffects.THIRROR, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<NecrofleurBlockEntity> NECROFLEUR_ENTRY = EXTRABOTANY.flower(LibBlockNames.NECROFLEUR,
			FlowerSpec.functional(NecrofleurBlockEntity::new).stew(ExtraBotanyMobEffects.HEAL_REVERSE, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<NecrofleurBlockEntity.Mini> NECROFLEUR_CHIBI_ENTRY = EXTRABOTANY.flower(LibBlockNames.NECROFLEUR.getPath() + "_chibi",
			FlowerSpec.functional(NecrofleurBlockEntity.Mini::new).stew(ExtraBotanyMobEffects.HEAL_REVERSE, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<ManalinkBlockEntity> MANALINK_ENTRY = EXTRABOTANY.flower(LibBlockNames.MANALINK,
			FlowerSpec.misc(ManalinkBlockEntity::new).stew(MobEffects.INVISIBILITY, 10 * 20).potted().itemProps(ExtraBotanyItems::defaultBuilder));
	public static final FlowerEntry<EnchanterBlockEntity> ENCHANTER_ENTRY = EXTRABOTANY.flower(LibBlockNames.ENCHANTER,
			FlowerSpec.misc(EnchanterBlockEntity::new).stew(MobEffects.HEAL, 0).potted().itemProps(ExtraBotanyItems::defaultBuilder));

	public static final Block tradeOrchid = TRADE_ORCHID_ENTRY.block();
	public static final Block tradeOrchidFloating = TRADE_ORCHID_ENTRY.floating();
	public static final Block tradeOrchidPotted = TRADE_ORCHID_ENTRY.potted();
	public static final Block woodienia = WOODIENIA_ENTRY.block();
	public static final Block woodieniaFloating = WOODIENIA_ENTRY.floating();
	public static final Block woodieniaPotted = WOODIENIA_ENTRY.potted();
	public static final Block reikarlily = REIKARLILY_ENTRY.block();
	public static final Block reikarlilyFloating = REIKARLILY_ENTRY.floating();
	public static final Block reikarlilyPotted = REIKARLILY_ENTRY.potted();
	public static final Block bellflower = BELLFLOWER_ENTRY.block();
	public static final Block bellflowerFloating = BELLFLOWER_ENTRY.floating();
	public static final Block bellflowerPotted = BELLFLOWER_ENTRY.potted();
	public static final Block annoyingflower = ANNOYINGFLOWER_ENTRY.block();
	public static final Block annoyingflowerFloating = ANNOYINGFLOWER_ENTRY.floating();
	public static final Block annoyingflowerPotted = ANNOYINGFLOWER_ENTRY.potted();
	public static final Block stonesia = STONESIA_ENTRY.block();
	public static final Block stonesiaFloating = STONESIA_ENTRY.floating();
	public static final Block stonesiaPotted = STONESIA_ENTRY.potted();
	public static final Block edelweiss = EDELWEISS_ENTRY.block();
	public static final Block edelweissFloating = EDELWEISS_ENTRY.floating();
	public static final Block edelweissPotted = EDELWEISS_ENTRY.potted();
	public static final Block resoncund = RESONCUND_ENTRY.block();
	public static final Block resoncundFloating = RESONCUND_ENTRY.floating();
	public static final Block resoncundPotted = RESONCUND_ENTRY.potted();
	public static final Block sunshineLily = SUNSHINE_LILY_ENTRY.block();
	public static final Block sunshineLilyFloating = SUNSHINE_LILY_ENTRY.floating();
	public static final Block sunshineLilyPotted = SUNSHINE_LILY_ENTRY.potted();
	public static final Block moonlightLily = MOONLIGHT_LILY_ENTRY.block();
	public static final Block moonlightLilyFloating = MOONLIGHT_LILY_ENTRY.floating();
	public static final Block moonlightLilyPotted = MOONLIGHT_LILY_ENTRY.potted();
	public static final Block serenitian = SERENITIAN_ENTRY.block();
	public static final Block serenitianFloating = SERENITIAN_ENTRY.floating();
	public static final Block serenitianPotted = SERENITIAN_ENTRY.potted();
	public static final Block twinstar = TWINSTAR_ENTRY.block();
	public static final Block twinstarFloating = TWINSTAR_ENTRY.floating();
	public static final Block twinstarPotted = TWINSTAR_ENTRY.potted();
	public static final Block omniviolet = OMNIVIOLET_ENTRY.block();
	public static final Block omnivioletFloating = OMNIVIOLET_ENTRY.floating();
	public static final Block omnivioletPotted = OMNIVIOLET_ENTRY.potted();
	public static final Block tinkle = TINKLE_ENTRY.block();
	public static final Block tinkleFloating = TINKLE_ENTRY.floating();
	public static final Block tinklePotted = TINKLE_ENTRY.potted();
	public static final Block bloodEnchantress = BLOOD_ENCHANTRESS_ENTRY.block();
	public static final Block bloodEnchantressFloating = BLOOD_ENCHANTRESS_ENTRY.floating();
	public static final Block bloodEnchantressPotted = BLOOD_ENCHANTRESS_ENTRY.potted();
	public static final Block mirrowtunia = MIRROWTUNIA_ENTRY.block();
	public static final Block mirrowtuniaFloating = MIRROWTUNIA_ENTRY.floating();
	public static final Block mirrowtuniaPotted = MIRROWTUNIA_ENTRY.potted();
	public static final Block necrofleur = NECROFLEUR_ENTRY.block();
	public static final Block necrofleurChibi = NECROFLEUR_CHIBI_ENTRY.block();
	public static final Block necrofleurFloating = NECROFLEUR_ENTRY.floating();
	public static final Block necrofleurChibiFloating = NECROFLEUR_CHIBI_ENTRY.floating();
	public static final Block necrofleurPotted = NECROFLEUR_ENTRY.potted();
	public static final Block necrofleurChibiPotted = NECROFLEUR_CHIBI_ENTRY.potted();
	public static final Block manalink = MANALINK_ENTRY.block();
	public static final Block manalinkFloating = MANALINK_ENTRY.floating();
	public static final Block manalinkPotted = MANALINK_ENTRY.potted();
	public static final Block enchanter = ENCHANTER_ENTRY.block();
	public static final Block enchanterFloating = ENCHANTER_ENTRY.floating();
	public static final Block enchanterPotted = ENCHANTER_ENTRY.potted();

	public static final BlockEntityType<TradeOrchidBlockEntity> TRADE_ORCHID = TRADE_ORCHID_ENTRY.blockEntityType();
	public static final BlockEntityType<WoodieniaBlockEntity> WOODIENIA = WOODIENIA_ENTRY.blockEntityType();
	public static final BlockEntityType<ReikarlilyBlockEntity> REIKARLILY = REIKARLILY_ENTRY.blockEntityType();
	public static final BlockEntityType<BellflowerBlockEntity> BELLFLOWER = BELLFLOWER_ENTRY.blockEntityType();
	public static final BlockEntityType<AnnoyingFlowerBlockEntity> ANNOYINGFLOWER = ANNOYINGFLOWER_ENTRY.blockEntityType();
	public static final BlockEntityType<StonesiaBlockEntity> STONESIA = STONESIA_ENTRY.blockEntityType();
	public static final BlockEntityType<EdelweissBlockEntity> EDELWEISS = EDELWEISS_ENTRY.blockEntityType();
	public static final BlockEntityType<ResoncundBlockEntity> RESONCUND = RESONCUND_ENTRY.blockEntityType();
	public static final BlockEntityType<SunshineLilyBlockEntity> SUNSHINE_LILY = SUNSHINE_LILY_ENTRY.blockEntityType();
	public static final BlockEntityType<MoonlightLilyBlockEntity> MOONLIGHT_LILY = MOONLIGHT_LILY_ENTRY.blockEntityType();
	public static final BlockEntityType<SerenitianBlockEntity> SERENITIAN = SERENITIAN_ENTRY.blockEntityType();
	public static final BlockEntityType<TwinstarBlockEntity> TWINSTAR = TWINSTAR_ENTRY.blockEntityType();
	public static final BlockEntityType<OmnivioletBlockEntity> OMNIVIOLET = OMNIVIOLET_ENTRY.blockEntityType();
	public static final BlockEntityType<TinkleBlockEntity> TINKLE = TINKLE_ENTRY.blockEntityType();
	public static final BlockEntityType<BloodEnchantressBlockEntity> BLOOD_ENCHANTRESS = BLOOD_ENCHANTRESS_ENTRY.blockEntityType();
	public static final BlockEntityType<MirrowtuniaBlockEntity> MIRROWTUNIA = MIRROWTUNIA_ENTRY.blockEntityType();
	public static final BlockEntityType<NecrofleurBlockEntity> NECROFLEUR = NECROFLEUR_ENTRY.blockEntityType();
	public static final BlockEntityType<NecrofleurBlockEntity.Mini> NECROFLEUR_CHIBI = NECROFLEUR_CHIBI_ENTRY.blockEntityType();
	public static final BlockEntityType<ManalinkBlockEntity> MANALINK = MANALINK_ENTRY.blockEntityType();
	public static final BlockEntityType<EnchanterBlockEntity> ENCHANTER = ENCHANTER_ENTRY.blockEntityType();

	public static void registerCustomWandHudCaps(BotaniaBlockEntities.BECapConsumer<WandHUD> consumer) {
		consumer.accept(be -> new BellflowerBlockEntity.WandHud((BellflowerBlockEntity) be), BELLFLOWER);
		consumer.accept(be -> new AnnoyingFlowerBlockEntity.WandHud((AnnoyingFlowerBlockEntity) be), ANNOYINGFLOWER);
		consumer.accept(be -> new ManalinkBlockEntity.WandHUD((ManalinkBlockEntity) be), MANALINK);
		consumer.accept(be -> new EnchanterBlockEntity.WandHUD((EnchanterBlockEntity) be), ENCHANTER);
	}

	public static void init() {}
}
