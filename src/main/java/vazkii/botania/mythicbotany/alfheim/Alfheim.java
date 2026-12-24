package vazkii.botania.mythicbotany.alfheim;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import vazkii.botania.mythicbotany.MythicBotany;

public class Alfheim {

	public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, MythicBotany.resource("alfheim"));
}
