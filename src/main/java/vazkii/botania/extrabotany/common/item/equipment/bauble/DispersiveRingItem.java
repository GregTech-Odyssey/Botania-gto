package vazkii.botania.extrabotany.common.item.equipment.bauble;

import com.suried.gtoutils.spatial.BlockOrder;
import com.suried.gtoutils.spatial.BlockRange;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import vazkii.botania.api.block_entity.BindableSpecialFlowerBlockEntity;
import vazkii.botania.api.block_entity.FunctionalFlowerBlockEntity;
import vazkii.botania.api.mana.ManaItemHandler;
import vazkii.botania.common.handler.BotaniaBlockEntityIndexes;
import vazkii.botania.common.item.equipment.bauble.BaubleItem;

import java.util.ArrayList;

public class DispersiveRingItem extends BaubleItem {

	private static final int RANGE = 7;
	private static final int DISPERSIVE_COOLDOWN = 20;

	public DispersiveRingItem(Properties props) {
		super(props);
	}

	@Override
	public void onWornTick(ItemStack stack, LivingEntity entity) {
		super.onWornTick(stack, entity);
		if (entity.level().isClientSide() || !(entity instanceof Player player)) {
			return;
		}
		if (player.tickCount % getDispersiveCooldown() != 0) {
			return;
		}

		var center = player.blockPosition();
		var level = player.level();
		if (!level.hasChunksAt(center.offset(-RANGE, -RANGE, -RANGE), center.offset(RANGE + 1, RANGE + 1, RANGE + 1))) {
			for (int z = (center.getZ() - RANGE) >> 4; z <= (center.getZ() + RANGE + 1) >> 4; z++) {
				for (int x = (center.getX() - RANGE) >> 4; x <= (center.getX() + RANGE + 1) >> 4; x++) {
					level.getChunk(x, z);
				}
			}
		}
		var flowers = new ArrayList<BindableSpecialFlowerBlockEntity<?>>();
		BotaniaBlockEntityIndexes.BINDABLE_FLOWERS.query(level, center, BlockRange.box(RANGE + 1),
				flower -> flower instanceof FunctionalFlowerBlockEntity
						&& flower.getBlockPos().getX() >= center.getX() - RANGE
						&& flower.getBlockPos().getY() >= center.getY() - RANGE
						&& flower.getBlockPos().getZ() >= center.getZ() - RANGE,
				flowers);
		BlockOrder.sortBetweenClosed(flowers, BindableSpecialFlowerBlockEntity::getBlockPos);
		for (var candidate : flowers) {
			var flower = (FunctionalFlowerBlockEntity) candidate;
			int mana = flower.getMaxMana() - flower.getMana();
			if (!flower.isRemoved() && ManaItemHandler.instance().requestManaExact(stack, player, mana, true)) {
				flower.addMana(mana);
			}
		}
	}

	public int getDispersiveCooldown() {
		return DISPERSIVE_COOLDOWN;
	}

	public int getRange() {
		return RANGE;
	}
}
