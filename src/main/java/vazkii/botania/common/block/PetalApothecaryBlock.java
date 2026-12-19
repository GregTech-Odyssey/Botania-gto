package vazkii.botania.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.NotNull;
import vazkii.botania.common.block.block_entity.AbandonedApothecaryBlockEntity;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntities;

/** 装饰花药台保留遗迹中的液体与花瓣，默认花药台的配方仍由 GT 机器处理。 */
public class PetalApothecaryBlock extends Block implements EntityBlock {

    public enum Contents implements StringRepresentable {

        EMPTY("empty"),
        WATER("water"),
        LAVA("lava");

        private final String name;

        Contents(String name) {
            this.name = name;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Contents> FLUID = EnumProperty.create("fluid", Contents.class);

    private static final VoxelShape BASE = box(2, 0, 2, 14, 2, 14);
    private static final VoxelShape PILLAR = box(4, 2, 4, 12, 11, 12);
    private static final VoxelShape TOP = box(2, 11, 2, 14, 16, 14);
    private static final VoxelShape TOP_CUTOUT = box(3, 12, 3, 13, 16, 13);
    private static final VoxelShape SHAPE_INTERACT = Shapes.or(Shapes.or(BASE, PILLAR), TOP);
    private static final VoxelShape SHAPE = Shapes.join(SHAPE_INTERACT, TOP_CUTOUT, BooleanOp.ONLY_FIRST);

    public PetalApothecaryBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FLUID, Contents.EMPTY));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLUID);
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return BotaniaBlockEntities.ABANDONED_APOTHECARY.get().create(pos, state);
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player,
                                          @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        var fluid = state.getValue(FLUID);
        if (stack.isEmpty() && level.getBlockEntity(pos) instanceof AbandonedApothecaryBlockEntity bowl && bowl.petalCount() > 0) {
            bowl.releasePetals();
        } else if (stack.is(Items.BUCKET) && fluid != Contents.EMPTY) {
            if (!level.isClientSide) {
                if (level.getBlockEntity(pos) instanceof AbandonedApothecaryBlockEntity bowl) bowl.releasePetals();
                var filled = new ItemStack(fluid == Contents.LAVA ? Items.LAVA_BUCKET : Items.WATER_BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
                level.setBlockAndUpdate(pos, state.setValue(FLUID, Contents.EMPTY));
            }
        } else {
            return InteractionResult.PASS;
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof AbandonedApothecaryBlockEntity bowl) bowl.releasePetals();
        super.onRemove(state, level, pos, next, moving);
    }

    @NotNull
    @Override
    public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos,
                               @NotNull CollisionContext context) {
        return SHAPE;
    }

    @NotNull
    @Override
    public VoxelShape getInteractionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return SHAPE_INTERACT;
    }
}
