package vazkii.botania.common.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import org.jetbrains.annotations.NotNull;
import vazkii.botania.common.BotaniaBlocks;
import vazkii.botania.common.block.mana.ManaPools;

public class ManaCrystalFeature extends Feature<NoneFeatureConfiguration> {

    public ManaCrystalFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var origin = context.origin();
        var ground = origin.below();
        if (!level.getBlockState(ground).canOcclude() || !level.getBlockState(origin).canBeReplaced()) return false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(ground.relative(side)).canOcclude()) return false;
        }

        var random = context.random();
        int mana = 10 + random.nextInt(490);
        int height = 5 + random.nextInt(5);
        if (level.isOutsideBuildHeight(origin.above(height - 1))) return false;
        if (!level.setBlock(origin, BotaniaBlocks.DILUTED_POOL.get().defaultBlockState(), Block.UPDATE_CLIENTS)) return false;
        if (level.getBlockEntity(origin) instanceof ManaPools.Pool pool) {
            pool.addMana(mana, false);
        }

        var crystal = BotaniaBlocks.BIFROST_PERM.get().defaultBlockState();
        // 池口上方留一格，中央晶柱从第二格开始。
        for (int y = 2; y < height; y++) {
            level.setBlock(origin.above(y), crystal, Block.UPDATE_CLIENTS);
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            var base = origin.relative(side);
            int sideHeight = 2 + random.nextInt(height - 4);
            for (int y = 0; y < sideHeight; y++) {
                level.setBlock(base.above(y), crystal, Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }
}
