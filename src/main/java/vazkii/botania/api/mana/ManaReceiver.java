package vazkii.botania.api.mana;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Any Block or Block Entity with this capability can hold and receive mana from mana bursts.
 */
public interface ManaReceiver extends ManaEndpoint {

    Level getManaReceiverLevel();

    BlockPos getManaReceiverPos();

    long getCurrentMana();

    boolean isFull();

    boolean canReceiveManaFromBursts();

    default boolean canExtractMana() {
        return false;
    }
}
