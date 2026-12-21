package vazkii.botania.mythicbotany.misc;

import vazkii.botania.mythicbotany.config.MythicConfig;
import vazkii.botania.common.block.flower.generating.WitherAconite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemFadedNetherStar extends Item {

    public ItemFadedNetherStar() {
        super(new Properties().stacksTo(1).durability(WitherAconite.DEFAULT_MANA_PER_STAR));
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return MythicConfig.flowers.witherAconiteMana;
    }
}
