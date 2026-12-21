package vazkii.botania.mythicbotany.core;

import vazkii.botania.common.item.MythicBotanyItems;
import net.minecraft.world.entity.player.Player;
import vazkii.botania.common.item.equipment.armor.terrasteel.TerrasteelHelmItem;

public class TerraArmorChecker {
    
    public static boolean hasTerraHelmet(Player player) {
        return ((TerrasteelHelmItem) MythicBotanyItems.alfsteelHelmet).hasArmorSet(player);
    }
}
