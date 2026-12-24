package vazkii.botania.extrabotany.common.brew.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import vazkii.botania.common.brew.ExtraBotanyMobEffects;
import vazkii.botania.extrabotany.common.ExtraBotanyDamageTypes;

@Mod.EventBusSubscriber(modid = "extrabotany")
public class HealReverseMobEffect extends MobEffect {
	public HealReverseMobEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	@SubscribeEvent
	public static void onLivingHeal(LivingHealEvent event) {
		LivingEntity entity = event.getEntity();
		float amount = event.getAmount();

		if (entity.hasEffect(ExtraBotanyMobEffects.HEAL_REVERSE)) {
			entity.hurt(ExtraBotanyDamageTypes.Sources.reverseHealDamage(entity.level().registryAccess()), amount);
			event.setAmount(0);
		}
	}
}
