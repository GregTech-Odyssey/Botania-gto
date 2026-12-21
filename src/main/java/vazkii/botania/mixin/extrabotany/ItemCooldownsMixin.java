package vazkii.botania.mixin.extrabotany;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ServerItemCooldowns;
import net.minecraftforge.common.MinecraftForge;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import vazkii.botania.extrabotany.forge.event.ItemCooldownFinishEvent;

@Mixin(ServerItemCooldowns.class)
public abstract class ItemCooldownsMixin {
	@Shadow
	@Final
	private ServerPlayer player;

	@Inject(method = "onCooldownEnded", at = @At("TAIL"))
	private void extrabotany$onCooldownEnded(Item item, CallbackInfo ci) {
		MinecraftForge.EVENT_BUS.post(new ItemCooldownFinishEvent(this.player, item));
	}
}
