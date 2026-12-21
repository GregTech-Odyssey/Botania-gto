package vazkii.botania.common.entity;

import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

import vazkii.botania.extrabotany.common.lib.LibMemoryNames;

import java.util.Optional;

import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public class ExtraBotanyMemoryType {
	public static final MemoryModuleType<Integer> TELEPORT_DELAY_BASE = memory(LibMemoryNames.TELEPORT_DELAY_BASE, Codec.INT);
	public static final MemoryModuleType<Integer> TELEPORT_DELAY = memory(LibMemoryNames.TELEPORT_DELAY, Codec.INT);
	public static final MemoryModuleType<Float> TELEPORT_RANGE = memory(LibMemoryNames.TELEPORT_RANGE, Codec.FLOAT);
	public static final MemoryModuleType<Integer> LANDMINE_COUNT = memory(LibMemoryNames.LANDMINE_COUNT, Codec.INT);
	public static final MemoryModuleType<Integer> PIXIES_MAX = memory(LibMemoryNames.PIXIES_MAX, Codec.INT);
	public static final MemoryModuleType<Integer> MOB_SPAWN_TICKS = memory(LibMemoryNames.MOB_SPAWN_TICKS, Codec.INT);

	private static <T> MemoryModuleType<T> memory(String path, Codec<T> codec) {
		return EXTRABOTANY.register(Registries.MEMORY_MODULE_TYPE, path, new MemoryModuleType<>(Optional.of(codec)));
	}

	public static void init() {}
}
