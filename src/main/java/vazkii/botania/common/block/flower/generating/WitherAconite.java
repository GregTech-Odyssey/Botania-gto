package vazkii.botania.common.block.flower.generating;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import vazkii.botania.common.item.MythicBotanyItems;
import vazkii.botania.mythicbotany.MythicBotany;

import java.util.List;

public class WitherAconite extends MythicGeneratingFlowerBlockEntity {
	public static final int DEFAULT_MANA_PER_STAR = 1200000;

	public WitherAconite(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public int getMaxMana() {
		return DEFAULT_MANA_PER_STAR / 500;
	}

	@Override
	public int getMaxTransfer() {
		return DEFAULT_MANA_PER_STAR / 2000;
	}

	@Override
	public int getColor() {
		return 0x333333;
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (level != null && !level.isClientSide) {
			BlockPos origin = getEffectivePos();
			List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(origin, origin.offset(1, 1, 1)));
			if (items.size() == 1) {
				ItemEntity item = items.get(0);
				ItemStack stack = item.getItem();
				if (stack.getCount() == 1) {
					if (stack.getItem() == Items.NETHER_STAR) {
						stack = new ItemStack(MythicBotanyItems.fadedNetherStar);
					}
					if (stack.getItem() == MythicBotanyItems.fadedNetherStar) {
						int manaTransfer = Math.min(getMaxTransfer() * 2, Math.min(getMaxMana() - getMana(), stack.getMaxDamage() - stack.getDamageValue()));
						if (manaTransfer > 0) {
							stack.setDamageValue(stack.getDamageValue() + manaTransfer);
							if (stack.getDamageValue() >= stack.getMaxDamage()) {
								stack = ItemStack.EMPTY;
							}
							addMana(manaTransfer);
							item.setItem(stack);
							MythicBotany.getNetwork().setItemMagnetImmune(item);
							sync();
						}
					}
				}
			}
		}
	}
}
