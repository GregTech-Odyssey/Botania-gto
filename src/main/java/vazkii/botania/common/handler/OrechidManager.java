/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.handler;

import com.google.common.collect.ImmutableList;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.recipe.OrechidRecipe;
import vazkii.botania.xplat.XplatAbstractions;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import static vazkii.botania.common.lib.ResourceLocationHelper.prefix;

public class OrechidManager implements ResourceManagerReloadListener {
	private static final Map<RecipeType<? extends OrechidRecipe>, Map<BlockState, List<? extends OrechidRecipe>>> BY_TYPE = new IdentityHashMap<>();
	private static final Map<RecipeType<? extends OrechidRecipe>, Object2IntOpenHashMap<BlockState>> TOTAL_WEIGHTS_WITHOUT_POSITION = new IdentityHashMap<>();
	private static final Map<RecipeType<? extends OrechidRecipe>, TypeIndex> INDEX_BY_TYPE = new IdentityHashMap<>();

	public static void registerListener() {
		XplatAbstractions.INSTANCE.registerReloadListener(PackType.SERVER_DATA, prefix("orechid"), new OrechidManager());
	}

	@Override
	public void onResourceManagerReload(@NotNull ResourceManager manager) {
		BY_TYPE.clear();
		TOTAL_WEIGHTS_WITHOUT_POSITION.clear();
		INDEX_BY_TYPE.clear();
	}

	public static Predicate<BlockState> getReplacePredicate(RecipeManager manager, RecipeType<? extends OrechidRecipe> type) {
		return getTypeIndex(manager, type).predicate;
	}

	@Nullable
	public static OrechidRecipe pickRecipe(Level level, RecipeType<? extends OrechidRecipe> type, BlockState state, BlockPos pos) {
		CompiledPool pool = getTypeIndex(level.getRecipeManager(), type).poolFor(state);
		return pool.pick(level, pos);
	}

	private static TypeIndex getTypeIndex(RecipeManager manager, RecipeType<? extends OrechidRecipe> type) {
		TypeIndex index = INDEX_BY_TYPE.get(type);
		if (index == null || index.manager != manager) {
			index = new TypeIndex(manager, type);
			INDEX_BY_TYPE.put(type, index);
		}
		return index;
	}

	private static final class TypeIndex {
		final RecipeManager manager;
		final RecipeType<? extends OrechidRecipe> type;
		final IdentityHashMap<BlockState, CompiledPool> pools = new IdentityHashMap<>();
		final Predicate<BlockState> predicate = state -> poolFor(state) != CompiledPool.EMPTY;

		TypeIndex(RecipeManager manager, RecipeType<? extends OrechidRecipe> type) {
			this.manager = manager;
			this.type = type;
		}

		CompiledPool poolFor(BlockState state) {
			CompiledPool pool = pools.get(state);
			if (pool != null) {
				return pool;
			}
			Collection<? extends OrechidRecipe> matched = getMatchingRecipes(manager, type, state);
			pool = compile(matched);
			pools.put(state, pool);
			return pool;
		}

		private static CompiledPool compile(Collection<? extends OrechidRecipe> matched) {
			if (matched.isEmpty()) {
				return CompiledPool.EMPTY;
			}
			boolean positionDependent = false;
			int count = 0;
			for (OrechidRecipe recipe : matched) {
				Class<?> cls = recipe.getClass();
				if (cls != vazkii.botania.common.crafting.OrechidRecipe.class
						&& cls != vazkii.botania.common.crafting.OrechidIgnemRecipe.class) {
					positionDependent = true;
				}
				if (positionDependent || recipe.getWeight() > 0) {
					count++;
				}
			}
			if (positionDependent) {
				OrechidRecipe[] arr = matched.toArray(new OrechidRecipe[0]);
				return new CompiledPool(arr, null, 0, true);
			}
			if (count == 0) {
				return CompiledPool.EMPTY;
			}
			OrechidRecipe[] arr = new OrechidRecipe[count];
			int[] prefix = new int[count];
			int idx = 0;
			int sum = 0;
			for (OrechidRecipe recipe : matched) {
				int w = recipe.getWeight();
				if (w > 0) {
					sum += w;
					arr[idx] = recipe;
					prefix[idx] = sum;
					idx++;
				}
			}
			return new CompiledPool(arr, prefix, sum, false);
		}
	}

	private static final class CompiledPool {
		static final CompiledPool EMPTY = new CompiledPool(new OrechidRecipe[0], null, 0, false);

		final OrechidRecipe[] recipes;
		final int @Nullable [] prefixWeights;
		final int totalWeight;
		final boolean positionDependent;

		CompiledPool(OrechidRecipe[] recipes, int @Nullable [] prefixWeights, int totalWeight, boolean positionDependent) {
			this.recipes = recipes;
			this.prefixWeights = prefixWeights;
			this.totalWeight = totalWeight;
			this.positionDependent = positionDependent;
		}

		@Nullable
		OrechidRecipe pick(Level level, BlockPos pos) {
			if (recipes.length == 0) {
				return null;
			}
			if (!positionDependent) {
				int target = level.random.nextInt(totalWeight) + 1;
				int idx = Arrays.binarySearch(prefixWeights, target);
				return recipes[idx >= 0 ? idx : -idx - 1];
			}
			int total = 0;
			for (OrechidRecipe recipe : recipes) {
				int w = recipe.getWeight(level, pos);
				if (w > 0) {
					total += w;
				}
			}
			if (total <= 0) {
				return null;
			}
			int roll = level.random.nextInt(total);
			for (OrechidRecipe recipe : recipes) {
				int w = recipe.getWeight(level, pos);
				if (w > 0) {
					roll -= w;
					if (roll < 0) {
						return recipe;
					}
				}
			}
			return null;
		}
	}

	public static <T extends OrechidRecipe> Collection<T> getMatchingRecipes(
			RecipeManager manager,
			RecipeType<T> type,
			BlockState state) {
		final var byState = BY_TYPE.computeIfAbsent(type, t -> new IdentityHashMap<>());
		final var list = byState.computeIfAbsent(state, s -> {
			var builder = ImmutableList.<T>builder();
			for (var recipe : manager.getAllRecipesFor(type)) {
				if (recipe.getInput().test(state)) {
					builder.add(recipe);
				}
			}
			return builder.build();
		});

		@SuppressWarnings("unchecked") // we only add T's to this list in the above loop
		List<T> result = (List<T>) list;
		return result;
	}

	public static int getTotalDisplayWeightAt(Level level, RecipeType<? extends OrechidRecipe> type, BlockState state, @Nullable BlockPos pos) {
		return pos == null
				? getCachedTotalDisplayWeightWithoutPosition(level, type, state)
				: calculateTotalDisplayWeightAtPosition(level, type, state, pos);
	}

	private static int getCachedTotalDisplayWeightWithoutPosition(Level level, RecipeType<? extends OrechidRecipe> type, BlockState state) {
		final var byState = TOTAL_WEIGHTS_WITHOUT_POSITION.computeIfAbsent(type, t -> new Object2IntOpenHashMap<>());
		return byState.computeIfAbsent(state, s -> calculateTotalDisplayWeightAtPosition(level, type, state, null));
	}

	private static int calculateTotalDisplayWeightAtPosition(Level level, RecipeType<? extends OrechidRecipe> type, BlockState state, @Nullable BlockPos pos) {
		final var recipeList = getMatchingRecipes(level.getRecipeManager(), type, state);
		if (recipeList.isEmpty()) {
			return 0;
		}

		ToIntFunction<OrechidRecipe> weightFunction = pos != null
				? r -> r.getWeight(level, pos)
				: OrechidRecipe::getWeight;
		return recipeList.stream().mapToInt(weightFunction).sum();
	}

}
