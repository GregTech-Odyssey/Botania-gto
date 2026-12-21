package vazkii.botania.mythicbotany.alftools;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vazkii.botania.common.item.equipment.bauble.BandOfManaItem;

public class GreatestManaRing extends BandOfManaItem {

    private static final int MAX_MANA = 4000000;

    public GreatestManaRing(Properties props) {
        super(props);
    }

    @Override
    public int getEntityLifespan(ItemStack itemStack, Level level) {
        return Integer.MAX_VALUE;
    }

    @Override
    public void addToCreativeTab(Item me, CreativeModeTab.Output output) {
        output.accept(this);
        ItemStack full = new ItemStack(this);
        setMana(full, MAX_MANA);
        output.accept(full);
    }

    public static class GreatestManaItemImpl extends ManaItemImpl {

        public GreatestManaItemImpl(ItemStack stack) {
            super(stack);
        }

        @Override
        public int getMaxMana() {
            return MAX_MANA * this.stack.getCount();
        }
    }
}
