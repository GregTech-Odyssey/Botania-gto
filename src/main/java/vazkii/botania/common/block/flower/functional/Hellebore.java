package vazkii.botania.common.block.flower.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import vazkii.botania.api.block_entity.FunctionalFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.mythicbotany.MythicBotany;

import java.util.List;

public class Hellebore extends FunctionalFlowerBlockEntity {
	public static final int MANA_PER_ENTITY_AND_SECOND = 150;

	public Hellebore(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public int getMaxMana() {
		return 300;
	}

	@Override
	public int getColor() {
		return 0xCD3EBB;
	}

	@Override
	public int getComparatorSignal() {
		return getMana() > 0 ? 1 + (int) ((getMana() / (double) getMaxMana()) * 14) : 0;
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (level != null && !level.isClientSide) {
			int prevMana = getMana();
			BlockPos origin = getEffectivePos();
			AABB box = new AABB(origin.getX() - 5.5, origin.getY() - 2, origin.getZ() - 5.5,
					origin.getX() + 6.5, origin.getY() + 3, origin.getZ() + 6.5);

			List<AbstractPiglin> piglins = level.getEntitiesOfClass(AbstractPiglin.class, box);
			for (AbstractPiglin piglin : piglins) {
				if (getMana() >= MANA_PER_ENTITY_AND_SECOND && piglin.timeInOverworld > 20) {
					addMana(-MANA_PER_ENTITY_AND_SECOND);
					piglin.timeInOverworld = 0;
					MythicBotany.getNetwork().spawnParticle(level, ParticleTypes.FLAME, 10, piglin.getX(), piglin.getY(), piglin.getZ(), 0, 0.05, 0, 0.4, 0.8, 0.4, true);
				}
			}

			List<Hoglin> hoglins = level.getEntitiesOfClass(Hoglin.class, box);
			for (Hoglin hoglin : hoglins) {
				if (getMana() >= MANA_PER_ENTITY_AND_SECOND && hoglin.timeInOverworld > 20) {
					addMana(-MANA_PER_ENTITY_AND_SECOND);
					hoglin.timeInOverworld = 0;
					MythicBotany.getNetwork().spawnParticle(level, ParticleTypes.FLAME, 10, hoglin.getX(), hoglin.getY(), hoglin.getZ(), 0, 0.08, 0, 0.8, 0.7, 0.8, true);
				}
			}

			if (prevMana != getMana()) {
				sync();
			}
		}
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), 5);
	}
}
