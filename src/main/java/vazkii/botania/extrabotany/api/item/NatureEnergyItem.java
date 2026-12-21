package vazkii.botania.extrabotany.api.item;

import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.extrabotany.api.ExtrabotanyForgeCapabilities;

/**
 * An item that has this capability can contain nature energy.
 */
public interface NatureEnergyItem {
	@Nullable
	static NatureEnergyItem find(ItemStack stack) {
		return stack.getCapability(ExtrabotanyForgeCapabilities.NATURE_ENERGY_ITEM).orElse(null);
	}

	/**
	 * Gets the amount of nature energy this item contains
	 */
	long getEnergy();

	/**
	 * Gets the max amount of nature energy this item can hold.
	 */
	long getMaxEnergy();

	/**
	 * Adds nature energy to this item.
	 */
	boolean addEnergy(long energy);

}
