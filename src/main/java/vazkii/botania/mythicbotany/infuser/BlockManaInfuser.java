package vazkii.botania.mythicbotany.infuser;

import vazkii.botania.common.block.BotaniaBlock;
import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.mythicbotany.MythicBotany;
import vazkii.botania.common.crafting.MythicBotanyRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockManaInfuser extends BotaniaBlock implements EntityBlock {

    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 3, 16);

    public BlockManaInfuser(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return new TileManaInfuser(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@Nonnull Level level, @Nonnull BlockState state, @Nonnull BlockEntityType<T> type) {
        return createTickerHelper(type, MythicBotanyBlockEntities.MANA_INFUSER, TileManaInfuser::commonTick);
    }

    @SuppressWarnings("deprecation")
    @Nonnull
    public VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) {
        return SHAPE;
    }

    @SuppressWarnings("deprecation")
    public boolean isPathfindable(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull PathComputationType type) {
        return false;
    }

    @SuppressWarnings("deprecation")
    public boolean hasAnalogOutputSignal(@Nonnull BlockState state) {
        return true;
    }

    @SuppressWarnings("deprecation")
    public int getAnalogOutputSignal(@Nonnull BlockState blockState, @Nonnull Level level, @Nonnull BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof TileManaInfuser te) {
            double progress = te.getProgress();
            if (progress < 0) {
                return 0;
            } else {
                return 1 + (int) (Math.round(progress * 14));
            }
        }
        return 0;
    }

    @SuppressWarnings("deprecation")
    @Nonnull
    @Override
    public InteractionResult use(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull Player player, @Nonnull InteractionHand hand, @Nonnull BlockHitResult hit) {
        if (!level.isClientSide) {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.isEmpty() && isValidInput(level, stack)) {
                ItemStack copy = stack.copy();
                stack.shrink(1);
                player.setItemInHand(hand, stack);
                copy.setCount(1);
                ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, copy);
                entity.setDeltaMovement(0, 0, 0);
                entity.setThrower(player.getUUID());
                entity.setPickUpDelay(40);
                level.addFreshEntity(entity);
                MythicBotany.getNetwork().setItemMagnetImmune(entity);
                return InteractionResult.SUCCESS;
            } else {
                return super.use(state, level, pos, player, hand, hit);
            }
        } else {
            return super.use(state, level, pos, player, hand, hit);
        }
    }

    private static boolean isValidInput(Level level, ItemStack stack) {
        for (InfuserRecipe recipe : level.getRecipeManager().getAllRecipesFor(MythicBotanyRecipeTypes.infuser)) {
            for (Ingredient ingredient : recipe.getIngredients()) {
                if (ingredient.test(stack)) {
                    return true;
                }
            }
        }
        return false;
    }
}
