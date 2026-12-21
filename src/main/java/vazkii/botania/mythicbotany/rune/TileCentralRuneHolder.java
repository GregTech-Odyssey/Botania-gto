package vazkii.botania.mythicbotany.rune;

import com.mojang.datafixers.util.Either;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.apache.commons.lang3.tuple.MutableTriple;
import org.apache.commons.lang3.tuple.Pair;

import vazkii.botania.api.mana.ManaItemHandler;
import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.common.block.block_entity.BlockEntitySync;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.common.proxy.Proxy;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

public class TileCentralRuneHolder extends TileRuneHolder {
	private static final ResourceLocation MISSINGNO = new ResourceLocation("minecraft", "missingno");

	@Nullable
	private RuneRitualRecipe recipe;
	@Nullable
	private ResourceLocation recipeId;
	private int progress;
	private int transformId;
	private List<ItemStack> consumedStacks = new ArrayList<>();
	private CompoundTag specialNbt = new CompoundTag();

	public TileCentralRuneHolder(BlockPos pos, BlockState state) {
		this(MythicBotanyBlockEntities.CENTRAL_RUNE_HOLDER, pos, state);
	}

	public TileCentralRuneHolder(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public static void commonTick(Level level, BlockPos pos, BlockState state, TileCentralRuneHolder self) {
		self.tick();
	}

	public void tick() {
		if (this.level == null) {
			return;
		}
		if (this.recipeId != null) {
			if (this.recipe == null || !this.recipeId.equals(this.recipe.getId())) {
				Recipe<?> foundRecipe = this.level.getRecipeManager().byKey(this.recipeId).orElse(null);
				if (foundRecipe instanceof RuneRitualRecipe ritual) {
					this.recipe = ritual;
					this.recipeId = ritual.getId();
					this.setChanged();
					this.syncToClients();
				} else {
					this.recipeId = null;
				}
			}
		}
		if (!this.level.isClientSide) {
			if (this.recipe != null) {
				if (!RuneRitualMatcher.recipeValid(this.level, this.worldPosition, this.getInventory().getStackInSlot(0), this.recipe, this.transformId)) {
					this.cancelRecipe();
				} else {
					if (this.progress == 0) {
						this.syncToClients();
					}
					this.progress += 1;
					if (this.progress >= this.recipe.getTicks()) {
						completeRitual();
					} else {
						RuneRitualMatcher.updateRuneHolders(this.level, this.worldPosition, this, this.recipe, this.transformId, this.progress / (double) this.recipe.getTicks(), false);
					}
				}
				this.setChanged();
			} else if (this.recipeId != null || this.progress != 0 || this.transformId != 0 || !this.consumedStacks.isEmpty() || !this.specialNbt.isEmpty()) {
				this.recipeId = null;
				this.progress = 0;
				this.transformId = 0;
				if (!this.consumedStacks.isEmpty()) {
					this.consumedStacks = new ArrayList<>();
				}
				this.specialNbt = new CompoundTag();
				this.setChanged();
				this.syncToClients();
			}
		} else if (this.recipe != null && this.progress < this.recipe.getTicks() && this.progress > 0) {
			this.progress += 1;
			double progressScaled = this.progress / (double) this.recipe.getTicks();
			RuneRitualMatcher.updateRuneHolders(this.level, this.worldPosition, this, this.recipe, this.transformId, progressScaled, false);
			if (this.progress == this.recipe.getTicks() - 1) {
				this.level.addParticle(ParticleTypes.FLASH, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.45, this.worldPosition.getZ() + 0.5, 0, 0, 0);
			} else if (this.progress < this.recipe.getTicks() - 2) {
				progressScaled = Math.max(0, (this.progress - 2) / (double) this.recipe.getTicks());
				for (RuneRitualRecipe.RunePosition rune : this.recipe.getRunes()) {
					BlockEntity runeHolderBE = this.level.getBlockEntity(this.worldPosition.offset(rune.getX(this.transformId), 0, rune.getZ(this.transformId)));
					if (runeHolderBE instanceof TileRuneHolder holder) {
						ItemStack stack = holder.getInventory().getStackInSlot(0);
						if (!stack.isEmpty()) {
							double x = rune.getX(this.transformId) * (1 - progressScaled);
							double y = Math.sin(progressScaled * Math.PI);
							double z = rune.getZ(this.transformId) * (1 - progressScaled);
							double xr = (this.level.random.nextDouble() * 0.6) - 0.3;
							double yr = (this.level.random.nextDouble() * 0.6) - 0.3;
							double zr = (this.level.random.nextDouble() * 0.6) - 0.3;
							Proxy.INSTANCE.addParticleForceNear(this.level, RuneRitualMatcher.particleFor(stack.getItem()),
									this.worldPosition.getX() + 0.5 + x + xr,
									this.worldPosition.getY() + 0.25 + y + yr,
									this.worldPosition.getZ() + 0.5 + z + zr,
									0, 0, 0);
						}
					}
				}
			}
		}
	}

	private void completeRitual() {
		Objects.requireNonNull(this.level);
		RuneRitualRecipe recipeCopy = Objects.requireNonNull(this.recipe);
		this.getInventory().setStackInSlot(0, ItemStack.EMPTY);
		for (ItemStack result : recipeCopy.getOutputs()) {
			ItemEntity ie = new ItemEntity(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, result.copy());
			ie.setPickUpDelay(40);
			ie.setGlowingTag(true);
			this.level.addFreshEntity(ie);
		}
		for (RuneRitualRecipe.RunePosition rune : recipeCopy.getRunes()) {
			BlockPos runePos = this.worldPosition.offset(rune.getX(this.transformId), 0, rune.getZ(this.transformId));
			BlockState state = this.level.getBlockState(runePos);
			if (state.getBlock() == MythicBotanyBlocks.runeHolder && this.level.getBlockEntity(runePos) instanceof TileRuneHolder tile) {
				tile.setTarget(null, 0, true);
				ItemStack runeStack = tile.getInventory().getStackInSlot(0);
				tile.getInventory().setStackInSlot(0, ItemStack.EMPTY);
				if (!rune.isConsumed() && !runeStack.isEmpty()) {
					ItemEntity ie = new ItemEntity(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, runeStack);
					this.level.addFreshEntity(ie);
				}
			}
		}
		this.recipe = null;
		this.recipeId = null;
		this.progress = 0;
		this.transformId = 0;
		List<ItemStack> consumedStacksCopy = this.consumedStacks;
		this.consumedStacks = new ArrayList<>();
		this.specialNbt = new CompoundTag();
		if (recipeCopy.getSpecialOutput() != null) {
			recipeCopy.getSpecialOutput().apply(this.level, this.worldPosition, consumedStacksCopy);
		}
		this.syncToClients();
	}

	public void tryStartRitual(Player player) {
		this.tryStartRitual(
				player::sendSystemMessage,
				mana -> ManaItemHandler.instance().requestManaExact(new ItemStack(Items.COBBLESTONE), player, mana, false),
				mana -> ManaItemHandler.instance().requestManaExact(new ItemStack(Items.COBBLESTONE), player, mana, true)
		);
	}

	public void tryStartRitual(Consumer<Component> messages, Function<Integer, Boolean> manaBest, Consumer<Integer> manaRequest) {
		if (this.recipe != null) {
			messages.accept(Component.translatable("message.mythicbotany.ritual_running").withStyle(ChatFormatting.GRAY));
		} else {
			Pair<RuneRitualRecipe, Integer> match = this.level == null ? null : RuneRitualMatcher.findRecipe(this.level, this.worldPosition, this.getInventory().getStackInSlot(0));
			if (match == null) {
				messages.accept(Component.translatable("message.mythicbotany.ritual_wrong_shape").withStyle(ChatFormatting.GRAY));
			} else {
				this.tryStart(match.getLeft(), match.getRight(), messages, manaBest, manaRequest);
			}
		}
	}

	private void tryStart(RuneRitualRecipe recipe, int transform, Consumer<Component> messages, Function<Integer, Boolean> manaBest, Consumer<Integer> manaRequest) {
		if (recipe.getMana() > 0 && !manaBest.apply(recipe.getMana())) {
			messages.accept(Component.translatable("message.mythicbotany.ritual_less_mana").withStyle(ChatFormatting.GRAY));
			return;
		}
		Vec3 center = new Vec3(this.worldPosition.getX() + 0.5, this.worldPosition.getY(), this.worldPosition.getZ() + 0.5);
		AABB aabb = new AABB(center, center).inflate(2);
		List<ItemEntity> inputs = Objects.requireNonNull(this.level).getEntities(EntityType.ITEM, aabb, e -> true);
		List<MutableTriple<ItemEntity, ItemStack, Integer>> stacks = inputs.stream()
				.map(e -> MutableTriple.of(e, e.getItem(), e.getItem().getCount()))
				.filter(t -> !t.getMiddle().isEmpty()).toList();
		List<ItemStack> consumedStacks = new ArrayList<>();
		ingredientLoop:
		for (Ingredient ingr : recipe.getInputs()) {
			for (MutableTriple<ItemEntity, ItemStack, Integer> triple : stacks) {
				if (triple.getRight() > 0 && ingr.test(triple.getMiddle())) {
					ItemStack copy = triple.getMiddle().copy();
					copy.setCount(1);
					consumedStacks.add(copy);
					triple.setRight(triple.getRight() - 1);
					continue ingredientLoop;
				}
			}
			messages.accept(Component.translatable("message.mythicbotany.ritual_wrong_items").withStyle(ChatFormatting.GRAY));
			return;
		}
		if (recipe.getSpecialInput() != null) {
			Either<MutableComponent, CompoundTag> result = recipe.getSpecialInput().apply(this.level, this.worldPosition, recipe);
			Optional<MutableComponent> tc = result.left();
			if (tc.isPresent()) {
				messages.accept(tc.get().withStyle(ChatFormatting.GRAY));
				return;
			}
			result.ifRight(nbt -> this.specialNbt = nbt);
		}
		manaRequest.accept(recipe.getMana());
		for (MutableTriple<ItemEntity, ItemStack, Integer> triple : stacks) {
			ItemStack stack = triple.getMiddle();
			stack.setCount(triple.getRight());
			triple.getLeft().setItem(stack);
		}
		this.recipe = recipe;
		this.recipeId = recipe.getId();
		this.progress = 0;
		this.transformId = transform;
		this.consumedStacks = consumedStacks;
		this.setChanged();
		this.syncToClients();
	}

	public void cancelRecipe() {
		if (this.level != null && this.recipe != null) {
			RuneRitualMatcher.updateRuneHolders(this.level, this.worldPosition, this, this.recipe, this.transformId, 0, true);
			for (ItemStack stack : this.consumedStacks) {
				ItemEntity ie = new ItemEntity(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, stack);
				this.level.addFreshEntity(ie);
			}
			if (this.recipe.getSpecialInput() != null) {
				this.recipe.getSpecialInput().cancel(this.level, this.worldPosition, this.recipe, this.specialNbt);
			}
			this.recipe = null;
			this.recipeId = null;
			this.progress = 0;
			this.transformId = 0;
			this.consumedStacks = new ArrayList<>();
			this.specialNbt = new CompoundTag();
			this.setChanged();
			this.syncToClients();
		}
	}

	@Override
	public void readPacketNBT(CompoundTag nbt) {
		super.readPacketNBT(nbt);
		ResourceLocation id = nbt.contains("recipe", Tag.TAG_STRING) ? ResourceLocation.tryParse(nbt.getString("recipe")) : null;
		this.recipeId = id == null || MISSINGNO.equals(id) ? null : id;
		this.progress = nbt.getInt("progress");
		this.transformId = nbt.getInt("transform");
	}

	@Override
	public void writePacketNBT(CompoundTag nbt) {
		super.writePacketNBT(nbt);
		nbt.putString("recipe", (this.recipe == null ? MISSINGNO : this.recipe.getId()).toString());
		nbt.putInt("progress", this.progress);
		nbt.putInt("transform", this.transformId);
	}

	@Override
	public void load(@Nonnull CompoundTag nbt) {
		super.load(nbt);
		if (!BlockEntitySync.isFullSync(nbt)) {
			if (nbt.contains("Consumed", Tag.TAG_LIST)) {
				ListTag consumed = nbt.getList("Consumed", Tag.TAG_COMPOUND);
				this.consumedStacks = new ArrayList<>();
				for (int i = 0; i < consumed.size(); i++) {
					ItemStack stack = ItemStack.of(consumed.getCompound(i));
					if (!stack.isEmpty()) {
						this.consumedStacks.add(stack);
					}
				}
			} else {
				this.consumedStacks = new ArrayList<>();
			}
			this.specialNbt = nbt.getCompound("SpecialInputData").copy();
		}
	}

	@Override
	public void saveAdditional(@Nonnull CompoundTag nbt) {
		super.saveAdditional(nbt);
		ListTag consumed = new ListTag();
		for (ItemStack stack : this.consumedStacks) {
			consumed.add(stack.serializeNBT());
		}
		nbt.put("Consumed", consumed);
		nbt.put("SpecialInputData", this.specialNbt.copy());
	}
}
