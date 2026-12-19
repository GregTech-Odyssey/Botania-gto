package vazkii.botania.api;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

import vazkii.botania.api.mana.ManaContainer;

public final class BotaniaForgeCapabilities {

    public static final Capability<ManaContainer> MANA_CONTAINER = CapabilityManager.get(new CapabilityToken<>() {});

    private BotaniaForgeCapabilities() {}
}
