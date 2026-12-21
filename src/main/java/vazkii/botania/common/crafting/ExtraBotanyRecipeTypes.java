package vazkii.botania.common.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import vazkii.botania.extrabotany.api.recipe.EdelweissRecipe;
import vazkii.botania.extrabotany.api.recipe.OmnivioletRecipe;
import vazkii.botania.extrabotany.api.recipe.PedestalRecipe;
import vazkii.botania.extrabotany.api.recipe.StonesiaRecipe;
import vazkii.botania.extrabotany.common.crafting.EdelweissRecipes;
import vazkii.botania.extrabotany.common.crafting.OmniVioletsRecipe;
import vazkii.botania.extrabotany.common.crafting.PedestalsRecipe;
import vazkii.botania.extrabotany.common.crafting.StonesiasRecipe;
import vazkii.botania.mixin.RecipeManagerAccessor;

import java.util.Map;

import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public class ExtraBotanyRecipeTypes {
	public static final RecipeType<PedestalRecipe> PEDESTAL_SMASH_TYPE = EXTRABOTANY.recipeType(PedestalsRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<PedestalsRecipe> PEDESTAL_SMASH_SERIALIZER = EXTRABOTANY.recipeSerializer(PedestalsRecipe.TYPE_ID.getPath(), new PedestalsRecipe.Serializer());
	public static final RecipeType<StonesiaRecipe> STONESIA_RECIPE_TYPE = EXTRABOTANY.recipeType(StonesiaRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<StonesiasRecipe> STONESIA_SERIALIZER = EXTRABOTANY.recipeSerializer(StonesiaRecipe.TYPE_ID.getPath(), new StonesiasRecipe.Serializer());
	public static final RecipeType<EdelweissRecipe> EDELWEISS_RECIPE_TYPE = EXTRABOTANY.recipeType(EdelweissRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<EdelweissRecipes> EDELWEISS_SERIALIZER = EXTRABOTANY.recipeSerializer(EdelweissRecipe.TYPE_ID.getPath(), new EdelweissRecipes.Serializer());
	public static final RecipeType<OmnivioletRecipe> OMNIVIOLET_RECIPE_TYPE = EXTRABOTANY.recipeType(OmnivioletRecipe.TYPE_ID.getPath());
	public static final RecipeSerializer<OmniVioletsRecipe> OMNIVIOLET_SERIALIZER = EXTRABOTANY.recipeSerializer(OmnivioletRecipe.TYPE_ID.getPath(), new OmniVioletsRecipe.Serializer());

	public static <C extends Container, T extends Recipe<C>> Map<ResourceLocation, T> getRecipes(Level world, RecipeType<T> type) {
		return ((RecipeManagerAccessor) world.getRecipeManager()).botania_getAll(type);
	}

	public static void init() {}
}
