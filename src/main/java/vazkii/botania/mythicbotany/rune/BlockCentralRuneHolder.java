package vazkii.botania.mythicbotany.rune;

import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.mythicbotany.MythicPlayerData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import vazkii.botania.common.item.WandOfTheForestItem;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockCentralRuneHolder extends BlockRuneHolder {

    public BlockCentralRuneHolder(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return new TileCentralRuneHolder(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@Nonnull Level level, @Nonnull BlockState state, @Nonnull BlockEntityType<T> type) {
        return createTickerHelper(type, MythicBotanyBlockEntities.CENTRAL_RUNE_HOLDER, TileCentralRuneHolder::commonTick);
    }

    @Nonnull
    @Override
    public InteractionResult use(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull Player player, @Nonnull InteractionHand hand, @Nonnull BlockHitResult hit) {
        if (player.getItemInHand(hand).getItem() instanceof WandOfTheForestItem) {
            if (!level.isClientSide) {
                if (!MythicPlayerData.getData(player).getBoolean("MimirKnowledge")) {
                    player.sendSystemMessage(Component.translatable("message.mythicbotany.mimir_unknown").withStyle(ChatFormatting.GRAY));
                } else if (level.getBlockEntity(pos) instanceof TileCentralRuneHolder tile) {
                    tile.tryStartRitual(player);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {
            return super.use(state, level, pos, player, hand, hit);
        }
    }

    @Override
    public void onRemove(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState newState, boolean isMoving) {
        BlockEntity te = level.getBlockEntity(pos);
        if (te instanceof TileCentralRuneHolder) {
            ((TileCentralRuneHolder) te).cancelRecipe();
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
