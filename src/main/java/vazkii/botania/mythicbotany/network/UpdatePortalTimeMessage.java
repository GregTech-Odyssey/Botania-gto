package vazkii.botania.mythicbotany.network;

import vazkii.botania.mythicbotany.alfheim.teleporter.AlfheimPortalHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UpdatePortalTimeMessage(int portalTime) {
    
    public static class Serializer {


        public void encode(UpdatePortalTimeMessage msg, FriendlyByteBuf buffer) {
            buffer.writeVarInt(msg.portalTime());
        }

        public UpdatePortalTimeMessage decode(FriendlyByteBuf buffer) {
            return new UpdatePortalTimeMessage(buffer.readVarInt());
        }
    }
    
    public static class Handler {


        public boolean handle(UpdatePortalTimeMessage msg, Supplier<NetworkEvent.Context> ctx) {
            AlfheimPortalHandler.clientInPortalTime = msg.portalTime;
            return true;
        }
    }
}
