package vazkii.botania.mythicbotany.mimir;

import com.gto.datasynclib.annotations.SyncToClient;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.common.item.MythicBotanyItems;
import vazkii.botania.mythicbotany.base.BlockEntityMana;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileYggdrasilBranch extends BlockEntityMana {
	private final ItemStackHandler inventory = new ItemStackHandler(1) {
		@Override
		public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
			return slot == 0 && stack.getItem() == MythicBotanyItems.gjallarHornEmpty;
		}

		@Override
		protected void onContentsChanged(int slot) {
			TileYggdrasilBranch.this.syncedHorn = this.getStackInSlot(0).copy();
			TileYggdrasilBranch.this.setChanged();
			TileYggdrasilBranch.this.syncToClients();
		}

		@Override
		protected void onLoad() {
			if (this.stacks.size() != 1) {
				NonNullList<ItemStack> oldStacks = this.stacks;
				this.stacks = NonNullList.withSize(1, ItemStack.EMPTY);
				if (!oldStacks.isEmpty()) {
					this.stacks.set(0, oldStacks.get(0));
				}
			}
		}
	};

	private final LazyOptional<IItemHandlerModifiable> itemCap = LazyOptional.of(() -> this.inventory);

	@SyncToClient
	private ItemStack syncedHorn = ItemStack.EMPTY;
	@SyncToClient
	private boolean filling = false;
	private int progress = 0;

	public TileYggdrasilBranch(BlockPos pos, BlockState state) {
		this(MythicBotanyBlockEntities.YGGDRASIL_BRANCH, pos, state);
	}

	public TileYggdrasilBranch(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state, 10000, true, false);
	}

	@Override
	protected boolean canReceive() {
		return true;
	}

	@Nonnull
	@Override
	public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
		return cap == ForgeCapabilities.ITEM_HANDLER ? this.itemCap.cast() : super.getCapability(cap, side);
	}

	@Override
	public void invalidateCaps() {
		super.invalidateCaps();
		this.itemCap.invalidate();
	}

	public static void commonTick(Level level, BlockPos pos, BlockState state, TileYggdrasilBranch self) {
		self.tick();
	}

	public void tick() {
		if (this.level == null) {
			return;
		}
		if (this.level.isClientSide) {
			if (this.filling && this.level.getGameTime() % 4 == 0) {
				double xf = 0.5;
				double zf = 0.35;
				Direction dir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
				if (dir.getAxis() == Direction.Axis.X) {
					double tmp = xf;
					xf = zf;
					zf = tmp;
				}
				if (dir.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
					xf = 1 - xf;
					zf = 1 - zf;
				}
				this.level.addParticle(ParticleTypes.DRIPPING_WATER, this.worldPosition.getX() + xf, this.worldPosition.getY() + 0.76, this.worldPosition.getZ() + zf, 0, -0.2, 0);
			}
			return;
		}

		ItemStack slot = this.inventory.getStackInSlot(0);
		boolean nowFilling = slot.getItem() == MythicBotanyItems.gjallarHornEmpty && slot.getCount() == 1 && this.mana >= 20;
		if (nowFilling) {
			this.mana -= 10;
			this.progress += 1;
			if (this.progress >= 600) {
				this.inventory.setStackInSlot(0, new ItemStack(MythicBotanyItems.gjallarHornFull));
				this.progress = 0;
				nowFilling = false;
			}
			this.setChanged();
			if (this.progress % 20 == 0 || this.filling != nowFilling) {
				this.filling = nowFilling;
				this.syncToClients();
			}
		} else {
			boolean changed = false;
			if (this.progress != 0 && slot.getItem() != MythicBotanyItems.gjallarHornEmpty) {
				this.progress = 0;
				this.setChanged();
				changed = true;
			}
			if (this.filling) {
				this.filling = false;
				changed = true;
			}
			if (changed) {
				this.syncToClients();
			}
		}
	}

	@Override
	public void readPacketNBT(CompoundTag nbt) {
		super.readPacketNBT(nbt);
		this.inventory.deserializeNBT(nbt.getCompound("Inventory"));
		this.syncedHorn = this.inventory.getStackInSlot(0).copy();
		this.progress = nbt.getInt("Progress");
	}

	@Override
	public void writePacketNBT(CompoundTag nbt) {
		super.writePacketNBT(nbt);
		nbt.put("Inventory", this.inventory.serializeNBT());
		nbt.putInt("Progress", this.progress);
	}

	public ItemStackHandler getInventory() {
		return this.inventory;
	}

	public ItemStack getDisplayHorn() {
		return this.level != null && this.level.isClientSide ? this.syncedHorn : this.inventory.getStackInSlot(0);
	}
}
