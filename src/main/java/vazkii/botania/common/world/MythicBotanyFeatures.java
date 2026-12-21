package vazkii.botania.common.world;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import vazkii.botania.mythicbotany.alfheim.worldgen.feature.AbandonedApothecaryConfiguration;
import vazkii.botania.mythicbotany.alfheim.worldgen.feature.AbandonedApothecaryFeature;
import vazkii.botania.mythicbotany.alfheim.worldgen.feature.ManaCrystalFeature;
import vazkii.botania.mythicbotany.alfheim.worldgen.feature.MotifFlowerFeature;
import vazkii.botania.mythicbotany.alfheim.worldgen.feature.WheatFeature;

import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

public class MythicBotanyFeatures {
	public static final Feature<AbandonedApothecaryConfiguration> abandonedApothecaries = MYTHICBOTANY.feature("abandoned_apothecaries", new AbandonedApothecaryFeature());
	public static final Feature<NoneFeatureConfiguration> manaCrystals = MYTHICBOTANY.feature("mana_crystals", new ManaCrystalFeature());
	public static final Feature<NoneFeatureConfiguration> motifFlowers = MYTHICBOTANY.feature("motif_flowers", new MotifFlowerFeature());
	public static final Feature<NoneFeatureConfiguration> wheatFields = MYTHICBOTANY.feature("wheat_fields", new WheatFeature());

	public static void init() {}
}
