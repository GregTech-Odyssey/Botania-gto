package vazkii.botania.common.brew;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import vazkii.botania.extrabotany.common.brew.effect.DiscountMobEffect;
import vazkii.botania.extrabotany.common.brew.effect.HealReverseMobEffect;
import vazkii.botania.extrabotany.common.brew.effect.ImmobilizeMobEffect;
import vazkii.botania.extrabotany.common.brew.effect.LinkMobEffect;
import vazkii.botania.extrabotany.common.brew.effect.ThirrorMobEffect;
import vazkii.botania.extrabotany.common.brew.effect.WarmMobEffect;
import vazkii.botania.extrabotany.common.lib.LibPotionNames;

import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public class ExtraBotanyMobEffects {
	public static final MobEffect IMMOBILIZE = EXTRABOTANY.mobEffect(LibPotionNames.IMMOBILIZE, new ImmobilizeMobEffect(MobEffectCategory.HARMFUL, 9154528)
			.addAttributeModifier(Attributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", (double) -1.5F, AttributeModifier.Operation.MULTIPLY_TOTAL));
	public static final MobEffect LINK = EXTRABOTANY.mobEffect(LibPotionNames.LINK, new LinkMobEffect(MobEffectCategory.HARMFUL, 9154528));
	public static final MobEffect HEAL_REVERSE = EXTRABOTANY.mobEffect(LibPotionNames.HEAL_REVERSE, new HealReverseMobEffect(MobEffectCategory.HARMFUL, 0X4B0082));
	public static final MobEffect DISCOUNT = EXTRABOTANY.mobEffect(LibPotionNames.DISCOUNT, new DiscountMobEffect(MobEffectCategory.NEUTRAL, 0x54eb89));
	public static final MobEffect WARM = EXTRABOTANY.mobEffect(LibPotionNames.WARM, new WarmMobEffect(MobEffectCategory.BENEFICIAL, 16750848));
	public static final MobEffect THIRROR = EXTRABOTANY.mobEffect(LibPotionNames.THIRROR, new ThirrorMobEffect(MobEffectCategory.BENEFICIAL, 0X4169E1));

	public static void init() {}
}
