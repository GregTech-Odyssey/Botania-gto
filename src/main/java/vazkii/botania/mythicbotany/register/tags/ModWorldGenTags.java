package vazkii.botania.mythicbotany.register.tags;

import vazkii.botania.mythicbotany.MythicBotany;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import vazkii.botania.mythicbotany.libx.sandbox.SandBox;
import vazkii.botania.mythicbotany.libx.sandbox.generator.BiomeLayer;

public class ModWorldGenTags {

    public static final TagKey<BiomeLayer> ALFHEIM_LAYERS = TagKey.create(SandBox.BIOME_LAYER, MythicBotany.resource("alfheim"));
    
    public static final TagKey<Biome> ALFHEIM = TagKey.create(Registries.BIOME, MythicBotany.resource("alfheim"));
    public static final TagKey<Biome> ANDWARI_CAVE = BiomeTags.create(MythicBotany.resource("andwari_cave").toString());
    public static final TagKey<Biome> ELVEN_HOUSES = BiomeTags.create(MythicBotany.resource("elven_houses").toString());
}
