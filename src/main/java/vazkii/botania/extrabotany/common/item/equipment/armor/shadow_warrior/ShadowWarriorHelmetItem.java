package vazkii.botania.extrabotany.common.item.equipment.armor.shadow_warrior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import vazkii.botania.extrabotany.common.lib.ExtraBotanyTags;

public class ShadowWarriorHelmetItem extends ShadowWarriorArmorItem {

	public ShadowWarriorHelmetItem(Properties properties) {
		super(Type.HELMET, properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
	}

	@Mod.EventBusSubscriber(modid = "extrabotany")
	public static class EventHandler {
		@SubscribeEvent
		public static void onPlayerAttacked(LivingHurtEvent event) {
			Entity target = event.getEntity();
			if (!(target instanceof Player player)) {
				return;
			}
			ItemStack armorStack = player.getItemBySlot(EquipmentSlot.HEAD);
			if (!(armorStack.getItem() instanceof ShadowWarriorHelmetItem suit)) {
				return;
			}
			if (!suit.hasArmorSet(player)) {
				return;
			}

			if (event.getSource().is(ExtraBotanyTags.DamageTypes.SHADOW_WARRIOR_PROTECTION)) {
				event.setAmount(0);
			}
		}
	}
}
