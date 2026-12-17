package vazkii.botania.common.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import org.jetbrains.annotations.NotNull;
import vazkii.botania.common.BotaniaBlocks;

public class MotifFlowerFeature extends Feature<NoneFeatureConfiguration> {

    public MotifFlowerFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var pos = context.origin();
        if (!level.isEmptyBlock(pos)) return false;
        var flower = context.random().nextBoolean() ? BotaniaBlocks.DAYBLOOM_MOTIF : BotaniaBlocks.NIGHTSHADE_MOTIF;
        var state = flower.get().defaultBlockState();
        return state.canSurvive(level, pos) && level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }
}
