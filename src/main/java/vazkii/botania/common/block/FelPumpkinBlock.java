package vazkii.botania.common.block;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class FelPumpkinBlock extends ReplicaVisualBlocks.FacingHorizontal {

    public FelPumpkinBlock() {
        super(BotaniaBlockProperties.apply("botania:fel_pumpkin", Properties.of()));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (!oldState.is(this) && level instanceof ServerLevel server) {
            trySummon(server, pos);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbor, boolean moving) {
        if (level instanceof ServerLevel server) {
            trySummon(server, pos);
        }
    }

    private void trySummon(ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).is(this)) return;
        var middle = pos.below();
        var base = pos.below(2);
        if (!level.getBlockState(middle).is(Blocks.IRON_BARS) || !level.getBlockState(base).is(Blocks.IRON_BARS)) return;

        var blaze = EntityType.BLAZE.create(level);
        if (blaze == null) return;
        blaze.moveTo(base.getX() + 0.5, base.getY() + 0.05, base.getZ() + 0.5, 0, 0);
        blaze.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        blaze.setPersistenceRequired();
        var data = blaze.saveWithoutId(new CompoundTag());
        data.putString("DeathLootTable", "botania:fel_blaze");
        blaze.load(data);
        if (!level.addFreshEntity(blaze)) return;

        level.removeBlock(pos, false);
        level.removeBlock(middle, false);
        level.removeBlock(base, false);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, blaze.getBoundingBox().inflate(5))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, blaze);
        }
    }
}
