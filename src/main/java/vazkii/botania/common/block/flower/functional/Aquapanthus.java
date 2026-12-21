package vazkii.botania.common.block.flower.functional;

import com.google.common.collect.ImmutableSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block.PetalApothecary;
import vazkii.botania.api.block_entity.FunctionalFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.proxy.Proxy;

import java.util.Set;

public class Aquapanthus extends FunctionalFlowerBlockEntity {
	public static final int MAX_TICK_TO_NEXT_CHECK = 5;
	public static final int MANA_PER_TICK = 2;
	public static final int TICKS_TO_FILL = 20;
	public static final Set<ResourceLocation> FILLING_SLOW_IDS = ImmutableSet.of(
			new ResourceLocation("exnihilosequentia", "barrel_wood"),
			new ResourceLocation("exnihilosequentia", "barrel_stone"),
			new ResourceLocation("excompressum", "oak_crucible"),
			new ResourceLocation("excompressum", "spruce_crucible"),
			new ResourceLocation("excompressum", "birch_crucible"),
			new ResourceLocation("excompressum", "jungle_crucible"),
			new ResourceLocation("excompressum", "acacia_crucible"),
			new ResourceLocation("excompressum", "dark_oak_crucible")
	);
	public static final Set<ResourceLocation> FILLING_FAST_IDS = ImmutableSet.of(
			new ResourceLocation("exnihilosequentia", "crucible_wood"),
			new ResourceLocation("exnihilosequentia", "crucible_fired")
	);

	private transient int tickToNextCheck = 0;
	@Nullable
	private BlockPos currentlyFilling = null;
	private int fillingSince = 0;

	public Aquapanthus(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public int getMaxMana() {
		return 300;
	}

	@Override
	public int getColor() {
		return 0x4444FF;
	}

	@Override
	public int getComparatorSignal() {
		return getMana() > 0 ? 1 + (int) ((getMana() / (double) getMaxMana()) * 14) : 0;
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (level == null) {
			return;
		}
		if (!level.isClientSide) {
			if (currentlyFilling != null) {
				if (getMana() >= MANA_PER_TICK) {
					if (fill()) {
						addMana(-MANA_PER_TICK);
						fillingSince += 1;
						setChanged();
						sync();
					} else {
						fillingSince = 0;
						currentlyFilling = null;
						setChanged();
						sync();
					}
				}
			} else {
				if (tickToNextCheck > 0) {
					tickToNextCheck -= 1;
					return;
				}
				tickToNextCheck = MAX_TICK_TO_NEXT_CHECK;

				BlockPos basePos = getEffectivePos().immutable();
				outer:
				for (int xd = -3; xd <= 3; xd++) {
					for (int zd = -3; zd <= 3; zd++) {
						BlockPos pos = basePos.offset(xd, 0, zd);
						BlockState state = level.getBlockState(pos);
						BlockEntity te = level.getBlockEntity(pos);
						if (canFill(state, te)) {
							currentlyFilling = pos;
							fillingSince = 0;
							setChanged();
							sync();
							break outer;
						}
					}
				}
			}
		} else if (currentlyFilling != null && fillingSince > 0) {
			double progress = fillingSince / (double) TICKS_TO_FILL;
			BlockPos origin = getEffectivePos();

			double x = ((currentlyFilling.getX() - origin.getX()) * progress) + origin.getX() + 0.5;
			double y = origin.getY() + (1.5 * Math.sin(progress * Math.PI));
			double z = ((currentlyFilling.getZ() - origin.getZ()) * progress) + origin.getZ() + 0.5;

			double xd = ((currentlyFilling.getX() - origin.getX()) * progress) / 10;
			double yd = Math.sin(progress * Math.PI) / 10;
			double zd = ((currentlyFilling.getZ() - origin.getZ()) * progress) / 10;

			WispParticleData data = WispParticleData.wisp(0.85F, 0.1f, 0.1f, 1, 0.25F);
			Proxy.INSTANCE.addParticleForceNear(level, data, x, y, z, xd, yd, zd);
			data = WispParticleData.wisp((float) Math.random() * 0.1F + 0.1F, 0.2f, 0.2f, 1, 0.9F);
			Proxy.INSTANCE.addParticleForceNear(level, data, x, y, z, (float) (Math.random() - 0.5) * 0.05F, (float) (Math.random() - 0.5) * 0.05F, (float) (Math.random() - 0.5) * 0.05F);
		}
	}

	private boolean canFill(BlockState state, @Nullable BlockEntity te) {
		if (state.getBlock() == Blocks.CAULDRON || (state.getBlock() == Blocks.WATER_CAULDRON && state.getValue(LayeredCauldronBlock.LEVEL) < 3)) {
			return true;
		} else if (te instanceof PetalApothecary apothecary && apothecary.getFluid() == PetalApothecary.State.EMPTY) {
			return true;
		} else if ((FILLING_SLOW_IDS.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock())) || FILLING_FAST_IDS.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) && te != null) {
			IFluidHandler handler = te.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).orElse(null);
			if (handler != null) {
				int amount = FILLING_FAST_IDS.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()))
						? FluidType.BUCKET_VOLUME
						: (FluidType.BUCKET_VOLUME / 3) + 1;
				int filled = handler.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.SIMULATE);
				return filled > 0 && handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
			}
		}
		return false;
	}

	private boolean fill() {
		BlockState state = level.getBlockState(currentlyFilling);
		BlockEntity be = level.getBlockEntity(currentlyFilling);
		if (state.getBlock() == Blocks.CAULDRON || (state.getBlock() == Blocks.WATER_CAULDRON && state.getValue(LayeredCauldronBlock.LEVEL) < 3) || (be instanceof PetalApothecary apothecary && apothecary.getFluid() == PetalApothecary.State.EMPTY)) {
			if (fillingSince >= TICKS_TO_FILL) {
				if (state.getBlock() == Blocks.CAULDRON) {
					level.setBlockAndUpdate(currentlyFilling, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 1));
				} else if (state.getBlock() == Blocks.WATER_CAULDRON) {
					level.setBlockAndUpdate(currentlyFilling, state.setValue(LayeredCauldronBlock.LEVEL, Mth.clamp(state.getValue(LayeredCauldronBlock.LEVEL) + 1, 0, 3)));
				} else if (be instanceof PetalApothecary apothecary) {
					apothecary.setFluid(PetalApothecary.State.WATER);
					be.setChanged();
				}
				return false;
			}
			return true;
		} else if ((FILLING_SLOW_IDS.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock())) || FILLING_FAST_IDS.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) && be != null) {
			if (fillingSince >= TICKS_TO_FILL) {
				IFluidHandler handler = be.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).orElse(null);
				if (handler != null) {
					int amount = FILLING_FAST_IDS.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()))
							? FluidType.BUCKET_VOLUME
							: (FluidType.BUCKET_VOLUME / 3) + 1;
					handler.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
					be.setChanged();
				}
				return false;
			}
			return canFill(state, be);
		}
		return false;
	}

	@Override
	public RadiusDescriptor getRadius() {
		return RadiusDescriptor.Rectangle.square(getEffectivePos(), 3);
	}

	@Override
	public void readFromPacketNBT(CompoundTag nbt) {
		super.readFromPacketNBT(nbt);
		if (nbt.contains("waterFilling")) {
			CompoundTag fillingTag = nbt.getCompound("waterFilling");
			currentlyFilling = new BlockPos(fillingTag.getInt("x"), fillingTag.getInt("y"), fillingTag.getInt("z"));
		} else {
			currentlyFilling = null;
		}
		fillingSince = nbt.getInt("filling_since");
	}

	@Override
	public void writeToPacketNBT(CompoundTag nbt) {
		super.writeToPacketNBT(nbt);
		if (currentlyFilling != null) {
			CompoundTag fillingTag = new CompoundTag();
			fillingTag.putInt("x", currentlyFilling.getX());
			fillingTag.putInt("y", currentlyFilling.getY());
			fillingTag.putInt("z", currentlyFilling.getZ());
			nbt.put("waterFilling", fillingTag);
		}
		nbt.putInt("filling_since", fillingSince);
	}
}
