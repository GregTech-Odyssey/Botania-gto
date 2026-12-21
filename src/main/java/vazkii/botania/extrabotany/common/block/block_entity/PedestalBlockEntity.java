package vazkii.botania.extrabotany.common.block.block_entity;
import vazkii.botania.common.block.block_entity.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.block.block_entity.ExposedSimpleInventoryBlockEntity;
import vazkii.botania.common.crafting.ExtraBotanyRecipeTypes;
import vazkii.botania.common.helper.PlayerHelper;
import vazkii.botania.extrabotany.api.block.Pedestal;
import vazkii.botania.extrabotany.api.item.NatureEnergyItem;
import vazkii.botania.extrabotany.api.recipe.PedestalRecipe;
import vazkii.botania.extrabotany.common.block.PedestalBlock;
import vazkii.botania.extrabotany.common.lib.LibAdvancementNames;
import vazkii.patchouli.api.IMultiblock;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static vazkii.botania.extrabotany.common.lib.ResourceLocationHelper.prefix;

public class PedestalBlockEntity extends ExposedSimpleInventoryBlockEntity implements Pedestal {
	public static final BlockPos[] POOL_LOCATIONS = PedestalStructure.POOL_LOCATIONS;
	public static final Supplier<IMultiblock> TIER_1_PATCHOULI = PedestalStructure.TIER_1_PATCHOULI;
	public static final Supplier<IMultiblock> TIER_2_PATCHOULI = PedestalStructure.TIER_2_PATCHOULI;

	public final int FINISH_CRAFT_STRIKE_FLAG = -1;
	public int tickCount;
	private int strikes;
	private int tier;
	private boolean dirtySync;
	private Map<ItemStack, ItemFrame> automaticHammers = new HashMap<>();

	public PedestalBlockEntity(BlockPos pos, BlockState state) {
		this(ExtraBotanyBlockEntities.PEDESTAL, pos, state);
	}

	public PedestalBlockEntity(BlockEntityType<? extends PedestalBlockEntity> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.setStrikes(0);
	}

	@Override
	protected SimpleContainer createItemHandler() {
		return new SimpleContainer(1) {
			@Override
			public int getMaxStackSize() {
				return 1;
			}
		};
	}

	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (hand == InteractionHand.OFF_HAND) {
			return InteractionResult.PASS;
		}

		List<Function<Void, Map.Entry<InteractionResult, Boolean>>> handlers = Arrays.asList(
				(Void v) -> handleExtractFinishItem(state, world, pos, player, hand, hit),
				(Void v) -> handleSmashNew(state, world, pos, player, hand, hit),
				(Void v) -> handleReversePlaceItem(state, world, pos, player, hand, hit),
				(Void v) -> handlePlaceItemNew(state, world, pos, player, hand, hit)
		);
		Map.Entry<InteractionResult, Boolean> result = new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME, false);

		for (var handler : handlers) {
			result = handler.apply(null);

			if (result.getKey() != InteractionResult.CONSUME) {
				break;
			}
		}
		player.swing(result.getValue() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);

		return result.getKey();
	}

	public Map.Entry<InteractionResult, Boolean> handleExtractFinishItem(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!isEmpty() && strikes == FINISH_CRAFT_STRIKE_FLAG) {
			ItemStack stack = extractPedestal();
			if (player.addItem(stack)) {
				playSound();
			} else {
				Containers.dropItemStack(world, player.getX(), player.getY(), player.getZ(), stack);
			}
			return new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME_PARTIAL, false);
		}
		return new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME, false);
	}

	public Map.Entry<InteractionResult, Boolean> handleSmashNew(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		boolean swingOffHand = false;

		if (!isEmpty()) {
			ItemStack mainHandItem = player.getMainHandItem();
			ItemStack offHandItem = player.getOffhandItem();

			boolean denyInteraction = false;

			for (Recipe<?> r : ExtraBotanyRecipeTypes.getRecipes(level, ExtraBotanyRecipeTypes.PEDESTAL_SMASH_TYPE).values()) {
				if (!(r instanceof PedestalRecipe recipe)) {
					continue;
				}
				if (!recipe.getSmashTools().test(mainHandItem) && !recipe.getSmashTools().test(offHandItem)) {
					continue;
				} else {
					denyInteraction = true;
				}

				if (!recipe.getInput().test(this.getItem())) {
					continue;
				}

				ItemStack smashTools = null;
				if (recipe.getSmashTools().test(mainHandItem)) {
					smashTools = mainHandItem;
				} else if (recipe.getSmashTools().test(offHandItem)) {
					smashTools = offHandItem;
					swingOffHand = true;
				}
				boolean finalSwingOffHand = swingOffHand;

				//TODO 过于OP暂未启用
				/*
				* 时运：经验加成
				* 效率：击打次数加成
				* 经验修补：自动化自我修复
				* */
				int expBoost = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, smashTools);
				int efficiency = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, smashTools);

				smashTools.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(finalSwingOffHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND));

				this.strikes += 1 /*+ efficiency*/;
				if (!level.isClientSide()) {
					PlayerHelper.grantCriterion((ServerPlayer) player, prefix("main/" + LibAdvancementNames.GOODTEK), "code_triggered");
				}

				if (strikes > 0 && strikes < recipe.getStrike()) {
					level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.PLAYERS, .8f,
							((player.level().random.nextFloat() - player.level().random.nextFloat()) * .7f + 1) * 2);
					continue;
				}

				ItemStack output = recipe.getOutput().copy();
				this.setItem(output);
				level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, .8F,
						((player.level().random.nextFloat() - player.level().random.nextFloat()) * .7f + 1) * 2);
				if (!level.isClientSide()) {

					createExperience((ServerLevel) level, player.position(), recipe.getExp() /* * expBoost*/);
				}
				strikes = FINISH_CRAFT_STRIKE_FLAG;
				break;
			}

			return denyInteraction ? new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME_PARTIAL, swingOffHand) : new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME, swingOffHand);
		}

		return new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME, swingOffHand);
	}

	public Map.Entry<InteractionResult, Boolean> handleReversePlaceItem(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		boolean swingOffHand = false;
		if (isEmpty()) {
			boolean reversePriority = false;
			ItemStack mainHandItem = player.getMainHandItem();
			if (!mainHandItem.isEmpty()) {
				for (Recipe<?> r : ExtraBotanyRecipeTypes.getRecipes(level, ExtraBotanyRecipeTypes.PEDESTAL_SMASH_TYPE).values()) {
					if (!(r instanceof PedestalRecipe recipe)) {
						continue;
					}
					if (recipe.getSmashTools().test(mainHandItem)) {
						reversePriority = true;
						break;
					}
				}
			}
			if (reversePriority) {
				ItemStack offHandItem = player.getOffhandItem();

				if (!offHandItem.isEmpty()) {
					insertPedestal(offHandItem);
					playSound();
					swingOffHand = true;
				} else if (!mainHandItem.isEmpty()) {
					insertPedestal(mainHandItem);
					playSound();
				}

				return new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME_PARTIAL, swingOffHand);
			}
		}
		return new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME, swingOffHand);
	}

	public Map.Entry<InteractionResult, Boolean> handlePlaceItemNew(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		boolean swingOffHand = false;
		if (isEmpty()) {
			ItemStack mainHandItem = player.getMainHandItem();
			ItemStack offHandItem = player.getOffhandItem();

			if (!mainHandItem.isEmpty()) {
				insertPedestal(mainHandItem);
				playSound();
			} else if (!offHandItem.isEmpty()) {
				insertPedestal(offHandItem);
				playSound();
				swingOffHand = true;
			}
		} else {
			ItemStack stack = extractPedestal();
			if (player.addItem(stack)) {
				playSound();
			} else {
				Containers.dropItemStack(world, player.getX(), player.getY(), player.getZ(), stack);
			}
		}
		return new AbstractMap.SimpleEntry<>(InteractionResult.CONSUME, swingOffHand);
	}

	private void playSound() {
		level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, .2f,
				((level.random.nextFloat() - level.random.nextFloat()) * .7f + 1) * 2);
	}

	private static void createExperience(ServerLevel world, Vec3 pos, int amount) {
		ExperienceOrb.award(world, pos, amount);
	}

	public void insertPedestal(ItemStack itemStack) {
		ItemStack stack = itemStack.split(1);
		this.setItem(stack);
	}

	public ItemStack extractPedestal() {
		ItemStack stack = getItem().copy();
		this.setItem(ItemStack.EMPTY);
		return stack;
	}

	@Override
	public ItemStack getItem() {
		return getItem(0);
	}

	@Override
	public void setItem(ItemStack itemStack) {
		setItem(0, itemStack);
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		this.setStrikes(0);

		BlockState state = getBlockState();

		this.level.blockEvent(getBlockPos(), state.getBlock(), 0, 0);
		this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));

		this.level.setBlock(getBlockPos(), state.setValue(PedestalBlock.HAS_ITEM, !stack.isEmpty()), 3);

		super.setItem(index, stack);

		this.markUpdated();
	}

	@Override
	public boolean stillValid(Player player) {
		return false;
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		this.setStrikes(0);

		BlockState state = getBlockState();

		this.level.blockEvent(getBlockPos(), state.getBlock(), 0, 0);
		this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));

		this.level.setBlock(getBlockPos(), state.setValue(PedestalBlock.HAS_ITEM, false), 3);

		ItemStack superItemStack = super.removeItem(index, count);
		this.markUpdated();
		return superItemStack;
	}

	private void markUpdated() {
		this.setChanged();
		this.syncToClients();
	}

	//TODO 精神燃料自动化
	public static void serverTick(Level level, BlockPos pos, BlockState state, PedestalBlockEntity self) {
		//Lazy
		if (self.tickCount % (20 * 5) == 0) {
			self.updateTier();
		}

		boolean charged = false;
		var natureItem = NatureEnergyItem.find(self.getItem());
		if (natureItem != null) {
			//Hot
			if (self.tickCount % 20 == 0) {
				self.updateTier();
			}

			int chargeAmount = self.getChargeAmount();
			if (chargeAmount > 0) {
				long before = natureItem.getEnergy();
				natureItem.addEnergy(chargeAmount);
				if (natureItem.getEnergy() != before) {
					charged = true;
					self.setChanged();
					self.dirtySync = true;
				}
				WispParticleData data = WispParticleData.wisp(0.5F, 0.15F, 0.8F, 0.15F);
				((ServerLevel) level).sendParticles(data, pos.getX() + 0.5F, pos.getY() + 1.1F, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
			}
		}

		if (self.dirtySync && (!charged || self.tickCount % 10 == 0)) {
			self.dirtySync = false;
			self.syncToClients();
		}

		if (self.tickCount % 20 == 0) {
			int lastHammers = self.automaticHammers.size();
			self.updateAutomaticHammers();
			if (lastHammers != self.automaticHammers.size() && self.automaticHammers.size() == 4) {
				Player nearestPlayer = level.getNearestPlayer(
						pos.getX(), pos.getY(), pos.getZ(),
						10, false
				);
				if (nearestPlayer != null) {
					PlayerHelper.grantCriterion((ServerPlayer) nearestPlayer, prefix("main/" + LibAdvancementNames.KURUKURU), "code_triggered");
				}
			}
		}

		if (self.tickCount % 10 == 0 && !self.isEmpty()) {
			for (ItemStack hammer : self.automaticHammers.keySet()) {
				ItemFrame frame = self.automaticHammers.get(hammer);
				if (frame == null || !frame.isAlive()) {
					continue;
				}
				if (self.tryAutoSmash(hammer)) {
					self.markUpdated();
					break;
				}
			}
		}

		self.tickCount++;
	}

	public int getChargeAmount() {
		return PedestalStructure.collectChargeAmount(getLevel(), getBlockPos(), getTier());
	}

	public void updateTier() {
		setTier(PedestalStructure.detectTier(getLevel(), getBlockPos()));
	}

	public void setTier(int tier) {
		this.tier = tier;
	}

	@Override
	public int getTier() {
		return this.tier;
	}

	public static void clientTick(Level level, BlockPos worldPosition, BlockState state, PedestalBlockEntity self) {
		self.tickCount++;
	}

	public boolean tryAutoSmash(ItemStack hammer) {
		for (Recipe<?> r : ExtraBotanyRecipeTypes.getRecipes(level, ExtraBotanyRecipeTypes.PEDESTAL_SMASH_TYPE).values()) {
			if (!(r instanceof PedestalRecipe recipe)) {
				continue;
			}
			if (!recipe.getSmashTools().test(hammer)) {
				continue;
			}
			if (!recipe.getInput().test(this.getItem())) {
				if (ItemStack.isSameItemSameTags(recipe.getOutput(), this.getItem())) {
					return false;
				}
				continue;
			}

			int expBoost = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, hammer);
			int efficiency = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, hammer);

			if (hammer.isDamageableItem() && hammer.hurt(1, level.random, null)) {
				automaticHammers.get(hammer).setItem(ItemStack.EMPTY);
			}

			this.strikes += 1 /*+ efficiency*/;
			if (strikes > 0 && strikes < recipe.getStrike()) {
				level.playSound(null, worldPosition, SoundEvents.STONE_HIT, SoundSource.BLOCKS, .8f,
						((level.random.nextFloat() - level.random.nextFloat()) * .7f + 1) * 2);
				return true;
			}

			ItemStack output = recipe.getOutput().copy();
			this.setItem(output);
			level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, .8F,
					((level.random.nextFloat() - level.random.nextFloat()) * .7f + 1) * 2);
			strikes = FINISH_CRAFT_STRIKE_FLAG;

			//Mending
			/*
			int exp = recipe.getExp() * expBoost;
			if (hammer != null && !hammer.isEmpty() && hammer.isDamageableItem()) {
				int mendingLevel = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.MENDING, hammer);
			
				if (mendingLevel > 0 && exp > 0) {
					int repairAmount = Math.min(exp * 2, hammer.getDamageValue());
					hammer.setDamageValue(hammer.getDamageValue() - repairAmount);
				}
			}
			
			*/

			return true;
		}
		return false;
	}

	public Map<ItemStack, ItemFrame> getPerhapsHammers() {
		return level.getEntitiesOfClass(ItemFrame.class,
				new AABB(worldPosition).inflate(2.0)
		).stream()
				.filter(frame -> frame.getPos().relative(frame.getDirection().getOpposite()).equals(worldPosition))
				.filter(itemFrame -> !itemFrame.getItem().isEmpty())
				.collect(Collectors.toMap(ItemFrame::getItem, itemFrame -> itemFrame, (oldFrame, newFrame) -> newFrame));
	}

	public void updateAutomaticHammers() {
		this.automaticHammers = getPerhapsHammers();
		if (this.automaticHammers == null) {
			this.automaticHammers = new HashMap<>();
		}
	}

	@Override
	public int getStrikes() {
		return strikes;
	}

	@Override
	public void setStrikes(int strikes) {
		this.strikes = strikes;
	}

	@Override
	public void readPacketNBT(CompoundTag tag) {
		super.readPacketNBT(tag);
		this.setStrikes(tag.getInt("strikes"));
	}

	@Override
	public void writePacketNBT(CompoundTag tag) {
		super.writePacketNBT(tag);
		tag.putInt("strikes", strikes);
	}

	public int getAnalogOutputSignal() {
		return this.strikes == FINISH_CRAFT_STRIKE_FLAG ? 15 : 0;
	}

	@Override
	public boolean canPlaceItemThroughFace(int i, ItemStack itemStack, @Nullable Direction direction) {
		return this.getItem().isEmpty();
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
		return this.strikes == FINISH_CRAFT_STRIKE_FLAG;
	}

	//TODO 活石祭坛HUD
	public static class HUD {

	}
}
