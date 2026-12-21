package vazkii.botania.common.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block_entity.SpecialFlowerBlockEntity;
import vazkii.botania.common.block.FloatingSpecialFlowerBlock;
import vazkii.botania.forge.block.ForgeSpecialFlowerBlock;

public final class FlowerEntry<T extends SpecialFlowerBlockEntity> {
	private final FlowerSpec.Kind kind;
	private final ForgeSpecialFlowerBlock block;
	private final FloatingSpecialFlowerBlock floating;
	@Nullable
	private final FlowerPotBlock potted;
	private BlockEntityType<T> blockEntityType;
	private BlockEntityType<T> floatingBlockEntityType;
	private Item item;
	private Item floatingItem;

	FlowerEntry(FlowerSpec.Kind kind, ForgeSpecialFlowerBlock block, FloatingSpecialFlowerBlock floating, @Nullable FlowerPotBlock potted) {
		this.kind = kind;
		this.block = block;
		this.floating = floating;
		this.potted = potted;
	}

	void attachBlockEntities(BlockEntityType<T> primary, BlockEntityType<T> floatingType) {
		this.blockEntityType = primary;
		this.floatingBlockEntityType = floatingType;
	}

	void attachItems(Item item, Item floatingItem) {
		this.item = item;
		this.floatingItem = floatingItem;
	}

	public FlowerSpec.Kind kind() {
		return kind;
	}

	public Block block() {
		return block;
	}

	public Block floating() {
		return floating;
	}

	@Nullable
	public FlowerPotBlock potted() {
		return potted;
	}

	public BlockEntityType<T> blockEntityType() {
		return blockEntityType;
	}

	public BlockEntityType<T> floatingBlockEntityType() {
		return floatingBlockEntityType;
	}

	public boolean hasSplitFloatingBlockEntity() {
		return floatingBlockEntityType != blockEntityType;
	}

	public Item item() {
		return item;
	}

	public Item floatingItem() {
		return floatingItem;
	}
}
