package vazkii.botania.common.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;

import vazkii.botania.mythicbotany.infuser.InfuserRecipe;
import vazkii.botania.mythicbotany.rune.RuneRitualRecipe;

import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

public class MythicBotanyRecipeTypes {
	public static final ResourceLocation INFUSER_ID = MYTHICBOTANY.id("infuser");
	public static final ResourceLocation RUNE_RITUAL_ID = MYTHICBOTANY.id("rune_ritual");

	public static final RecipeType<InfuserRecipe> infuser = MYTHICBOTANY.recipeType("infuser");
	public static final RecipeType<RuneRitualRecipe> runeRitual = MYTHICBOTANY.recipeType("rune_ritual");

	static {
		MYTHICBOTANY.recipeSerializer("infuser", InfuserRecipe.Serializer.INSTANCE);
		MYTHICBOTANY.recipeSerializer("rune_ritual", RuneRitualRecipe.Serializer.INSTANCE);
	}

	public static void init() {}
}
