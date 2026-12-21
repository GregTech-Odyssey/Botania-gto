package vazkii.botania.common.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.BotaniaRegistries;
import vazkii.botania.api.block_entity.SpecialFlowerBlockEntity;
import vazkii.botania.api.brew.Brew;
import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.block.FloatingSpecialFlowerBlock;
import vazkii.botania.common.item.CustomCreativeTabContents;
import vazkii.botania.common.item.block.SpecialFlowerBlockItem;
import vazkii.botania.common.lib.LibBlockNames;
import vazkii.botania.forge.block.ForgeSpecialFlowerBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

// Namespace-bound declarative registrar shared by botania, extrabotany, and mythicbotany.
// Collects blocks, items, flowers, block entities, and misc registries under one RegisterEvent entrypoint.
public final class ModRegistrar {
	private static final BlockBehaviour.Properties FLOWER_PROPS = BlockBehaviour.Properties.copy(Blocks.POPPY);

	private final String modId;
	@Nullable
	private final ResourceKey<CreativeModeTab> creativeTabKey;
	private final Map<ResourceKey<?>, RegistryBucket<?>> buckets = new LinkedHashMap<>();
	private final Map<ResourceKey<?>, List<Consumer<RegisterEvent>>> bridges = new LinkedHashMap<>();
	private final Map<ResourceKey<?>, List<Runnable>> registryHooks = new LinkedHashMap<>();
	private final Set<Item> creativeTabItems = new LinkedHashSet<>();
	private final Map<ResourceLocation, Supplier<? extends Block>> flowerPotPlants = new LinkedHashMap<>();
	private final List<FlowerEntry<?>> flowerEntries = new ArrayList<>();
	private final Map<EntityType<? extends LivingEntity>, Supplier<AttributeSupplier>> entityAttributes = new LinkedHashMap<>();
	private final List<Runnable> initHooks = new ArrayList<>();
	private boolean initialized = false;

	private ModRegistrar(String modId, @Nullable ResourceKey<CreativeModeTab> creativeTabKey) {
		this.modId = modId;
		this.creativeTabKey = creativeTabKey;
	}

	public static ModRegistrar of(String modId, @Nullable ResourceKey<CreativeModeTab> creativeTabKey) {
		return new ModRegistrar(modId, creativeTabKey);
	}

	public String modId() {
		return modId;
	}

	@Nullable
	public ResourceKey<CreativeModeTab> creativeTabKey() {
		return creativeTabKey;
	}

	public ResourceLocation id(String path) {
		return new ResourceLocation(modId, path);
	}

	public void onRegisterInit(Runnable initializer) {
		initHooks.add(initializer);
	}

	@SuppressWarnings("unchecked")
	private <T> RegistryBucket<T> bucket(ResourceKey<Registry<T>> key) {
		return (RegistryBucket<T>) buckets.computeIfAbsent(key, k -> new RegistryBucket<>(key));
	}

	public <B, T extends B> T register(ResourceKey<Registry<B>> registry, String path, T value) {
		return register(registry, id(path), value);
	}

	public <B, T extends B> T register(ResourceKey<Registry<B>> registry, ResourceLocation id, T value) {
		bucket(registry).put(id, () -> value);
		return value;
	}

	public <T> void registerSupplier(ResourceKey<Registry<T>> registry, String path, Supplier<? extends T> supplier) {
		bucket(registry).put(id(path), supplier);
	}

	public <T> void registerSupplier(ResourceKey<Registry<T>> registry, ResourceLocation id, Supplier<? extends T> supplier) {
		bucket(registry).put(id, supplier);
	}

	public <T extends Block> T block(String path, T block) {
		return register(Registries.BLOCK, path, block);
	}

	public <T extends Block> T blockWithItem(String path, T block, Item.Properties itemProps) {
		return blockWithItem(path, block, b -> new BlockItem(b, itemProps));
	}

	public <T extends Block> T blockWithItem(String path, T block, Function<T, ? extends Item> itemFactory) {
		block(path, block);
		item(path, itemFactory.apply(block));
		return block;
	}

	public FlowerPotBlock potted(String flowerPath, Block flower, int lightLevel) {
		BlockBehaviour.Properties props = BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY);
		if (lightLevel > 0) {
			props = props.lightLevel(state -> lightLevel);
		}
		@SuppressWarnings("deprecation")
		FlowerPotBlock pot = new FlowerPotBlock(flower, props);
		block(LibBlockNames.POTTED_PREFIX + flowerPath, pot);
		flowerPotPlants.put(id(flowerPath), () -> pot);
		return pot;
	}

	public <T extends Item> T item(String path, T item) {
		register(Registries.ITEM, path, item);
		creativeTabItems.add(item);
		return item;
	}

	public <T extends Item> T itemHidden(String path, T item) {
		return register(Registries.ITEM, path, item);
	}

	public void addCreativeTabItem(Item item) {
		creativeTabItems.add(item);
	}

	public <T extends BlockEntity> BlockEntityType<T> blockEntity(String path, BlockEntityType.BlockEntitySupplier<T> factory, Block... blocks) {
		BlockEntityType<T> type = BlockEntityType.Builder.of(factory, blocks).build(null);
		return register(Registries.BLOCK_ENTITY_TYPE, path, type);
	}

	public <T extends SpecialFlowerBlockEntity> FlowerEntry<T> flower(ResourceLocation id, FlowerSpec<T> spec) {
		return flower(id.getPath(), spec);
	}

	public <T extends SpecialFlowerBlockEntity> FlowerEntry<T> flower(String path, FlowerSpec<T> spec) {
		AtomicReference<FlowerEntry<T>> holder = new AtomicReference<>();
		ForgeSpecialFlowerBlock block = new ForgeSpecialFlowerBlock(
				spec.stewEffect, spec.stewDuration, FLOWER_PROPS, () -> holder.get().blockEntityType(), spec.hasComparator);
		FloatingSpecialFlowerBlock floating = new FloatingSpecialFlowerBlock(
				BotaniaBlocks.FLOATING_PROPS, () -> holder.get().floatingBlockEntityType(), spec.hasComparator);
		String floatingPath = spec.floatingPath(path);

		block(path, block);
		block(floatingPath, floating);
		FlowerPotBlock pot = spec.hasPot ? potted(path, block, spec.potLight) : null;

		FlowerEntry<T> entry = new FlowerEntry<>(spec.kind, block, floating, pot);
		holder.set(entry);

		BlockEntityType<T> primaryType;
		BlockEntityType<T> floatingType;
		if (spec.splitFloatingBlockEntity) {
			primaryType = blockEntity(path, (pos, state) -> spec.factory.create(holder.get().blockEntityType(), pos, state), block);
			floatingType = blockEntity(floatingPath, (pos, state) -> spec.factory.create(holder.get().floatingBlockEntityType(), pos, state), floating);
		} else {
			primaryType = blockEntity(path, (pos, state) -> spec.factory.create(holder.get().blockEntityType(), pos, state), block, floating);
			floatingType = primaryType;
		}
		entry.attachBlockEntities(primaryType, floatingType);

		Item item = item(path, new SpecialFlowerBlockItem(block, spec.buildItemProps()));
		Item floatingItem = item(floatingPath, new SpecialFlowerBlockItem(floating, spec.buildItemProps()));
		entry.attachItems(item, floatingItem);

		flowerEntries.add(entry);
		return entry;
	}

	public <T extends Entity> EntityType<T> entity(String path, EntityType<T> type) {
		return register(Registries.ENTITY_TYPE, path, type);
	}

	public void entityAttributes(EntityType<? extends LivingEntity> type, Supplier<AttributeSupplier.Builder> builder) {
		entityAttributes.put(type, () -> builder.get().build());
	}

	public void entityAttributeSupplier(EntityType<? extends LivingEntity> type, Supplier<AttributeSupplier> supplier) {
		entityAttributes.put(type, supplier);
	}

	public <T> void bridge(ResourceKey<Registry<T>> key, Consumer<BiConsumer<T, ResourceLocation>> source) {
		bridges.computeIfAbsent(key, k -> new ArrayList<>()).add(event ->
				source.accept((value, rl) -> event.register(key, rl, () -> value)));
	}

	public void bridgeItems(Consumer<BiConsumer<Item, ResourceLocation>> source) {
		bridges.computeIfAbsent(Registries.ITEM, k -> new ArrayList<>()).add(event ->
				source.accept((item, rl) -> {
					addCreativeTabItem(item);
					event.register(Registries.ITEM, rl, () -> item);
				}));
	}

	public void onRegistry(ResourceKey<?> key, Runnable hook) {
		registryHooks.computeIfAbsent(key, k -> new ArrayList<>()).add(hook);
	}

	public void flowerPotPlant(ResourceLocation flowerId, Supplier<? extends Block> potted) {
		flowerPotPlants.put(flowerId, potted);
	}

	public <T extends Recipe<?>> RecipeType<T> recipeType(String path) {
		ResourceLocation rl = id(path);
		String name = rl.toString();
		return register(Registries.RECIPE_TYPE, rl, new RecipeType<>() {
			@Override
			public String toString() {
				return name;
			}
		});
	}

	public <T extends RecipeSerializer<?>> T recipeSerializer(String path, T serializer) {
		return register(Registries.RECIPE_SERIALIZER, path, serializer);
	}

	public <T extends MobEffect> T mobEffect(String path, T effect) {
		return register(Registries.MOB_EFFECT, path, effect);
	}

	public <T extends Brew> T brew(String path, T brew) {
		return register(BotaniaRegistries.BREWS, path, brew);
	}

	public SoundEvent sound(String path) {
		ResourceLocation rl = id(path);
		return register(Registries.SOUND_EVENT, rl, SoundEvent.createVariableRangeEvent(rl));
	}

	public <T extends Feature<?>> T feature(String path, T feature) {
		return register(Registries.FEATURE, path, feature);
	}

	public <T extends Enchantment> T enchantment(String path, T enchantment) {
		return register(Registries.ENCHANTMENT, path, enchantment);
	}

	public void creativeTab(Supplier<CreativeModeTab> tabSupplier) {
		if (creativeTabKey == null) {
			throw new IllegalStateException("No creative tab key declared for " + modId);
		}
		registerSupplier(Registries.CREATIVE_MODE_TAB, creativeTabKey.location(), tabSupplier);
	}

	public List<FlowerEntry<?>> flowerEntries() {
		return Collections.unmodifiableList(flowerEntries);
	}

	public void registerFlowerPots() {
		FlowerPotBlock flowerPot = (FlowerPotBlock) Blocks.FLOWER_POT;
		for (var entry : flowerPotPlants.entrySet()) {
			flowerPot.addPlant(entry.getKey(), entry.getValue());
		}
	}

	public void attach(IEventBus modBus) {
		modBus.addListener((RegisterEvent event) -> {
			if (!initialized) {
				initialized = true;
				for (Runnable hook : initHooks) {
					hook.run();
				}
			}
			ResourceKey<?> key = event.getRegistryKey();
			RegistryBucket<?> bucket = buckets.get(key);
			if (bucket != null) {
				bucket.flush(event);
			}
			List<Consumer<RegisterEvent>> bridgeList = bridges.remove(key);
			if (bridgeList != null) {
				for (Consumer<RegisterEvent> bridge : bridgeList) {
					bridge.accept(event);
				}
			}
			List<Runnable> hooks = registryHooks.remove(key);
			if (hooks != null) {
				for (Runnable hook : hooks) {
					hook.run();
				}
			}
		});
		if (creativeTabKey != null) {
			modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
				if (event.getTabKey() == creativeTabKey) {
					for (Item item : creativeTabItems) {
						if (item instanceof CustomCreativeTabContents cc) {
							cc.addToCreativeTab(item, event);
						} else if (item instanceof BlockItem bi && bi.getBlock() instanceof CustomCreativeTabContents cc) {
							cc.addToCreativeTab(item, event);
						} else {
							event.accept(item);
						}
					}
				}
			});
		}
		modBus.addListener((EntityAttributeCreationEvent event) -> {
			for (var entry : entityAttributes.entrySet()) {
				event.put(entry.getKey(), entry.getValue().get());
			}
		});
	}

	private static final class RegistryBucket<T> {
		private final ResourceKey<Registry<T>> key;
		private final Map<ResourceLocation, Supplier<? extends T>> entries = new LinkedHashMap<>();

		private RegistryBucket(ResourceKey<Registry<T>> key) {
			this.key = key;
		}

		private void put(ResourceLocation id, Supplier<? extends T> supplier) {
			if (entries.put(id, supplier) != null) {
				throw new IllegalArgumentException("Duplicate registration in " + key.location() + ": " + id);
			}
		}

		private void flush(RegisterEvent event) {
			for (var entry : entries.entrySet()) {
				event.register(key, entry.getKey(), () -> entry.getValue().get());
			}
		}
	}
}
