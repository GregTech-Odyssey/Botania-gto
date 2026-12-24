package vazkii.botania.mythicbotany.core;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

import vazkii.botania.mythicbotany.alfheim.Alfheim;

public class FancySkyChecker {

	public static boolean isFancySky() {
		Level level = Minecraft.getInstance().level;
		return level != null && Alfheim.DIMENSION.equals(level.dimension());
	}
}
