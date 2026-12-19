package vazkii.botania.common.worldgen;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import org.jetbrains.annotations.NotNull;
import vazkii.botania.common.block.PetalApothecaryBlock;
import vazkii.botania.common.block.PetalApothecaryBlock.Contents;
import vazkii.botania.common.block.block_entity.AbandonedApothecaryBlockEntity;

public class AbandonedApothecaryFeature extends Feature<AbandonedApothecaryConfiguration> {

    public AbandonedApothecaryFeature() {
        super(AbandonedApothecaryConfiguration.CODEC);
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<AbandonedApothecaryConfiguration> context) {
        var level = context.level();
        var pos = context.origin();
        var config = context.config();
        if (config.states().isEmpty() || !level.getBlockState(pos.below()).canOcclude() || !level.getBlockState(pos).canBeReplaced() || !level.isEmptyBlock(pos.above())) return false;

        var random = context.random();
        var state = config.states().get(random.nextInt(config.states().size()));
        Contents contents = random.nextInt(30) == 0 ? Contents.LAVA : random.nextInt(4) != 0 ? Contents.WATER : Contents.EMPTY;
        if (state.hasProperty(PetalApothecaryBlock.FLUID)) state = state.setValue(PetalApothecaryBlock.FLUID, contents);
        if (!level.setBlock(pos, state, Block.UPDATE_CLIENTS)) return false;
        if (contents == Contents.EMPTY) return true;

        var entity = level.getBlockEntity(pos);
        if (entity == null) return true;
        int count = contents == Contents.WATER && !config.petals().isEmpty() ? random.nextInt(5) : 0;
        if (entity instanceof AbandonedApothecaryBlockEntity bowl) {
            if (count > 0) bowl.fillPetals(config.petals(), count, random);
        } else {
            // 默认花药台已改为机器，按实际输入槽写入，不依赖 GT 的内部存档格式。
            var tank = entity.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
            if (tank == null) return true;
            var fluid = contents == Contents.LAVA ? Fluids.LAVA : Fluids.WATER;
            if (tank.fill(new FluidStack(fluid, FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE) == 0) return true;
            var items = entity.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
            if (items != null) {
                for (int i = 0; i < count; i++) {
                    var petal = config.petals().get(random.nextInt(config.petals().size()));
                    ItemHandlerHelper.insertItemStacked(items, new ItemStack(petal), false);
                }
            }
        }
        return true;
    }
}
