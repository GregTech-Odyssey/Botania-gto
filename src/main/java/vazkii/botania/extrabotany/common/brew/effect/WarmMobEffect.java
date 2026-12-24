package vazkii.botania.extrabotany.common.brew.effect;

import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import vazkii.botania.common.brew.ExtraBotanyMobEffects;

public class WarmMobEffect extends MobEffect {
	public WarmMobEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	@Mod.EventBusSubscriber(modid = "extrabotany")
	public static class EventHandler {

		@SubscribeEvent
		public static void onEntityHurt(LivingAttackEvent event) {
			if (!event.getSource().is(DamageTypes.FREEZE)) {
				return;
			}
			if (event.getEntity().hasEffect(ExtraBotanyMobEffects.WARM)) {
				event.setCanceled(true);
			}
		}
	}
}
