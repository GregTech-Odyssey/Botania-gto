package vazkii.botania.common.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block_entity.SpecialFlowerBlockEntity;
import vazkii.botania.common.item.BotaniaItems;

import java.util.function.Supplier;

public final class FlowerSpec<T extends SpecialFlowerBlockEntity> {
	public enum Kind {
		GENERATING,
		FUNCTIONAL,
		MISC
	}

	@FunctionalInterface
	public interface TypedFactory<T extends SpecialFlowerBlockEntity> {
		T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
	}

	final Kind kind;
	final TypedFactory<T> factory;
	MobEffect stewEffect = MobEffects.LUCK;
	int stewDuration = 0;
	boolean hasPot = false;
	int potLight = 0;
	boolean hasComparator = false;
	boolean splitFloatingBlockEntity = false;
	@Nullable
	String floatingPrefix = "floating_";
	@Nullable
	String floatingSuffix = null;
	Supplier<Item.Properties> itemProps = BotaniaItems::defaultBuilder;
	@Nullable
	Rarity rarity = null;

	private FlowerSpec(Kind kind, TypedFactory<T> factory) {
		this.kind = kind;
		this.factory = factory;
	}

	public static <T extends SpecialFlowerBlockEntity> FlowerSpec<T> generating(BlockEntityType.BlockEntitySupplier<T> factory) {
		return new FlowerSpec<>(Kind.GENERATING, (type, pos, state) -> factory.create(pos, state));
	}

	public static <T extends SpecialFlowerBlockEntity> FlowerSpec<T> generatingTyped(TypedFactory<T> factory) {
		return new FlowerSpec<>(Kind.GENERATING, factory);
	}

	public static <T extends SpecialFlowerBlockEntity> FlowerSpec<T> functional(BlockEntityType.BlockEntitySupplier<T> factory) {
		return new FlowerSpec<>(Kind.FUNCTIONAL, (type, pos, state) -> factory.create(pos, state));
	}

	public static <T extends SpecialFlowerBlockEntity> FlowerSpec<T> functionalTyped(TypedFactory<T> factory) {
		return new FlowerSpec<>(Kind.FUNCTIONAL, factory);
	}

	public static <T extends SpecialFlowerBlockEntity> FlowerSpec<T> misc(BlockEntityType.BlockEntitySupplier<T> factory) {
		return new FlowerSpec<>(Kind.MISC, (type, pos, state) -> factory.create(pos, state));
	}

	public static <T extends SpecialFlowerBlockEntity> FlowerSpec<T> miscTyped(TypedFactory<T> factory) {
		return new FlowerSpec<>(Kind.MISC, factory);
	}

	public FlowerSpec<T> stew(MobEffect effect, int duration) {
		this.stewEffect = effect;
		this.stewDuration = duration;
		return this;
	}

	public FlowerSpec<T> potted() {
		return potted(0);
	}

	public FlowerSpec<T> potted(int lightLevel) {
		this.hasPot = true;
		this.potLight = lightLevel;
		return this;
	}

	public FlowerSpec<T> comparator() {
		this.hasComparator = true;
		return this;
	}

	public FlowerSpec<T> splitFloatingBlockEntity() {
		this.splitFloatingBlockEntity = true;
		return this;
	}

	public FlowerSpec<T> floatingSuffix(String suffix) {
		this.floatingPrefix = null;
		this.floatingSuffix = suffix;
		return this;
	}

	public FlowerSpec<T> itemProps(Supplier<Item.Properties> itemProps) {
		this.itemProps = itemProps;
		return this;
	}

	public FlowerSpec<T> rarity(Rarity rarity) {
		this.rarity = rarity;
		return this;
	}

	String floatingPath(String basePath) {
		if (floatingSuffix != null) {
			return basePath + floatingSuffix;
		}
		return (floatingPrefix != null ? floatingPrefix : "floating_") + basePath;
	}

	Item.Properties buildItemProps() {
		Item.Properties props = itemProps.get();
		if (rarity != null) {
			props.rarity(rarity);
		}
		return props;
	}
}
