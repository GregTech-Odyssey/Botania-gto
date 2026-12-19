package vazkii.botania.forge.integration.ae2;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.jetbrains.annotations.Nullable;
import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.mana.ManaContainer;

/** 按接入面查询魔力容器，未提供时尝试 AE 通用库存。 */
final class ManaContainerLookup {

    private final ServerLevel level;
    private final BlockPos pos;
    private final Direction side;

    ManaContainerLookup(ServerLevel level, BlockPos pos, Direction side) {
        this.level = level;
        this.pos = pos.immutable();
        this.side = side;
    }

    Component description() {
        return level.getBlockState(pos).getBlock().getName();
    }

    @Nullable
    ManaContainer find() {
        if (!level.isLoaded(pos)) {
            return null;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return null;
        var container = be.getCapability(BotaniaForgeCapabilities.MANA_CONTAINER, side).orElse(null);
        return container != null ? container : GenericInventoryManaContainer.find(be, side);
    }
}
