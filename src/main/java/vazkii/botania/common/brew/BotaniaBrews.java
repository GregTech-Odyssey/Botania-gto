/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.brew;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.PotionUtils;

import vazkii.botania.api.brew.Brew;
import vazkii.botania.common.lib.LibBrewNames;

import java.util.Arrays;

import static vazkii.botania.common.registry.BotaniaRegistrars.BOTANIA;

public class BotaniaBrews {

	public static final Brew fallbackBrew = BOTANIA.brew("fallback", new Brew(0, 0).setNotBloodPendantInfusable().setNotIncenseInfusable());
	public static final Brew speed = BOTANIA.brew(LibBrewNames.SPEED, new Brew(0x59B7FF, 4000, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1800, 1)));
	public static final Brew strength = BOTANIA.brew(LibBrewNames.STRENGTH, new Brew(0xEE3F3F, 4000, new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1800, 1)));
	public static final Brew haste = BOTANIA.brew(LibBrewNames.HASTE, new Brew(0xF4A432, 4000, new MobEffectInstance(MobEffects.DIG_SPEED, 1800, 1)));
	public static final Brew healing = BOTANIA.brew(LibBrewNames.HEALING, new Brew(0xFF5ECC, 6000, new MobEffectInstance(MobEffects.HEAL, 1, 1)));
	public static final Brew jumpBoost = BOTANIA.brew(LibBrewNames.JUMP_BOOST, new Brew(0x32F46D, 4000, new MobEffectInstance(MobEffects.JUMP, 1800, 1)));
	public static final Brew regen = BOTANIA.brew(LibBrewNames.REGEN, new Brew(0xFD6488, 7000, new MobEffectInstance(MobEffects.REGENERATION, 500, 1)));
	public static final Brew regenWeak = BOTANIA.brew(LibBrewNames.REGEN_WEAK, new Brew(0xFD6488, 9000, new MobEffectInstance(MobEffects.REGENERATION, 2400, 0)));
	public static final Brew resistance = BOTANIA.brew(LibBrewNames.RESISTANCE, new Brew(0xB44E17, 4000, new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1800, 1)));
	public static final Brew fireResistance = BOTANIA.brew(LibBrewNames.FIRE_RESISTANCE, new Brew(0xF86900, 4000, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 9600, 0)));
	public static final Brew waterBreathing = BOTANIA.brew(LibBrewNames.WATER_BREATHING, new Brew(0x84A7CF, 4000, new MobEffectInstance(MobEffects.WATER_BREATHING, 9600, 0)));
	public static final Brew invisibility = BOTANIA.brew(LibBrewNames.INVISIBILITY, new Brew(0xAEAEAE, 8000, new MobEffectInstance(MobEffects.INVISIBILITY, 9600, 0)).setNotBloodPendantInfusable());
	public static final Brew nightVision = BOTANIA.brew(LibBrewNames.NIGHT_VISION, new Brew(0x7C4BEB, 4000, new MobEffectInstance(MobEffects.NIGHT_VISION, 9600, 0)));
	public static final Brew absorption = BOTANIA.brew(LibBrewNames.ABSORPTION, new Brew(0xF2EB23, 7000, new MobEffectInstance(MobEffects.ABSORPTION, 1800, 3)).setNotBloodPendantInfusable().setNotIncenseInfusable());

	public static final Brew allure = BOTANIA.brew(LibBrewNames.ALLURE, make(2000, new MobEffectInstance(BotaniaMobEffects.allure, 4800, 0)));
	public static final Brew soulCross = BOTANIA.brew(LibBrewNames.SOUL_CROSS, make(10000, new MobEffectInstance(BotaniaMobEffects.soulCross, 1800, 0)));
	public static final Brew featherfeet = BOTANIA.brew(LibBrewNames.FEATHER_FEET, make(7000, new MobEffectInstance(BotaniaMobEffects.featherfeet, 1800, 0)));
	public static final Brew emptiness = BOTANIA.brew(LibBrewNames.EMPTINESS, make(30000, new MobEffectInstance(BotaniaMobEffects.emptiness, 7200, 0)));
	public static final Brew bloodthirst = BOTANIA.brew(LibBrewNames.BLOODTHIRST, make(20000, new MobEffectInstance(BotaniaMobEffects.bloodthrst, 7200, 0)));
	public static final Brew overload = BOTANIA.brew(LibBrewNames.OVERLOAD, new Brew(0x232323, 12000, new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1800, 3), new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1800, 2), new MobEffectInstance(MobEffects.WEAKNESS, 3600, 1), new MobEffectInstance(MobEffects.HUNGER, 200, 2)));
	public static final Brew clear = BOTANIA.brew(LibBrewNames.CLEAR, make(4000, new MobEffectInstance(BotaniaMobEffects.clear, 0, 0)));

	public static void init() {}

	private static Brew make(int cost, MobEffectInstance... effects) {
		return new Brew(PotionUtils.getColor(Arrays.asList(effects)), cost, effects);
	}

}
