package vazkii.botania.mythicbotany.rune;

import com.google.common.collect.ImmutableMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.apache.commons.lang3.tuple.Pair;

import vazkii.botania.client.fx.SparkleParticleData;
import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.common.crafting.MythicBotanyRecipeTypes;
import vazkii.botania.common.item.BotaniaItems;
import vazkii.botania.common.item.MythicBotanyItems;

import javax.annotation.Nullable;

import java.util.Map;

public final class RuneRitualMatcher {

	private static final Map<Item, Integer> RUNE_COLORS = ImmutableMap.<Item, Integer>builder()
			.put(BotaniaItems.runeAir, 0x68B0EA)
			.put(BotaniaItems.runeSpring, 0xFF919F)
			.put(BotaniaItems.runeSummer, 0x00DDED)
			.put(BotaniaItems.runeAutumn, 0xE5C200)
			.put(BotaniaItems.runeWinter, 0xE0DBD5)
			.put(BotaniaItems.runeLust, 0xF346D1)
			.put(BotaniaItems.runeGluttony, 0x6E6E6E)
			.put(BotaniaItems.runeGreed, 0x009431)
			.put(BotaniaItems.runeSloth, 0xBB9661)
			.put(BotaniaItems.runeWrath, 0xFF2424)
			.put(BotaniaItems.runeEnvy, 0xC858E6)
			.put(BotaniaItems.runePride, 0x2C3237)
			.put(MythicBotanyItems.asgardRune, 0xE1C500)
			.put(MythicBotanyItems.vanaheimRune, 0x5FC748)
			.put(MythicBotanyItems.alfheimRune, 0xFF76F7)
			.put(MythicBotanyItems.midgardRune, 0x19B13B)
			.put(MythicBotanyItems.joetunheimRune, 0xB16719)
			.put(MythicBotanyItems.muspelheimRune, 0xBF0000)
			.put(MythicBotanyItems.niflheimRune, 0x00B1BF)
			.put(MythicBotanyItems.nidavellirRune, 0x6F6F6F)
			.put(MythicBotanyItems.helheimRune, 0x780000)
			.build();

	private RuneRitualMatcher() {}

	@Nullable
	public static Pair<RuneRitualRecipe, Integer> findRecipe(Level level, BlockPos centerPos, ItemStack centerStack) {
		for (RuneRitualRecipe recipe : level.getRecipeManager().getAllRecipesFor(MythicBotanyRecipeTypes.runeRitual)) {
			if (!recipe.getCenterRune().test(centerStack)) {
				continue;
			}
			for (int i = 0; i < 8; i++) {
				if (runePatternMatches(level, centerPos, recipe, i)) {
					return Pair.of(recipe, i);
				}
			}
		}
		return null;
	}

	public static boolean runePatternMatches(Level level, BlockPos centerPos, RuneRitualRecipe recipe, int idx) {
		for (RuneRitualRecipe.RunePosition rune : recipe.getRunes()) {
			BlockPos runePos = centerPos.offset(rune.getX(idx), 0, rune.getZ(idx));
			BlockState state = level.getBlockState(runePos);
			if (state.getBlock() != MythicBotanyBlocks.runeHolder) {
				return false;
			}
			if (!(level.getBlockEntity(runePos) instanceof TileRuneHolder tile)) {
				return false;
			}
			if (!rune.getRune().test(tile.getInventory().getStackInSlot(0))) {
				return false;
			}
		}
		return true;
	}

	public static boolean recipeValid(Level level, BlockPos centerPos, ItemStack centerStack, RuneRitualRecipe recipe, int transformId) {
		if (!recipe.getCenterRune().test(centerStack)) {
			return false;
		}
		int idx = (transformId < 0 || transformId >= 8) ? 0 : transformId;
		return runePatternMatches(level, centerPos, recipe, idx);
	}

	public static void updateRuneHolders(Level level, BlockPos centerPos, TileCentralRuneHolder center, RuneRitualRecipe recipe, int transformId, double progress, boolean sync) {
		int idx = (transformId < 0 || transformId >= 8) ? 0 : transformId;
		center.setTarget(centerPos, 0, sync);
		for (RuneRitualRecipe.RunePosition rune : recipe.getRunes()) {
			BlockPos runePos = centerPos.offset(rune.getX(idx), 0, rune.getZ(idx));
			BlockState state = level.getBlockState(runePos);
			if (state.getBlock() == MythicBotanyBlocks.runeHolder && level.getBlockEntity(runePos) instanceof TileRuneHolder tile) {
				tile.setTarget(progress == 0 ? null : centerPos, progress, sync);
			}
		}
	}

	public static ParticleOptions particleFor(Item rune) {
		if (rune == MythicBotanyItems.fimbultyrTablet) {
			return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GOLD_BLOCK));
		} else if (rune == BotaniaItems.runeMana) {
			return WispParticleData.wisp(0.2f, 0, 0, 1, 0.3f);
		} else if (rune == BotaniaItems.runeFire) {
			return ParticleTypes.FLAME;
		} else if (rune == BotaniaItems.runeAir) {
			return ParticleTypes.CLOUD;
		} else if (rune == BotaniaItems.runeEarth) {
			return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.DIRT));
		} else if (rune == BotaniaItems.runeWater) {
			return ParticleTypes.DOLPHIN;
		} else {
			int color = RUNE_COLORS.getOrDefault(rune, 0xFFFFFF);
			float r = ((color >> 16) & 0xFF) / 255f;
			float g = ((color >> 8) & 0xFF) / 255f;
			float b = (color & 0xFF) / 255f;
			return SparkleParticleData.sparkle(2, r, g, b, 6);
		}
	}
}
