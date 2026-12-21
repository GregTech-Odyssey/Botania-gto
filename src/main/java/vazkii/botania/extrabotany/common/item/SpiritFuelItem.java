package vazkii.botania.extrabotany.common.item;
import vazkii.botania.common.item.*;

import net.minecraft.world.item.Item;

import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "extrabotany")
public class SpiritFuelItem extends Item {
	public SpiritFuelItem(Properties properties) {
		super(properties);
	}

	@SubscribeEvent
	public static void makeFuel(FurnaceFuelBurnTimeEvent wrapper) {
		if (wrapper.getItemStack().is(ExtraBotanyItems.spiritFuel)) {
			wrapper.setBurnTime(12800);
		}
	}
}
