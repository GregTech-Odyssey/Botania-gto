package vazkii.botania.common.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;

import java.util.List;

/** 只保留遗迹中生成的花瓣，无配方逻辑或周期任务。 */
public final class AbandonedApothecaryBlockEntity extends BotaniaBlockEntity {

    private static final ItemStack[] EMPTY = new ItemStack[0];

    @SaveToDisk
    @SyncToClient
    private ItemStack[] petals = EMPTY;

    public AbandonedApothecaryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void fillPetals(List<Item> choices, int count, RandomSource random) {
        petals = new ItemStack[count];
        for (int i = 0; i < count; i++) {
            petals[i] = new ItemStack(choices.get(random.nextInt(choices.size())));
        }
    }

    public int petalCount() {
        return petals.length;
    }

    public ItemStack petal(int index) {
        return petals[index];
    }

    public void releasePetals() {
        if (petals.length == 0 || level == null || level.isClientSide) return;
        var contents = petals;
        petals = EMPTY;
        for (var stack : contents) Block.popResource(level, worldPosition.above(), stack);
        markDispatchable();
    }
}
