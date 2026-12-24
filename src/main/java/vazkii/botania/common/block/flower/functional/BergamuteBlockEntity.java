/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.block.flower.functional;

import com.mojang.datafixers.util.Pair;
import com.suried.gtoutils.spatial.BlockRange;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.api.block_entity.SpecialFlowerBlockEntity;
import vazkii.botania.client.fx.SparkleParticleData;
import vazkii.botania.common.block.BotaniaFlowerBlocks;
import vazkii.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import vazkii.botania.common.handler.BotaniaBlockEntityIndexes;

import java.util.function.Predicate;

public class BergamuteBlockEntity extends SpecialFlowerBlockEntity {
	private static final int RANGE = 4;
	private static final int UPDATE_INTERVAL = 40;
	private static final int SEARCH_RADIUS = RANGE + BotaniaBlockEntityIndexes.FLOWER_OFFSET;
	private boolean disabled = true;
	private long lastUpdate = -UPDATE_INTERVAL;

	public BergamuteBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaFlowerBlocks.BERGAMUTE, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		if (getLevel().getGameTime() - lastUpdate < UPDATE_INTERVAL) {
			return;
		}
		lastUpdate = getLevel().getGameTime();

		disabled = getLevel().hasNeighborSignal(getBlockPos());
	}

	@Override
	public void setRemoved() {
		disabled = true;
		lastUpdate = -UPDATE_INTERVAL;
		super.setRemoved();
	}

	public static Pair<Integer, BergamuteBlockEntity> getBergamutesNearby(Level level, double x, double y, double z, int maxCount) {
		class Counter implements Predicate<BergamuteBlockEntity> {
			int count;
			BergamuteBlockEntity first;

			@Override
			public boolean test(BergamuteBlockEntity flower) {
				if (flower.inRange(x, y, z)) {
					if (count++ == 0) {
						first = flower;
					}
					return count >= maxCount;
				}
				return false;
			}
		}
		Counter counter = new Counter();
		BotaniaBlockEntityIndexes.BERGAMUTES.findAny(level, Mth.floor(x), Mth.floor(y), Mth.floor(z), BlockRange.box(SEARCH_RADIUS), counter);
		return Pair.of(counter.count, counter.first);
	}

	private boolean inRange(double x, double y, double z) {
		return !disabled && getEffectivePos().distToCenterSqr(x, y, z) <= RANGE * RANGE;
	}

	public static boolean isBergamuteNearby(Level level, double x, double y, double z) {
		return BotaniaBlockEntityIndexes.BERGAMUTES.findAny(level, Mth.floor(x), Mth.floor(y), Mth.floor(z),
				BlockRange.box(SEARCH_RADIUS), flower -> flower.inRange(x, y, z)) != null;
	}

	public static boolean isBergamuteOccludingVibration(Level level, Vec3 sourcePos, Vec3 destPos) {
		BlockPos sourceBlockPos = BlockPos.containing(sourcePos);
		BlockPos destBlockPos = BlockPos.containing(destPos);

		// vibration occlusions assume block centers as source and target positions, so do that here as well
		Vec3 sourceCenterPos = sourceBlockPos.getCenter();
		if (sourceBlockPos.equals(destBlockPos)) {
			// trivial case: source and dest are in the same block, check Bergamute proximity to that block's center
			return isBergamuteNearby(level, sourceCenterPos.x, sourceCenterPos.y, sourceCenterPos.z);
		}

		// find the point on the line between source and destination that is closest to each Bergamute,
		// and check whether it's actually in range of that Bergamute
		// (based on https://stackoverflow.com/questions/51905268/how-to-find-closest-point-on-line)
		Vec3 destCenterPos = destBlockPos.getCenter();
		Vec3 vibrationTravelVector = sourceCenterPos.vectorTo(destCenterPos);
		double vibrationTravelDist = vibrationTravelVector.length();
		Vec3 vibrationTravelDir = vibrationTravelVector.normalize();

		BlockPos center = BlockPos.containing(sourceCenterPos.lerp(destCenterPos, 0.5));
		BlockRange bounds = BlockRange.box(SEARCH_RADIUS + Mth.ceil(Math.abs(vibrationTravelVector.x) * 0.5),
				SEARCH_RADIUS + Mth.ceil(Math.abs(vibrationTravelVector.y) * 0.5),
				SEARCH_RADIUS + Mth.ceil(Math.abs(vibrationTravelVector.z) * 0.5));
		return BotaniaBlockEntityIndexes.BERGAMUTES.findAny(level, center, bounds, flower -> {
			if (flower.disabled) {
				return false;
			}
			Vec3 flowerPos = flower.getEffectivePos().getCenter();
			Vec3 vecSourceToFlower = sourceCenterPos.vectorTo(flowerPos);
			double travelPosition = Mth.clamp(vibrationTravelDir.dot(vecSourceToFlower), 0, vibrationTravelDist);
			Vec3 closestPos = sourceCenterPos.add(vibrationTravelDir.scale(travelPosition));
			return flowerPos.distanceToSqr(closestPos) <= RANGE * RANGE;
		}) != null;
	}

	public static void particle(BergamuteBlockEntity berg) {
		int color = ManaPoolBlockEntity.PARTICLE_COLOR;
		float red = (color >> 16 & 0xFF) / 255F;
		float green = (color >> 8 & 0xFF) / 255F;
		float blue = (color & 0xFF) / 255F;
		SparkleParticleData data = SparkleParticleData.sparkle((float) Math.random(), red, green, blue, 5);
		berg.emitParticle(data, 0.3 + Math.random() * 0.5, 0.5 + Math.random() * 0.5, 0.3 + Math.random() * 0.5, 0, 0, 0);
	}

	@Override
	public RadiusDescriptor getRadius() {
		return new RadiusDescriptor.Circle(getEffectivePos(), RANGE);
	}

}
