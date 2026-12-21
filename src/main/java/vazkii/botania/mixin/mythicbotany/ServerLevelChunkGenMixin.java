package vazkii.botania.mixin.mythicbotany;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vazkii.botania.mythicbotany.libx.sandbox.ChunkGeneratorInitializer;

@Mixin(ServerLevel.class)
public class ServerLevelChunkGenMixin {

    @Shadow
    @Final
    private MinecraftServer server;

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/dimension/LevelStem;generator()Lnet/minecraft/world/level/chunk/ChunkGenerator;"
            )
    )
    private ChunkGenerator gto$initLibXChunkGenerator(LevelStem levelStem) {
        ChunkGenerator generator = levelStem.generator();
        ChunkGeneratorInitializer.initChunkGenerator(generator, this.server);
        return generator;
    }
}
