/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.block.flower.functional;

import com.suried.gtoutils.spatial.LevelSectionScanner;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block_entity.FunctionalFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.api.recipe.OrechidRecipe;
import vazkii.botania.common.block.BotaniaFlowerBlocks;
import vazkii.botania.common.crafting.BotaniaRecipeTypes;
import vazkii.botania.common.handler.BotaniaSounds;
import vazkii.botania.common.handler.OrechidManager;
import vazkii.botania.xplat.BotaniaConfig;

import java.util.Arrays;
import java.util.function.Predicate;

public class OrechidBlockEntity extends FunctionalFlowerBlockEntity {
	private static final int COST = 1000;
	private static final int DELAY = 400;
	private static final int RANGE = 5;
	private static final int RANGE_Y = 3;
	private static final int MAX_MANA = COST * 50;
	private static final int BATCH_SIZE = 12;

	private long @Nullable [] cachedTargets;
	private int cachedCount;
	private long cachedCenter;
	@Nullable
	private Predicate<BlockState> cachedMatcher;

	protected OrechidBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public OrechidBlockEntity(BlockPos pos, BlockState state) {
		this(BotaniaFlowerBlocks.ORECHID, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		if (getLevel().isClientSide || redstoneSignal > 0 || !canOperate()) {
			return;
		}

		int cost = getCost();
		if (getMana() >= cost && ticksExisted % getDelay() == 0) {
			int limit = cost <= 0 ? getBatchSize() : Math.min(getBatchSize(), getMana() / cost);
			if (limit > 0) {
				operateBatch(limit, cost);
			}
		}
	}

	protected void playSound(BlockPos coords) {
		getLevel().playSound(null, coords, BotaniaSounds.orechid, SoundSource.BLOCKS, 1F, 1F);
	}

	private void operateBatch(int limit, int cost) {
		Level level = getLevel();
		Predicate<BlockState> matcher = getReplaceMatcher();
		long centerLong = getEffectivePos().asLong();
		if (cachedMatcher != matcher || cachedCenter != centerLong) {
			cachedCount = 0;
			cachedTargets = null;
			cachedMatcher = matcher;
			cachedCenter = centerLong;
		}

		RecipeType<? extends OrechidRecipe> recipeType = getRecipeType();
		boolean particles = BotaniaConfig.common().blockBreakParticles();
		ServerLevel serverLevel = (ServerLevel) level;
		var server = serverLevel.getServer();
		RandomSource random = level.random;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		BlockPos firstConverted = null;
		int converted = 0;
		boolean rescanned = false;

		while (converted < limit) {
			if (cachedCount <= 0) {
				if (rescanned) {
					break;
				}
				rescanned = true;
				refillTargets(level, matcher);
				if (cachedCount <= 0) {
					cachedTargets = null;
					break;
				}
			}

			int pickIdx = random.nextInt(cachedCount);
			long packed = cachedTargets[pickIdx];
			cachedTargets[pickIdx] = cachedTargets[--cachedCount];

			cursor.set(packed);
			if (!level.isLoaded(cursor)) {
				continue;
			}
			BlockState inputState = level.getBlockState(cursor);
			if (!matcher.test(inputState)) {
				continue;
			}

			BlockPos coords = cursor.immutable();
			OrechidRecipe recipe = OrechidManager.pickRecipe(level, recipeType, inputState, coords);
			if (recipe == null) {
				continue;
			}
			BlockState state = recipe.getOutput(level, coords).pick(random);
			if (level.setBlockAndUpdate(coords, state)) {
				converted++;
				if (particles) {
					level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, coords, Block.getId(state));
				}
				if (firstConverted == null) {
					firstConverted = coords;
				}
				addMana(-cost);
				level.gameEvent(null, GameEvent.BLOCK_CHANGE, coords);

				recipe.getSuccessFunction().get(server.getFunctions()).ifPresent(command -> {
					var context = server.getFunctions().getGameLoopSender()
							.withLevel(serverLevel)
							.withPosition(Vec3.atBottomCenterOf(coords));
					server.getFunctions().execute(command, context);
				});
			}
		}

		if (cachedCount <= 0) {
			cachedTargets = null;
		}
		if (firstConverted != null) {
			playSound(firstConverted);
			sync();
		}
	}

	private void refillTargets(Level level, Predicate<BlockState> matcher) {
		BlockPos center = getEffectivePos();
		int r = getRange();
		int ry = getRangeY();
		int minX = center.getX() - r;
		int maxX = center.getX() + r;
		int minY = center.getY() - ry;
		int maxY = center.getY() + ry;
		int minZ = center.getZ() - r;
		int maxZ = center.getZ() + r;

		LevelSectionScanner sections = new LevelSectionScanner(level, LevelSectionScanner.Unloaded.SKIP);
		long[] buf = cachedTargets;
		int count = 0;

		for (int sz = minZ >> 4, sz1 = maxZ >> 4; sz <= sz1; sz++) {
			int z0 = Math.max(minZ, sz << 4);
			int z1 = Math.min(maxZ, (sz << 4) + 15);
			for (int sy = minY >> 4, sy1 = maxY >> 4; sy <= sy1; sy++) {
				int y0 = Math.max(minY, sy << 4);
				int y1 = Math.min(maxY, (sy << 4) + 15);
				for (int sx = minX >> 4, sx1 = maxX >> 4; sx <= sx1; sx++) {
					BlockState uniform = sections.seek(sx, sy, sz);
					boolean dense = uniform == null;
					if (dense ? !sections.mayContain(matcher) : !matcher.test(uniform)) {
						continue;
					}
					int x0 = Math.max(minX, sx << 4);
					int x1 = Math.min(maxX, (sx << 4) + 15);
					for (int z = z0; z <= z1; z++) {
						int lz = z & 15;
						for (int y = y0; y <= y1; y++) {
							int ly = y & 15;
							for (int x = x0; x <= x1; x++) {
								if (dense && !matcher.test(sections.get(x & 15, ly, lz))) {
									continue;
								}
								if (buf == null) {
									buf = new long[32];
								} else if (count == buf.length) {
									buf = Arrays.copyOf(buf, buf.length << 1);
								}
								buf[count++] = BlockPos.asLong(x, y, z);
							}
						}
					}
				}
			}
		}

		cachedTargets = count > 0 ? buf : null;
		cachedCount = count;
	}

	public boolean canOperate() {
		return true;
	}

	public RecipeType<? extends OrechidRecipe> getRecipeType() {
		return BotaniaRecipeTypes.ORECHID_TYPE;
	}

	public Predicate<BlockState> getReplaceMatcher() {
		return OrechidManager.getReplacePredicate(this.getLevel().getRecipeManager(), this.getRecipeType());
	}

	public int getCost() {
		return COST;
	}

	public int getDelay() {
		return DELAY;
	}

	public int getBatchSize() {
		return BATCH_SIZE;
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), getRange());
	}

	@Override
	public boolean acceptsRedstone() {
		return true;
	}

	public int getRange() {
		return RANGE;
	}

	public int getRangeY() {
		return RANGE_Y;
	}

	@Override
	public int getColor() {
		return 0x818181;
	}

	@Override
	public int getMaxMana() {
		return MAX_MANA;
	}

}
