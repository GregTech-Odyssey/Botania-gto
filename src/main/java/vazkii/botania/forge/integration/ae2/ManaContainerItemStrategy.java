package vazkii.botania.forge.integration.ae2;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;

import org.jetbrains.annotations.Nullable;
import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.mana.ManaContainer;

final class ManaContainerItemStrategy implements ContainerItemStrategy<ManaKey, ManaContainer> {

    @Nullable
    @Override
    public GenericStack getContainedStack(ItemStack stack) {
        var container = find(stack);
        if (container == null) return null;
        long mana = container.getCurrentMana();
        return mana > 0 ? new GenericStack(ManaKey.KEY, mana) : null;
    }

    @Nullable
    private static ManaContainer find(ItemStack stack) {
        return stack.isEmpty() || stack.getCount() != 1 ? null : stack.getCapability(BotaniaForgeCapabilities.MANA_CONTAINER).orElse(null);
    }

    @Nullable
    @Override
    public ManaContainer findCarriedContext(Player player, AbstractContainerMenu menu) {
        return find(menu.getCarried());
    }

    @Nullable
    @Override
    public ManaContainer findPlayerSlotContext(Player player, int slot) {
        return find(player.getInventory().getItem(slot));
    }

    @Override
    public long extract(ManaContainer context, ManaKey what, long amount, Actionable mode) {
        if (!context.canExtractMana()) {
            return 0;
        }
        return context.removeMana(amount, mode == Actionable.SIMULATE);
    }

    @Override
    public long insert(ManaContainer context, ManaKey what, long amount, Actionable mode) {
        return context.addMana(amount, mode == Actionable.SIMULATE);
    }

    @Override
    public void playFillSound(Player player, ManaKey what) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    @Override
    public void playEmptySound(Player player, ManaKey what) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.6F, 0.9F);
    }

    @Nullable
    @Override
    public GenericStack getExtractableContent(ManaContainer context) {
        if (!context.canExtractMana()) return null;
        long mana = context.getCurrentMana();
        return mana > 0 ? new GenericStack(ManaKey.KEY, mana) : null;
    }
}
