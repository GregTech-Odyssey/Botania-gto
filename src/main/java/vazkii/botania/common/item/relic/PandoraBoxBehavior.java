package vazkii.botania.common.item.relic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import vazkii.botania.common.item.RewardBagBehavior;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 潘多拉魔盒行为：在奖励袋的基础上增加灵魂绑定校验。
 *
 * <p>
 * 魔盒掉落时已绑定击杀者；其他玩家无法开启，持有者以外的人每 10 tick 受到伤害由
 * {@link SoulbindBehavior} 负责。
 * </p>
 */
public final class PandoraBoxBehavior extends RewardBagBehavior {

    public PandoraBoxBehavior(ResourceLocation lootTable, Supplier<SoundEvent> openSound) {
        super(lootTable, openSound);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Item item, Level level, Player player,
                                                           @NotNull InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        UUID soulbind = SoulbindBehavior.getSoulbindUUID(stack);
        if (soulbind == null) {
            if (!level.isClientSide) {
                SoulbindBehavior.bindToUUID(stack, player.getUUID());
            }
        } else if (!soulbind.equals(player.getUUID())) {
            return InteractionResultHolder.fail(stack);
        }
        return super.use(item, level, player, usedHand);
    }
}
