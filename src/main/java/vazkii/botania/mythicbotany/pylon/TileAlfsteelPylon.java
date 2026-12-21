package vazkii.botania.mythicbotany.pylon;

import com.gto.datasynclib.annotations.SyncToClient;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.common.proxy.Proxy;
import vazkii.botania.mythicbotany.MythicBotany;
import vazkii.botania.mythicbotany.advancement.ModCriteria;
import vazkii.botania.mythicbotany.base.BlockEntityMana;

import java.util.List;

public class TileAlfsteelPylon extends BlockEntityMana {
	public static final int MAX_MANA = 100000;

	@SyncToClient
	private boolean repairing = false;

	public TileAlfsteelPylon(BlockPos pos, BlockState state) {
		this(MythicBotanyBlockEntities.ALFSTEEL_PYLON, pos, state);
	}

	public TileAlfsteelPylon(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state, MAX_MANA, true, false);
	}

	@Override
	protected boolean canReceive() {
		return true;
	}

	public static void commonTick(Level level, BlockPos pos, BlockState state, TileAlfsteelPylon self) {
		self.tick();
	}

	public void tick() {
		if (this.level == null) {
			return;
		}
		if (this.level.isClientSide) {
			if (this.repairing) {
				WispParticleData data = WispParticleData.wisp(0.85F, 1f, 0.4f, 0f, 0.25F);
				Proxy.INSTANCE.addParticleForceNear(this.level, data,
						this.worldPosition.getX() + 0.25 + (this.level.random.nextFloat() / 2),
						this.worldPosition.getY() + 0.75 + (this.level.random.nextFloat() / 4),
						this.worldPosition.getZ() + 0.25 + (this.level.random.nextFloat() / 2),
						0, 0.3, 0);
			}
			return;
		}

		boolean nowRepairing = false;
		List<ItemEntity> items = this.getItems();
		if (items.size() == 1) {
			ItemEntity item = items.get(0);
			ItemStack stack = item.getItem();
			PylonRepairable repairable = PylonRepairables.getRepairInfo(stack);
			if (repairable != null && stack.getCount() == 1) {
				int manaCost = repairable.getRepairManaPerTick(stack);
				if (this.mana >= manaCost) {
					if (item.getOwner() instanceof ServerPlayer player) {
						ModCriteria.ALF_REPAIR.trigger(player, stack);
					}
					this.mana -= manaCost;
					stack = repairable.repairOneTick(stack);
					item.setItem(stack);
					if (stack.getDamageValue() > 0) {
						MythicBotany.getNetwork().setItemMagnetImmune(item);
					} else {
						MythicBotany.getNetwork().removeItemMagnetImmune(item);
					}
					nowRepairing = true;
					this.setChanged();
					this.syncToClients();
				}
			}
		}
		if (this.repairing != nowRepairing) {
			this.repairing = nowRepairing;
			this.syncToClients();
		}
	}

	private List<ItemEntity> getItems() {
		return this.level.getEntitiesOfClass(ItemEntity.class, new AABB(this.worldPosition.offset(0, 1, 0), this.worldPosition.offset(1, 2, 1)));
	}

	@Override
	protected int getManaColor() {
		return 0xEE7C00;
	}
}
