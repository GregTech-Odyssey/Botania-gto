package vazkii.botania.common.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.mythicbotany.MythicBotany;

import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

public class MythicBotanyEnchantments {
	public static final EnchantmentCategory MJOELLNIR_ENCHANTS = EnchantmentCategory.create(MythicBotany.MOD_ID + "_mjoellnir", i -> i == MythicBotanyBlocks.mjoellnir.asItem());

	public static final Enchantment hammerMobility = MYTHICBOTANY.enchantment("hammer_mobility",
			new Enchantment(Enchantment.Rarity.UNCOMMON, MJOELLNIR_ENCHANTS, new EquipmentSlot[] { EquipmentSlot.MAINHAND }) {
				@Override
				public int getMaxLevel() {
					return 5;
				}
			});

	public static void init() {}
}
