package vazkii.botania.mythicbotany.network;

import vazkii.botania.mythicbotany.alftools.AlfsteelSword;
import vazkii.botania.common.item.MythicBotanyItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AlfSwordLeftClickMessage() {
    
    public static class Serializer {


        public void encode(AlfSwordLeftClickMessage msg, FriendlyByteBuf buffer) {
            //
        }

        public AlfSwordLeftClickMessage decode(FriendlyByteBuf buffer) {
            return new AlfSwordLeftClickMessage();
        }
    }
    
    public static class Handler {


        public boolean handle(AlfSwordLeftClickMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer sender = ctx.get().getSender();
            if (sender != null && (sender.getItemBySlot(EquipmentSlot.MAINHAND).getItem() == MythicBotanyItems.alfsteelSword || sender.getItemBySlot(EquipmentSlot.OFFHAND).getItem() == MythicBotanyItems.alfsteelSword)) {
                ((AlfsteelSword) MythicBotanyItems.alfsteelSword).trySpawnAlfBurst(sender);
            }
            return true;
        }
    }
}
