package vazkii.botania.mythicbotany.mjoellnir;

import com.google.common.collect.ImmutableList;
import vazkii.botania.mythicbotany.MythicBotany;
import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.mythicbotany.rune.SpecialRuneOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class MjoellnirRuneOutput extends SpecialRuneOutput {

    public static final MjoellnirRuneOutput INSTANCE = new MjoellnirRuneOutput();
    
    private MjoellnirRuneOutput() {
        super(MythicBotany.resource("mjoellnir"));
    }

    @Override
    public void apply(Level level, BlockPos center, List<ItemStack> consumedStacks) {
        BlockMjoellnir.putInWorld(new ItemStack(MythicBotanyBlocks.mjoellnir), level, center, false);
    }

    @Override
    public List<ItemStack> getJeiOutputItems() {
        return ImmutableList.of(new ItemStack(MythicBotanyBlocks.mjoellnir));
    }
}
