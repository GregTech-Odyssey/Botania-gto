/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import static vazkii.botania.common.lib.ResourceLocationHelper.prefix;
import static vazkii.botania.common.registry.BotaniaRegistrars.BOTANIA;

public class BotaniaFeatures {
	public static final ResourceKey<PlacedFeature> MYSTICAL_FLOWERS_PLACED_FEATURE =
			ResourceKey.create(Registries.PLACED_FEATURE, prefix("mystical_flowers"));
	public static final ResourceKey<PlacedFeature> MYSTICAL_MUSHROOMS_PLACED_FEATURE =
			ResourceKey.create(Registries.PLACED_FEATURE, prefix("mystical_mushrooms"));
	public static final Feature<MysticalFlowerConfig> MYSTICAL_FLOWER =
			BOTANIA.feature("mystical_flower", new MysticalFlowerFeature(MysticalFlowerConfig.CODEC));

	public static void init() {}

}
