package vazkii.botania.mythicbotany.network;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import vazkii.botania.mythicbotany.MythicBotany;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class MythicNetwork {

    private static final String PROTOCOL = "7";
    public final SimpleChannel channel;
    private int discriminator = 0;

    public MythicNetwork() {
        this.channel = NetworkRegistry.newSimpleChannel(
                MythicBotany.resource("netchannel"),
                () -> PROTOCOL,
                PROTOCOL::equals,
                PROTOCOL::equals
        );
        this.registerPackets();
    }

    private <T> void registerClient(Class<T> clazz, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> clientHandler) {
        this.channel.registerMessage(this.discriminator++, clazz, encoder, decoder, (msg, ctxSup) -> {
            NetworkEvent.Context ctx = ctxSup.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> clientHandler.accept(msg, ctxSup)));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private <T> void registerServer(Class<T> clazz, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> serverHandler) {
        this.channel.registerMessage(this.discriminator++, clazz, encoder, decoder, (msg, ctxSup) -> {
            NetworkEvent.Context ctx = ctxSup.get();
            ctx.enqueueWork(() -> serverHandler.accept(msg, ctxSup));
            ctx.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    private void registerPackets() {
        ParticleMessage.Serializer particleSer = new ParticleMessage.Serializer();
        this.registerClient(ParticleMessage.class, particleSer::encode, particleSer::decode,
                (msg, ctx) -> new ParticleMessage.Handler().handle(msg, ctx));

        UpdatePortalTimeMessage.Serializer portalSer = new UpdatePortalTimeMessage.Serializer();
        this.registerClient(UpdatePortalTimeMessage.class, portalSer::encode, portalSer::decode,
                (msg, ctx) -> new UpdatePortalTimeMessage.Handler().handle(msg, ctx));

        MagnetImmunityMessage.Serializer magnetSer = new MagnetImmunityMessage.Serializer();
        this.registerClient(MagnetImmunityMessage.class, magnetSer::encode, magnetSer::decode,
                (msg, ctx) -> new MagnetImmunityMessage.Handler().handle(msg, ctx));

        AlfSwordLeftClickMessage.Serializer swordSer = new AlfSwordLeftClickMessage.Serializer();
        this.registerServer(AlfSwordLeftClickMessage.class, swordSer::encode, swordSer::decode,
                (msg, ctx) -> new AlfSwordLeftClickMessage.Handler().handle(msg, ctx));
    }

    public void spawnParticle(Level level, SimpleParticleType particle, int amount, double x, double y, double z, double xm, double ym, double zm, double xd, double yd, double zd) {
        this.spawnParticle(level, particle, amount, x, y, z, xm, ym, zm, xd, yd, zd, false);
    }

    public void spawnParticle(Level level, SimpleParticleType particle, int amount, double x, double y, double z, double xm, double ym, double zm, double xd, double yd, double zd, boolean randomizePosition) {
        if (level.isClientSide) {
            for (int i = 0; i < amount; i++) {
                if (randomizePosition) {
                    level.addParticle(particle,
                            x + (level.random.nextDouble() * 2 * xd) - xd,
                            y + (level.random.nextDouble() * 2 * yd) - yd,
                            z + (level.random.nextDouble() * 2 * zd) - zd,
                            xm, ym, zm);
                } else {
                    level.addParticle(particle, x, y, z,
                            xm + (level.random.nextDouble() * 2 * xd) - xd,
                            ym + (level.random.nextDouble() * 2 * yd) - yd,
                            zm + (level.random.nextDouble() * 2 * zd) - zd);
                }
            }
        } else {
            ResourceLocation id = ForgeRegistries.PARTICLE_TYPES.getKey(particle);
            if (id == null) return;
            this.channel.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(x, y, z, 100, level.dimension())),
                    new ParticleMessage(id, x, y, z, amount, xm, ym, zm, xd, yd, zd, randomizePosition));
        }
    }

    public void updatePortalTime(ServerPlayer player, int portalTime) {
        if (!player.getCommandSenderWorld().isClientSide) {
            this.channel.send(PacketDistributor.PLAYER.with(() -> player), new UpdatePortalTimeMessage(portalTime));
        }
    }

    public void setItemMagnetImmune(ItemEntity ie) {
        if (!ie.level().isClientSide && !ie.getPersistentData().getBoolean("PreventRemoteMovement")) {
            ie.getPersistentData().putBoolean("PreventRemoteMovement", true);
            this.channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> ie), new MagnetImmunityMessage(ie.getId(), true, ie.getX(), ie.getY(), ie.getZ()));
        }
    }

    public void removeItemMagnetImmune(ItemEntity ie) {
        if (!ie.level().isClientSide && ie.getPersistentData().getBoolean("PreventRemoteMovement")) {
            ie.getPersistentData().putBoolean("PreventRemoteMovement", false);
            this.channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> ie), new MagnetImmunityMessage(ie.getId(), false, ie.getX(), ie.getY(), ie.getZ()));
        }
    }
}
