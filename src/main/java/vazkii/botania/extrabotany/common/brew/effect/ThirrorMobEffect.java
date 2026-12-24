package vazkii.botania.extrabotany.common.brew.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import vazkii.botania.common.brew.ExtraBotanyMobEffects;

import java.util.Objects;

public class ThirrorMobEffect extends MobEffect {
	public ThirrorMobEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	@Mod.EventBusSubscriber(modid = "extrabotany")
	public static class EventHandler {

		@SubscribeEvent
		public static void onLivingAttack(LivingAttackEvent event) {
			LivingEntity defender = event.getEntity();
			if (!defender.hasEffect(ExtraBotanyMobEffects.THIRROR)) {
				return;
			}
			if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
				return;
			}

			int level = Objects.requireNonNull(defender.getEffect(ExtraBotanyMobEffects.THIRROR)).getAmplifier();
			float returnDamage = event.getAmount() / Math.max(1, 6 - level);

			attacker.hurt(defender.damageSources().thorns(defender), returnDamage);
		}
	}
}
