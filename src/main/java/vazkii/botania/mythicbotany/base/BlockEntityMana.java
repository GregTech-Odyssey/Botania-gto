package vazkii.botania.mythicbotany.base;

import com.google.common.base.Predicates;
import com.gto.datasynclib.annotations.SyncToClient;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import vazkii.botania.api.block.WandHUD;
import vazkii.botania.api.block.Wandable;
import vazkii.botania.api.mana.ManaReceiver;
import vazkii.botania.api.mana.spark.ManaSpark;
import vazkii.botania.api.mana.spark.SparkAttachable;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntity;

import javax.annotation.Nullable;

import java.util.List;

public abstract class BlockEntityMana extends BotaniaBlockEntity implements SparkAttachable, ManaReceiver, Wandable {
	public final int maxMana;
	private final boolean bursts;
	private final boolean sparks;

	@SyncToClient
	protected int mana;

	public BlockEntityMana(BlockEntityType<?> type, BlockPos pos, BlockState state, int maxMana, boolean bursts, boolean sparks) {
		super(type, pos, state);
		this.maxMana = maxMana;
		this.bursts = bursts;
		this.sparks = sparks;
	}

	@Override
	protected boolean syncsByFields() {
		return true;
	}

	protected abstract boolean canReceive();

	@Override
	public boolean canAttachSpark(ItemStack itemStack) {
		return this.sparks;
	}

	@Override
	public int getAvailableSpaceForMana() {
		return Mth.clamp(this.maxMana - this.mana, 0, this.maxMana);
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
		return this.mana < this.maxMana && this.canReceive();
	}

	@Override
	public boolean isFull() {
		return this.mana >= this.maxMana;
	}

	@Override
	public void receiveMana(int i) {
		int next = Mth.clamp(this.mana + i, 0, this.maxMana);
		if (next != this.mana) {
			this.mana = next;
			this.onManaChange();
			this.setChanged();
			this.syncToClients();
		}
	}

	@Override
	public boolean canReceiveManaFromBursts() {
		return this.bursts;
	}

	@Override
	public int getCurrentMana() {
		return Mth.clamp(this.mana, 0, this.maxMana);
	}

	@Override
	public void readPacketNBT(CompoundTag nbt) {
		super.readPacketNBT(nbt);
		if (nbt.contains("mana", Tag.TAG_INT)) {
			this.mana = Mth.clamp(nbt.getInt("mana"), 0, this.maxMana);
		} else {
			this.mana = 0;
		}
	}

	@Override
	public void writePacketNBT(CompoundTag nbt) {
		super.writePacketNBT(nbt);
		nbt.putInt("mana", Mth.clamp(this.mana, 0, this.maxMana));
	}

	public static class WandHud implements WandHUD {
		private final BlockEntityMana blockEntity;

		public WandHud(BlockEntityMana blockEntity) {
			this.blockEntity = blockEntity;
		}

		@Override
		public void renderHUD(net.minecraft.client.gui.GuiGraphics graphics, net.minecraft.client.Minecraft minecraft) {
			String name = net.minecraft.client.resources.language.I18n.get(this.blockEntity.getBlockState().getBlock().getDescriptionId());

			int centerX = minecraft.getWindow().getGuiScaledWidth() / 2;
			int centerY = minecraft.getWindow().getGuiScaledHeight() / 2;
			int width = Math.max(102, minecraft.font.width(name)) + 4;

			vazkii.botania.client.core.helper.RenderHelper.renderHUDBox(graphics, centerX - width / 2, centerY + 8, centerX + width / 2, centerY + 30);
			vazkii.botania.api.BotaniaAPIClient.instance().drawSimpleManaHUD(graphics, this.blockEntity.getManaColor(), this.blockEntity.getCurrentMana(), this.blockEntity.maxMana, name);
		}
	}

	@Override
	public boolean onUsedByWand(@Nullable Player player, ItemStack itemStack, Direction direction) {
		syncToClients();
		return true;
	}

	protected void onManaChange() {}

	protected int getManaColor() {
		return 0x0000FF;
	}

	@Override
	public Level getManaReceiverLevel() {
		return this.getLevel();
	}

	@Override
	public BlockPos getManaReceiverPos() {
		return this.getBlockPos();
	}
}
