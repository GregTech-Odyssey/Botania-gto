package vazkii.botania.mythicbotany.mjoellnir;

import com.gto.datasynclib.annotations.SyncToClient;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntity;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;

public class TileMjoellnir extends BotaniaBlockEntity {
	@SyncToClient
	private ItemStack stack;

	public TileMjoellnir(BlockPos pos, BlockState state) {
		this(MythicBotanyBlockEntities.MJOELLNIR, pos, state);
	}

	public TileMjoellnir(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.stack = new ItemStack(MythicBotanyBlocks.mjoellnir);
	}

	@Override
	protected boolean syncsByFields() {
		return true;
	}

	public ItemStack getStack() {
		return this.stack;
	}

	public void setStack(ItemStack stack) {
		this.stack = stack;
		this.setChanged();
		this.syncToClients();
	}

	@Override
	public void readPacketNBT(CompoundTag nbt) {
		super.readPacketNBT(nbt);
		if (nbt.contains("hammer", Tag.TAG_COMPOUND)) {
			this.stack = ItemStack.of(nbt.getCompound("hammer"));
		} else {
			this.stack = new ItemStack(MythicBotanyBlocks.mjoellnir);
		}
	}

	@Override
	public void writePacketNBT(CompoundTag nbt) {
		super.writePacketNBT(nbt);
		nbt.put("hammer", this.stack.save(new CompoundTag()));
	}
}
