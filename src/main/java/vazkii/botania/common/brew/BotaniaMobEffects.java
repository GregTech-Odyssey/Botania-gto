/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.brew;

import net.minecraft.world.effect.MobEffect;

import vazkii.botania.common.brew.effect.*;
import vazkii.botania.common.lib.LibPotionNames;

import static vazkii.botania.common.registry.BotaniaRegistrars.BOTANIA;

public class BotaniaMobEffects {

	public static final MobEffect soulCross = BOTANIA.mobEffect(LibPotionNames.SOUL_CROSS, new SoulCrossMobEffect());
	public static final MobEffect featherfeet = BOTANIA.mobEffect(LibPotionNames.FEATHER_FEET, new FeatherfeetMobEffect());
	public static final MobEffect emptiness = BOTANIA.mobEffect(LibPotionNames.EMPTINESS, new EmptinessMobEffect());
	public static final MobEffect bloodthrst = BOTANIA.mobEffect(LibPotionNames.BLOODTHIRST, new BloodthirstMobEffect());
	public static final MobEffect allure = BOTANIA.mobEffect(LibPotionNames.ALLURE, new AllureMobEffect());
	public static final MobEffect clear = BOTANIA.mobEffect(LibPotionNames.CLEAR, new AbsolutionMobEffect());

	public static void init() {}

}
