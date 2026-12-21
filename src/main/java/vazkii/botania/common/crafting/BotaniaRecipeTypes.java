/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import vazkii.botania.api.recipe.*;
import vazkii.botania.common.crafting.recipe.HeadRecipe;
import vazkii.botania.common.crafting.recipe.NoOpRecipeSerializer;
import vazkii.botania.common.crafting.recipe.StateCopyingPureDaisyRecipe;
import vazkii.botania.mixin.RecipeManagerAccessor;

import java.util.Map;

import static vazkii.botania.common.registry.BotaniaRegistrars.BOTANIA;

public class BotaniaRecipeTypes {
	public static final RecipeType<vazkii.botania.api.recipe.ManaInfusionRecipe> MANA_INFUSION_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.ManaInfusionRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<ManaInfusionRecipe> MANA_INFUSION_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.ManaInfusionRecipe.TYPE_ID.getPath(), new ManaInfusionRecipe.Serializer());

	public static final RecipeType<vazkii.botania.api.recipe.ElvenTradeRecipe> ELVEN_TRADE_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.ElvenTradeRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<ElvenTradeRecipe> ELVEN_TRADE_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.ElvenTradeRecipe.TYPE_ID.getPath(), new ElvenTradeRecipe.Serializer());
	public static final RecipeSerializer<LexiconElvenTradeRecipe> LEXICON_ELVEN_TRADE_SERIALIZER = BOTANIA.recipeSerializer("elven_trade_lexicon", new NoOpRecipeSerializer<>(LexiconElvenTradeRecipe::new));

	public static final RecipeType<vazkii.botania.api.recipe.PureDaisyRecipe> PURE_DAISY_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.PureDaisyRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<PureDaisyRecipe> PURE_DAISY_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.PureDaisyRecipe.TYPE_ID.getPath(), new PureDaisyRecipe.Serializer());
	public static final RecipeSerializer<StateCopyingPureDaisyRecipe> COPYING_PURE_DAISY_SERIALIZER = BOTANIA.recipeSerializer("state_copying_pure_daisy", new StateCopyingPureDaisyRecipe.Serializer());

	public static final RecipeType<vazkii.botania.api.recipe.BotanicalBreweryRecipe> BREW_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.BotanicalBreweryRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<BotanicalBreweryRecipe> BREW_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.BotanicalBreweryRecipe.TYPE_ID.getPath(), new BotanicalBreweryRecipe.Serializer());

	public static final RecipeType<PetalApothecaryRecipe> PETAL_TYPE = BOTANIA.recipeType(PetalApothecaryRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<PetalsRecipe> PETAL_SERIALIZER = BOTANIA.recipeSerializer(PetalApothecaryRecipe.TYPE_ID.getPath(), new PetalsRecipe.Serializer());

	public static final RecipeType<vazkii.botania.api.recipe.RunicAltarRecipe> RUNE_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.RunicAltarRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<RunicAltarRecipe> RUNE_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.RunicAltarRecipe.TYPE_ID.getPath(), new RunicAltarRecipe.Serializer());
	public static final RecipeSerializer<HeadRecipe> RUNE_HEAD_SERIALIZER = BOTANIA.recipeSerializer("runic_altar_head", new HeadRecipe.Serializer());

	public static final RecipeType<TerrestrialAgglomerationRecipe> TERRA_PLATE_TYPE = BOTANIA.recipeType(TerrestrialAgglomerationRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<RecipeTerraPlate> TERRA_PLATE_SERIALIZER = BOTANIA.recipeSerializer(TerrestrialAgglomerationRecipe.TYPE_ID.getPath(), new RecipeTerraPlate.Serializer());

	public static final RecipeType<OrechidRecipe> ORECHID_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.OrechidRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<OrechidRecipe> ORECHID_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.OrechidRecipe.TYPE_ID.getPath(), new OrechidRecipe.Serializer());

	public static final RecipeType<OrechidIgnemRecipe> ORECHID_IGNEM_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.OrechidRecipe.IGNEM_TYPE_ID.getPath());
	public static final RecipeSerializer<OrechidIgnemRecipe> ORECHID_IGNEM_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.OrechidRecipe.IGNEM_TYPE_ID.getPath(), new OrechidIgnemRecipe.Serializer());

	public static final RecipeType<MarimorphosisRecipe> MARIMORPHOSIS_TYPE = BOTANIA.recipeType(vazkii.botania.api.recipe.OrechidRecipe.MARIMORPHOSIS_TYPE_ID.getPath());
	public static final RecipeSerializer<MarimorphosisRecipe> MARIMORPHOSIS_SERIALIZER = BOTANIA.recipeSerializer(vazkii.botania.api.recipe.OrechidRecipe.MARIMORPHOSIS_TYPE_ID.getPath(), new MarimorphosisRecipe.Serializer());

	public static void init() {}

	public static <C extends Container, T extends Recipe<C>> Map<ResourceLocation, T> getRecipes(Level world, RecipeType<T> type) {
		return ((RecipeManagerAccessor) world.getRecipeManager()).botania_getAll(type);
	}
}
