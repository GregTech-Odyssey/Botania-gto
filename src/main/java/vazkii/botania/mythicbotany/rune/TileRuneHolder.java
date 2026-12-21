package vazkii.botania.mythicbotany.rune;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntity;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileRuneHolder extends BotaniaBlockEntity {

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            TileRuneHolder.this.setChanged();
            TileRuneHolder.this.syncToClients();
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

    @Nullable
    private BlockPos target;
    private double floatProgress;

    public TileRuneHolder(BlockPos pos, BlockState state) {
        this(MythicBotanyBlockEntities.RUNE_HOLDER, pos, state);
    }

    public TileRuneHolder(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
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

    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    @Override
    public void readPacketNBT(CompoundTag nbt) {
        this.inventory.deserializeNBT(nbt.getCompound("Inventory"));
        this.target = nbt.contains("TargetPos", Tag.TAG_COMPOUND) ? NbtUtils.readBlockPos(nbt.getCompound("TargetPos")) : null;
        this.floatProgress = nbt.getDouble("FloatProgress");
    }

    @Override
    public void writePacketNBT(CompoundTag nbt) {
        nbt.put("Inventory", this.inventory.serializeNBT());
        if (this.target != null) {
            nbt.put("TargetPos", NbtUtils.writeBlockPos(this.target));
            nbt.putDouble("FloatProgress", this.floatProgress);
        }
    }

    @Nullable
    public BlockPos getTarget() {
        return this.target;
    }

    public double getFloatProgress() {
        return this.floatProgress;
    }

    public void setTarget(@Nullable BlockPos target, double floatProgress, boolean sync) {
        this.target = target;
        if (target != null) {
            this.floatProgress = Mth.clamp(floatProgress, 0, 1);
        } else {
            this.floatProgress = 0;
        }
        this.setChanged();
        if (sync) {
            this.syncToClients();
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        AABB aabb = super.getRenderBoundingBox();
        if (this.target != null) {
            // If the rune is floating to a target, we need to expand the render
            // aabb to include that target or runes will sometimes not render.
            return aabb.expandTowards(this.target.getX() - this.worldPosition.getX(), 0, this.target.getZ() - this.worldPosition.getZ()).inflate(1);
        } else {
            return aabb;
        }
    }
}
