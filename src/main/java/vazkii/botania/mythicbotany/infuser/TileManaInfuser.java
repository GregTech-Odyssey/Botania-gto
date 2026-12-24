package vazkii.botania.mythicbotany.infuser;

import com.google.common.base.Predicates;
import com.gto.datasynclib.annotations.SyncToClient;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import org.apache.commons.lang3.tuple.Pair;

import vazkii.botania.api.mana.ManaPool;
import vazkii.botania.api.mana.ManaReceiver;
import vazkii.botania.api.mana.spark.ManaSpark;
import vazkii.botania.api.mana.spark.SparkAttachable;
import vazkii.botania.api.mana.spark.SparkHelper;
import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntity;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.common.handler.BotaniaSounds;
import vazkii.botania.common.proxy.Proxy;
import vazkii.botania.mythicbotany.MythicBotany;

import javax.annotation.Nullable;

import java.util.List;
import java.util.stream.Collectors;

public class TileManaInfuser extends BotaniaBlockEntity implements SparkAttachable, ManaReceiver {
	private static final int CRAFT_EFFECT_EVENT = 0;

	@SyncToClient
	private int mana;
	@Nullable
	private transient InfuserRecipe recipe;
	@Nullable
	private ItemStack output;

	@SyncToClient
	private int maxMana;
	@SyncToClient
	private int fromColor = -1;
	@SyncToClient
	private int toColor = -1;

	public TileManaInfuser(BlockPos pos, BlockState state) {
		this(MythicBotanyBlockEntities.MANA_INFUSER, pos, state);
	}

	public TileManaInfuser(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	protected boolean syncsByFields() {
		return true;
	}

	public static void commonTick(Level level, BlockPos pos, BlockState state, TileManaInfuser self) {
		self.tick();
	}

	public void tick() {
		if (this.level == null) {
			return;
		}
		if (this.level.isClientSide) {
			if (this.mana > 0 && this.maxMana > 0 && this.fromColor >= 0 && this.toColor >= 0) {
				spawnProgressParticles(this.level, this.worldPosition, this.mana / (double) this.maxMana, this.fromColor, this.toColor);
			}
			return;
		}
		if (!this.hasValidPlatform()) {
			if (this.recipe != null || this.mana != 0 || this.maxMana != 0 || this.output != null) {
				this.recipe = null;
				this.fromColor = -1;
				this.toColor = -1;
				this.mana = 0;
				this.maxMana = 0;
				this.output = null;
				this.setChanged();
				this.syncToClients();
			}
			return;
		}

		List<ItemEntity> items = this.getItems();
		items.forEach(MythicBotany.getNetwork()::setItemMagnetImmune);
		List<ItemStack> stacks = items.stream().map(ItemEntity::getItem).collect(Collectors.toList());
		if (this.recipe != null && this.output != null) {
			if (this.recipe.result(stacks).isEmpty()) {
				this.recipe = null;
				this.fromColor = -1;
				this.toColor = -1;
				this.maxMana = 0;
				this.output = null;
				this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
				this.setChanged();
				this.syncToClients();
			} else if (this.mana >= this.recipe.getManaUsage()) {
				int finishColor = this.recipe.toColor();
				this.recipe = null;
				this.fromColor = -1;
				this.toColor = -1;
				this.mana = 0;
				this.maxMana = 0;
				this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
				items.forEach(ie -> ie.remove(Entity.RemovalReason.DISCARDED));
				ItemEntity outItem = new ItemEntity(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, this.output);
				this.level.addFreshEntity(outItem);
				this.level.playSound(null, outItem.getX(), outItem.getY(), outItem.getZ(), BotaniaSounds.terrasteelCraft, SoundSource.BLOCKS, 1F, 1F);
				this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), CRAFT_EFFECT_EVENT, finishColor);
				this.output = null;
				this.setChanged();
				this.syncToClients();
			}
		} else {
			Pair<InfuserRecipe, ItemStack> match = InfuserRecipe.getOutput(this.level, stacks);
			if (match != null) {
				this.recipe = match.getLeft();
				this.mana = Mth.clamp(this.mana, 0, this.recipe.getManaUsage());
				this.maxMana = this.recipe.getManaUsage();
				this.fromColor = this.recipe.fromColor();
				this.toColor = this.recipe.toColor();
				this.output = match.getRight();
				this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
				this.setChanged();
				this.syncToClients();
			} else if (this.recipe != null || this.output != null) {
				this.recipe = null;
				this.fromColor = -1;
				this.toColor = -1;
				this.maxMana = 0;
				this.output = null;
				this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
				this.setChanged();
				this.syncToClients();
			}
		}

		if (this.recipe != null) {
			this.receiveManaFromSparks();
		}
	}

	@Override
	public boolean triggerEvent(int event, int param) {
		if (event == CRAFT_EFFECT_EVENT) {
			if (this.level != null && this.level.isClientSide) {
				float r = ((param >> 16) & 0xFF) / 255F;
				float g = ((param >> 8) & 0xFF) / 255F;
				float b = (param & 0xFF) / 255F;
				for (int j = 0; j < 15; j++) {
					WispParticleData data = WispParticleData.wisp((float) Math.random() * 0.15F + 0.15F, r, g, b);
					Proxy.INSTANCE.addParticleForceNear(this.level, data,
							this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5,
							(float) (Math.random() - 0.5F) * 0.125F, (float) (Math.random() - 0.5F) * 0.125F, (float) (Math.random() - 0.5F) * 0.125F);
				}
			}
			return true;
		}
		return super.triggerEvent(event, param);
	}

	private static void spawnProgressParticles(Level level, BlockPos pos, double progress, int fromColor, int toColor) {
		int ticks = (int) (100.0 * progress);
		int totalSpiritCount = 3;
		double tickIncrement = 360D / totalSpiritCount;
		int speed = 5;
		double wticks = ticks * speed - tickIncrement;
		double r = Math.sin((ticks - 100) / 10D) * 2;
		double g = Math.sin(wticks * Math.PI / 180 * 0.55);

		float fromR = ((fromColor >> 16) & 0xFF) / 255f;
		float fromG = ((fromColor >> 8) & 0xFF) / 255f;
		float fromB = (fromColor & 0xFF) / 255f;
		float toR = ((toColor >> 16) & 0xFF) / 255f;
		float toG = ((toColor >> 8) & 0xFF) / 255f;
		float toB = (toColor & 0xFF) / 255f;
		float cr = fromR + ((toR - fromR) * (float) progress);
		float cg = fromG + ((toG - fromG) * (float) progress);
		float cb = fromB + ((toB - fromB) * (float) progress);

		for (int i = 0; i < totalSpiritCount; i++) {
			double x = pos.getX() + Math.sin(wticks * Math.PI / 180) * r + 0.5;
			double y = pos.getY() + 0.25 + Math.abs(r) * 0.7;
			double z = pos.getZ() + Math.cos(wticks * Math.PI / 180) * r + 0.5;
			wticks += tickIncrement;

			WispParticleData data = WispParticleData.wisp(0.85F, cr, cg, cb, 0.25F);
			Proxy.INSTANCE.addParticleForceNear(level, data, x, y, z, 0, (float) (-g * 0.05), 0);
			data = WispParticleData.wisp((float) Math.random() * 0.1F + 0.1F, cr, cg, cb, 0.9F);
			Proxy.INSTANCE.addParticleForceNear(level, data, x, y, z,
					(float) (Math.random() - 0.5) * 0.05F, (float) (Math.random() - 0.5) * 0.05F, (float) (Math.random() - 0.5) * 0.05F);
		}
	}

	private List<ItemEntity> getItems() {
		return this.level.getEntitiesOfClass(ItemEntity.class, new AABB(this.worldPosition, this.worldPosition.offset(1, 1, 1)));
	}

	private boolean hasValidPlatform() {
		BlockPos center = this.worldPosition.below();
		return this.level.getBlockState(center).getBlock() == BotaniaBlocks.shimmerrock
				&& this.level.getBlockState(center.north().west()).getBlock() == BotaniaBlocks.shimmerrock
				&& this.level.getBlockState(center.north().east()).getBlock() == BotaniaBlocks.shimmerrock
				&& this.level.getBlockState(center.south().west()).getBlock() == BotaniaBlocks.shimmerrock
				&& this.level.getBlockState(center.south().east()).getBlock() == BotaniaBlocks.shimmerrock
				&& this.level.getBlockState(center.north()).getBlock() == Blocks.GOLD_BLOCK
				&& this.level.getBlockState(center.east()).getBlock() == Blocks.GOLD_BLOCK
				&& this.level.getBlockState(center.south()).getBlock() == Blocks.GOLD_BLOCK
				&& this.level.getBlockState(center.west()).getBlock() == Blocks.GOLD_BLOCK;
	}

	private void receiveManaFromSparks() {
		ManaSpark spark = this.getAttachedSpark();
		if (this.level != null && spark != null) {
			var otherSparks = SparkHelper.getSparksAround(this.level, this.getBlockPos().getX() + 0.5, this.getBlockPos().getY() + 0.5, this.getBlockPos().getZ() + 0.5, spark.getNetwork());
			for (var otherSpark : otherSparks) {
				if (spark != otherSpark && otherSpark.getAttachedManaReceiver() instanceof ManaPool) {
					otherSpark.registerTransfer(spark);
				}
			}
		}
	}

	@Override
	public boolean canAttachSpark(ItemStack itemStack) {
		return true;
	}

	@Override
	public int getAvailableSpaceForMana() {
		return this.recipe != null ? Math.max(0, this.recipe.getManaUsage() - this.mana) : 0;
	}

	@Override
	public ManaSpark getAttachedSpark() {
		if (this.level == null) {
			return null;
		}
		List<Entity> sparks = this.level.getEntitiesOfClass(Entity.class, new AABB(this.worldPosition.above(), this.worldPosition.above().offset(1, 1, 1)), Predicates.instanceOf(ManaSpark.class));
		if (sparks.size() == 1) {
			return (ManaSpark) sparks.get(0);
		}
		return null;
	}

	@Override
	public boolean areIncomingTranfersDone() {
		return this.recipe == null;
	}

	@Override
	public boolean isFull() {
		return this.recipe == null || this.mana >= this.recipe.getManaUsage();
	}

	@Override
	public void receiveMana(int mana) {
		if (this.recipe != null) {
			int next = Mth.clamp(this.mana + mana, 0, this.recipe.getManaUsage());
			if (next != this.mana) {
				this.mana = next;
				this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
				this.setChanged();
				this.syncToClients();
			}
		}
	}

	@Override
	public Level getManaReceiverLevel() {
		return this.getLevel();
	}

	@Override
	public BlockPos getManaReceiverPos() {
		return this.getBlockPos();
	}

	@Override
	public boolean canReceiveManaFromBursts() {
		return this.recipe != null;
	}

	@Override
	public int getCurrentMana() {
		return this.recipe != null ? this.mana : 0;
	}

	@Override
	public void readPacketNBT(CompoundTag nbt) {
		super.readPacketNBT(nbt);
		this.mana = nbt.getInt("mana");
		if (nbt.contains("output")) {
			this.output = ItemStack.of(nbt.getCompound("output"));
		} else {
			this.output = null;
		}
	}

	@Override
	public void writePacketNBT(CompoundTag nbt) {
		super.writePacketNBT(nbt);
		nbt.putInt("mana", this.mana);
		if (this.output != null) {
			nbt.put("output", this.output.save(new CompoundTag()));
		}
	}

	public int getSourceColor() {
		return this.fromColor;
	}

	public int getTargetColor() {
		return this.toColor;
	}

	public double getProgress() {
		return this.maxMana <= 0 ? -1 : this.mana / (double) this.maxMana;
	}
}
