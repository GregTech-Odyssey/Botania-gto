package vazkii.botania.common.alfheim;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import top.theillusivec4.curios.api.CuriosApi;
import vazkii.botania.common.BotaniaItems;
import vazkii.botania.common.ExtraBotanyItems;
import vazkii.botania.common.MythicBotanyBlocks;
import vazkii.botania.common.MythicBotanyPlayerData;

import java.util.List;

/** 穿门需要诗之知识和十二遗物，维度内仅在缺少标记时核验遗物。 */
public final class AlfheimAccess {

    /** 十二遗物，按界面展示顺序排列。 */
    public static final List<Item> REQUIRED_ITEMS = List.of(
            BotaniaItems.KING_KEY.get(),
            BotaniaItems.FLUGEL_EYE.get(),
            BotaniaItems.INFINITE_FRUIT.get(),
            BotaniaItems.THOR_RING.get(),
            BotaniaItems.ODIN_RING.get(),
            BotaniaItems.LOKI_RING.get(),
            MythicBotanyBlocks.MB_MJOELLNIR.get().asItem(),
            ExtraBotanyItems.EXCALIBUR.get(),
            ExtraBotanyItems.FAILNAUGHT.get(),
            ExtraBotanyItems.RHEIN_HAMMER.get(),
            ExtraBotanyItems.ACHILLES_SHIELD.get(),
            ExtraBotanyItems.VOID_ARCHIVES.get());

    private static final int ALL_RELICS = (1 << REQUIRED_ITEMS.size()) - 1;
    private static final Reference2IntOpenHashMap<Item> RELIC_BITS = new Reference2IntOpenHashMap<>(REQUIRED_ITEMS.size());

    static {
        for (int i = 0; i < REQUIRED_ITEMS.size(); i++) {
            RELIC_BITS.put(REQUIRED_ITEMS.get(i), 1 << i);
        }
    }

    private AlfheimAccess() {}

    static boolean isExempt(ServerPlayer player) {
        return player.isCreative() || player.isSpectator();
    }

    public static boolean canEnter(ServerPlayer player) {
        return isExempt(player) || (MythicBotanyPlayerData.hasKvasirKnowledge(player) && hasAllRelics(relicMask(player)));
    }

    /** 未标记的玩家集齐十二遗物后补记，后续检查不再扫描物品栏。 */
    public static boolean canStay(ServerPlayer player) {
        if (MythicBotanyPlayerData.hasEnteredAlfheim(player) || isExempt(player)) return true;
        if (!hasAllRelics(relicMask(player))) return false;
        MythicBotanyPlayerData.markEnteredAlfheim(player);
        return true;
    }

    public static boolean hasAllRelics(int mask) {
        return mask == ALL_RELICS;
    }

    public static boolean hasRelic(int mask, Item item) {
        return (mask & RELIC_BITS.getInt(item)) != 0;
    }

    /** 每种遗物占一位，重复携带不计数。背包与副手已集齐时跳过饰品栏。 */
    public static int relicMask(Player player) {
        int mask = relicBit(player.getOffhandItem());
        var items = player.getInventory().items;
        for (int i = 0; i < items.size(); i++) {
            mask |= relicBit(items.get(i));
            if (mask == ALL_RELICS) return mask;
        }
        var curios = CuriosApi.getCuriosInventory(player).orElse(null);
        if (curios != null) {
            for (var handler : curios.getCurios().values()) {
                var stacks = handler.getStacks();
                for (int slot = 0; slot < stacks.getSlots(); slot++) {
                    mask |= relicBit(stacks.getStackInSlot(slot));
                    if (mask == ALL_RELICS) return mask;
                }
            }
        }
        return mask;
    }

    private static int relicBit(ItemStack stack) {
        return stack.isEmpty() ? 0 : RELIC_BITS.getInt(stack.getItem());
    }
}
