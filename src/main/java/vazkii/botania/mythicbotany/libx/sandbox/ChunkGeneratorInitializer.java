package vazkii.botania.mythicbotany.libx.sandbox;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.chunk.ChunkGenerator;
import vazkii.botania.mythicbotany.libx.sandbox.generator.ExtendedNoiseChunkGenerator;
import vazkii.botania.mythicbotany.libx.sandbox.generator.LayeredBiomeSource;

public class ChunkGeneratorInitializer {
    
    public static void initChunkGenerator(ChunkGenerator generator, MinecraftServer server) {
        if (generator.getBiomeSource() instanceof LayeredBiomeSource layered) {
            layered.init(server.getWorldData().worldGenOptions().seed());
        }
        if (generator instanceof ExtendedNoiseChunkGenerator gen) {
            gen.init(server.registryAccess());
        }
    }
}
