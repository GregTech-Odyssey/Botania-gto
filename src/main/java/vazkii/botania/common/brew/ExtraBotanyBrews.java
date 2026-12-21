package vazkii.botania.common.brew;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import vazkii.botania.api.brew.Brew;
import vazkii.botania.extrabotany.common.lib.LibBrewNames;

import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public class ExtraBotanyBrews {
	public static final Brew manaCocktail = EXTRABOTANY.brew(LibBrewNames.MANA_COCKTAIL, new Brew(0x59B7FF, 25000,
			new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 60),
			new MobEffectInstance(MobEffects.JUMP, 20 * 60),
			new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60),
			new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 60)
	).setNotBloodPendantInfusable().setNotIncenseInfusable());
	public static final Brew revolution = EXTRABOTANY.brew(LibBrewNames.REVOLUTION, new Brew(0x483D8B, 10000,
			new MobEffectInstance(MobEffects.DIG_SPEED, 20 * 90, 2)
	));
	public static final Brew shield = EXTRABOTANY.brew(LibBrewNames.SHIELD, new Brew(0x006400, 10000,
			new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 60, 2),
			new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60, 2)
	));
	public static final Brew allInOne = EXTRABOTANY.brew(LibBrewNames.ALL_IN_ONE, new Brew(0xFFD700, 30000,
			new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 45, 0),
			new MobEffectInstance(MobEffects.DIG_SPEED, 20 * 45, 0),
			new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 45, 0),
			new MobEffectInstance(MobEffects.JUMP, 20 * 45, 0),
			new MobEffectInstance(MobEffects.REGENERATION, 20 * 45, 0),
			new MobEffectInstance(MobEffects.ABSORPTION, 20 * 45, 0),
			new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 45, 0),
			new MobEffectInstance(MobEffects.LUCK, 20 * 45, 0)
	));
	public static final Brew deadpool = EXTRABOTANY.brew(LibBrewNames.DEADPOOL, new Brew(0xFF4500, 20000,
			new MobEffectInstance(MobEffects.WITHER, 20 * 15, 1),
			new MobEffectInstance(MobEffects.POISON, 20 * 15, 1),
			new MobEffectInstance(MobEffects.GLOWING, 20 * 90, 2),
			new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 90, 2)
	));
	public static final Brew floating = EXTRABOTANY.brew(LibBrewNames.FLOATING, new Brew(0x00CED1, 6000,
			new MobEffectInstance(MobEffects.LEVITATION, 20 * 8, 2)
	));

	public static void init() {}
}
