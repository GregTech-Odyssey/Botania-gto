package vazkii.botania.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

import vazkii.botania.api.BotaniaRegistries;
import vazkii.botania.common.lib.LibMisc;
import vazkii.botania.extrabotany.api.ExtraBotaniaRegistries;

import java.util.ArrayList;
import java.util.List;

// Single namespace-scoped registration entrypoints for all three bundled modules.
public final class BotaniaRegistrars {
	public static final ResourceKey<CreativeModeTab> MYTHICBOTANY_TAB_KEY = ResourceKey.create(
			Registries.CREATIVE_MODE_TAB, new ResourceLocation("mythicbotany", "tab"));

	public static final ModRegistrar BOTANIA = ModRegistrar.of(LibMisc.MOD_ID, BotaniaRegistries.BOTANIA_TAB_KEY);
	public static final ModRegistrar EXTRABOTANY = ModRegistrar.of("extrabotany", ExtraBotaniaRegistries.EXTRA_BOTANIA_TAB_KEY);
	public static final ModRegistrar MYTHICBOTANY = ModRegistrar.of("mythicbotany", MYTHICBOTANY_TAB_KEY);

	private static final List<ModRegistrar> ALL = List.of(BOTANIA, EXTRABOTANY, MYTHICBOTANY);

	private BotaniaRegistrars() {}

	public static List<ModRegistrar> all() {
		return ALL;
	}

	public static boolean isManagedNamespace(String namespace) {
		return LibMisc.MOD_ID.equals(namespace) || "extrabotany".equals(namespace) || "mythicbotany".equals(namespace);
	}

	public static List<FlowerEntry<?>> allFlowerEntries() {
		List<FlowerEntry<?>> result = new ArrayList<>();
		for (ModRegistrar registrar : ALL) {
			result.addAll(registrar.flowerEntries());
		}
		return result;
	}
}
