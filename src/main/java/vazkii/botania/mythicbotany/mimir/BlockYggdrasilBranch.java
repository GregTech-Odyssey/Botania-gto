package vazkii.botania.mythicbotany.mimir;

import vazkii.botania.common.block.BotaniaBlock;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.common.item.MythicBotanyItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import vazkii.botania.common.item.WandOfTheForestItem;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockYggdrasilBranch extends BotaniaBlock implements EntityBlock {

    private static final VoxelShape SHAPE_NORTH = box(5, 0, 8, 11, 12, 14);
    private static final VoxelShape SHAPE_EAST = box(2, 0, 5, 8, 12, 11);
    private static final VoxelShape SHAPE_SOUTH = box(5, 0, 2, 11, 12, 8);
    private static final VoxelShape SHAPE_WEST = box(8, 0, 5, 14, 12, 11);

    public BlockYggdrasilBranch(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return new TileYggdrasilBranch(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@Nonnull Level level, @Nonnull BlockState state, @Nonnull BlockEntityType<T> type) {
        return createTickerHelper(type, MythicBotanyBlockEntities.YGGDRASIL_BRANCH, TileYggdrasilBranch::commonTick);
    }

    @Override
    protected void createBlockStateDefinition(@Nonnull StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nonnull
    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull Player player, @Nonnull InteractionHand hand, @Nonnull BlockHitResult hit) {
        if (player.getItemInHand(hand).getItem() instanceof WandOfTheForestItem) {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof TileYggdrasilBranch tile)) {
            return super.use(state, level, pos, player, hand, hit);
        } else if (!tile.getInventory().getStackInSlot(0).isEmpty()) {
            if (!level.isClientSide) {
                if (player.getItemInHand(hand).isEmpty()) {
                    player.setItemInHand(hand, tile.getInventory().getStackInSlot(0).copy());
                } else {
                    player.getInventory().add(tile.getInventory().getStackInSlot(0).copy());
                }
                tile.getInventory().setStackInSlot(0, ItemStack.EMPTY);
            }
            return InteractionResult.CONSUME;
        } else if (player.getItemInHand(hand).getItem() == MythicBotanyItems.gjallarHornEmpty && player.getItemInHand(hand).getCount() == 1) {
            if (!level.isClientSide) {
                tile.getInventory().setStackInSlot(0, player.getItemInHand(hand).copy());
                player.setItemInHand(hand, ItemStack.EMPTY);
            }
            return InteractionResult.CONSUME;
        } else {
            return super.use(state, level, pos, player, hand, hit);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState newState, boolean isMoving) {
        if (!level.isClientSide && (!state.is(newState.getBlock()) || !newState.hasBlockEntity())) {
            if (level.getBlockEntity(pos) instanceof TileYggdrasilBranch tile) {
                ItemStack stack = tile.getInventory().getStackInSlot(0);
                if (!stack.isEmpty()) {
                    level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, stack.copy()));
                    tile.getInventory().setStackInSlot(0, ItemStack.EMPTY);
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nonnull
    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) {
        return switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }
}
