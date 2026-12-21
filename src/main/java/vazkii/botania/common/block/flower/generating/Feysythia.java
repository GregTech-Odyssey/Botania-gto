package vazkii.botania.common.block.flower.generating;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import vazkii.botania.mythicbotany.register.tags.ModItemTags;

import java.util.List;

public class Feysythia extends MythicGeneratingFlowerBlockEntity {
	public static final List<TagKey<Item>> FEYSYTHIA_LEVELS = List.of(
			ModItemTags.FEYSYTHIA_LEVEL_1,
			ModItemTags.FEYSYTHIA_LEVEL_2,
			ModItemTags.FEYSYTHIA_LEVEL_3,
			ModItemTags.FEYSYTHIA_LEVEL_4,
			ModItemTags.FEYSYTHIA_LEVEL_5
	);

	public Feysythia(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public int getColor() {
		return 0x45FFAC;
	}

	@Override
	public void tickFlower() {
		super.tickFlower();
		if (level != null && !level.isClientSide && getMana() <= 0) {
			BlockPos origin = getEffectivePos();
			List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(origin.offset(-1, -1, -1), origin.offset(2, 2, 2)));
			for (ItemEntity ie : items) {
				ItemStack stack = ie.getItem();
				if (!stack.isEmpty()) {
					int feyLevel = 0;
					for (int i = 0; i < FEYSYTHIA_LEVELS.size(); i++) {
						if (stack.is(FEYSYTHIA_LEVELS.get(i))) {
							feyLevel = i + 1;
						}
					}
					if (feyLevel > 0) {
						stack.shrink(1);
						if (stack.isEmpty()) {
							ie.remove(Entity.RemovalReason.DISCARDED);
						} else {
							ie.setItem(stack);
						}
						addMana((int) Math.ceil(Math.sqrt(feyLevel * 1.3) * 263));
						sync();
					}
				}
			}
		}
	}
}
