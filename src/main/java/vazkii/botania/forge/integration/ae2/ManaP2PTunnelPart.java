package vazkii.botania.forge.integration.ae2;

import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.items.parts.PartModels;
import appeng.parts.p2p.CapabilityP2PTunnelPart;
import appeng.parts.p2p.P2PModels;

import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.mana.ManaContainer;

import java.util.List;

public class ManaP2PTunnelPart extends CapabilityP2PTunnelPart<ManaP2PTunnelPart, ManaContainer> {

    private static final P2PModels MODELS = new P2PModels(new net.minecraft.resources.ResourceLocation("botania", "part/mana_p2p_tunnel"));

    @PartModels
    public static List<IPartModel> getModels() {
        return MODELS.getModels();
    }

    public ManaP2PTunnelPart(IPartItem<?> partItem) {
        super(partItem, BotaniaForgeCapabilities.MANA_CONTAINER);
        inputHandler = new Input();
        outputHandler = new Output();
        emptyHandler = new Empty();
    }

    @Override
    public IPartModel getStaticModels() {
        return MODELS.getModel(isPowered(), isActive());
    }

    private abstract class TunnelContainer implements ManaContainer {

        @Override
        public long getMaxMana() {
            return 0;
        }

        @Override
        public boolean canReceiveManaFromBursts() {
            return true;
        }
    }

    private class Input extends TunnelContainer {

        @Override
        public long getCurrentMana() {
            return 0;
        }

        @Override
        public boolean isFull() {
            for (var output : getOutputs()) {
                try (var guard = output.getAdjacentCapability()) {
                    if (!guard.get().isFull()) {
                        return false;
                    }
                }
            }
            return true;
        }

        @Override
        public long addMana(long amount, boolean simulate) {
            var outputs = getOutputs();
            if (amount <= 0 || outputs.isEmpty()) {
                return 0;
            }
            long remaining = amount;
            int left = outputs.size();
            for (var output : outputs) {
                long share = remaining / left--;
                try (var guard = output.getAdjacentCapability()) {
                    remaining -= guard.get().addMana(left == 0 ? remaining : share, simulate);
                }
                if (remaining <= 0) {
                    break;
                }
            }
            long moved = amount - remaining;
            if (moved > 0 && !simulate) {
                deductTransportCost(moved, ManaKeyType.TYPE);
            }
            return moved;
        }

        @Override
        public long removeMana(long amount, boolean simulate) {
            return 0;
        }
    }

    private class Output extends TunnelContainer {

        @Override
        public long getMaxMana() {
            try (var guard = getInputCapability()) {
                return guard.get().getMaxMana();
            }
        }

        @Override
        public long getCurrentMana() {
            try (var guard = getInputCapability()) {
                return guard.get().getCurrentMana();
            }
        }

        @Override
        public boolean isFull() {
            try (var guard = getInputCapability()) {
                return guard.get().isFull();
            }
        }

        @Override
        public long addMana(long amount, boolean simulate) {
            return move(amount, simulate, true);
        }

        @Override
        public long removeMana(long amount, boolean simulate) {
            return move(amount, simulate, false);
        }

        private long move(long amount, boolean simulate, boolean insert) {
            try (var guard = getInputCapability()) {
                var container = guard.get();
                if (!insert && !container.canExtractMana()) return 0;
                long moved = insert ? container.addMana(amount, simulate) : container.removeMana(amount, simulate);
                if (moved > 0 && !simulate) {
                    deductTransportCost(moved, ManaKeyType.TYPE);
                }
                return moved;
            }
        }
    }

    private class Empty extends TunnelContainer {

        @Override
        public long getCurrentMana() {
            return 0;
        }

        @Override
        public boolean isFull() {
            return true;
        }

        @Override
        public long addMana(long amount, boolean simulate) {
            return 0;
        }

        @Override
        public long removeMana(long amount, boolean simulate) {
            return 0;
        }

        @Override
        public boolean canReceiveManaFromBursts() {
            return false;
        }
    }
}
