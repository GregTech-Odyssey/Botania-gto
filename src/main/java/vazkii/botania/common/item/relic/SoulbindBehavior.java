package vazkii.botania.common.item.relic;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IItemComponent;
import com.gregtechceu.gtceu.api.item.component.IItemLifeCycle;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.UsernameCache;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 遗物灵魂绑定行为：首次进入物品栏时与持有者绑定，其他玩家持有时每 10 tick 受到 2 点魔法伤害，
 * 提示中显示绑定状态与遗物描述。
 *
 * <p>
 * 行为只读写 {@link ItemStack} 的 NBT，不保存进度；每个物品各挂一个实例，物品引用在装配时记录。
 * 剑、弓、盾等需要原版父类行为的遗物无法作为组件宿主，直接调用这里的静态方法。
 * </p>
 */
public final class SoulbindBehavior implements IItemComponent, IItemLifeCycle, IAddInformation {

    public static final String TAG_SOULBIND_UUID = "soulbindUUID";
    private static final float DAMAGE = 2F;
    private static final int DAMAGE_INTERVAL = 10;

    /** 非持有者持有时是否造成伤害。命运骰子只绑定、不惩罚。 */
    private final boolean punishNonOwner;
    @Nullable
    private Item item;

    public SoulbindBehavior() {
        this(true);
    }

    public SoulbindBehavior(boolean punishNonOwner) {
        this.punishNonOwner = punishNonOwner;
    }

    @Override
    public void onAttached(Item item) {
        this.item = item;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player) {
            tickBinding(stack, player, punishNonOwner);
        }
    }

    @Override
    public void appendTooltips(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        addRelicTooltip(item, stack, level, tooltip);
    }

    public static void tickBinding(ItemStack stack, Player player) {
        tickBinding(stack, player, true);
    }

    public static void tickBinding(ItemStack stack, Player player, boolean punishNonOwner) {
        UUID soulbind = getSoulbindUUID(stack);
        if (soulbind == null) {
            bindToUUID(stack, player.getUUID());
        } else if (punishNonOwner && !soulbind.equals(player.getUUID()) && player.tickCount % DAMAGE_INTERVAL == 0) {
            player.hurt(player.damageSources().magic(), DAMAGE);
        }
    }

    public static void addRelicTooltip(@Nullable Item item, ItemStack stack, @Nullable Level level,
                                       List<Component> tooltip) {
        UUID soulbind = getSoulbindUUID(stack);
        if (soulbind == null) {
            tooltip.add(Component.translatable("botaniamisc.relicUnbound"));
        } else {
            tooltip.add(Component.translatable("botaniamisc.relicSoulbound", playerName(level, soulbind)));
        }
        if (item == null) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        String key = "item." + id.getNamespace() + "." + id.getPath() + ".desc";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }

    /** 优先取在线玩家名，其次用 Forge 的玩家名缓存。 */
    private static String playerName(@Nullable Level level, UUID uuid) {
        if (level != null) {
            Player player = level.getPlayerByUUID(uuid);
            if (player != null) return player.getName().getString();
        }
        String cached = UsernameCache.getLastKnownUsername(uuid);
        return cached == null ? "Unknown" : cached;
    }

    public static void bindToUUID(ItemStack stack, UUID uuid) {
        stack.getOrCreateTag().putString(TAG_SOULBIND_UUID, uuid.toString());
    }

    @Nullable
    public static UUID getSoulbindUUID(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(TAG_SOULBIND_UUID, Tag.TAG_STRING)) {
            return null;
        }
        try {
            return UUID.fromString(stack.getTag().getString(TAG_SOULBIND_UUID));
        } catch (IllegalArgumentException exception) {
            stack.getTag().remove(TAG_SOULBIND_UUID);
            return null;
        }
    }

    public static boolean isRightPlayer(ItemStack stack, Player player) {
        UUID soulbind = getSoulbindUUID(stack);
        return soulbind == null || soulbind.equals(player.getUUID());
    }
}
