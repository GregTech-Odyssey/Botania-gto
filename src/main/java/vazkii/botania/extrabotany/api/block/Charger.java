package vazkii.botania.extrabotany.api.block;

import net.minecraft.world.item.ItemStack;

import vazkii.botania.xplat.XplatAbstractions;

public interface Charger {
	ItemStack getItem();
	void setItem(ItemStack stack);
	float getChargeProcess();

	default boolean isValidItem(ItemStack stack) {
		return XplatAbstractions.INSTANCE.findManaItem(stack) != null;
	}
}
