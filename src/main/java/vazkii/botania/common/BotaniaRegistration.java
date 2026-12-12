package vazkii.botania.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.IEventBus;

import com.gto.registrate.util.entry.RegistryEntry;

import vazkii.botania.client.BotaniaClientSetup;
import vazkii.botania.client.fx.BotaniaParticles;
import vazkii.botania.common.alfheim.Alfheim;
import vazkii.botania.common.alfheim.AlfheimAccess;
import vazkii.botania.common.alfheim.AlfheimPortalHandler;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntities;
import vazkii.botania.common.entity.BotaniaEntities;
import vazkii.botania.common.handler.BotaniaSounds;
import vazkii.botania.common.handler.ExtraBotanySounds;
import vazkii.botania.common.item.FlowerPouchItem;
import vazkii.botania.common.rune.RuneRitualRecipes;
import vazkii.botania.common.worldgen.BotaniaWorldgen;
import vazkii.botania.common.worldgen.MythicBotanyWorldgen;
import vazkii.botania.forge.BotaniaForgeCapabilities;
import vazkii.botania.forge.integration.ae2.BotaniaAE2;

/**
 * 植物魔法复刻内容的注册器。
 *
 * <p>
 * 各模组内容使用原始命名空间和注册名称，共享植物魔法复刻创造标签；
 * 方块与物品只保留基础行为，外观模型引用原植物魔法的模型资源。
 * </p>
 */
public final class BotaniaRegistration {

    public static final BotaniaRegistrate BOTANIA = BotaniaReplica.BOTANIA_REGISTRATE;

    public static final RegistryEntry<CreativeModeTab> TAB = BOTANIA
            .defaultCreativeTab("gto_botania", builder -> builder
                    .title(Component.translatable("itemGroup.botania.gto"))
                    .icon(() -> new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation("botania", "mana_pool"))))
                    .build())
            .register();

    static {
        var tab = ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("botania", "gto_botania"));
        BotaniaReplica.MYTHICBOTANY_REGISTRATE.defaultCreativeTab(tab);
        BotaniaReplica.EXTRABOTANY_REGISTRATE.defaultCreativeTab(tab);
    }

    private BotaniaRegistration() {}

    /** 客户端接线；只在客户端调用，服务端不会加载被引用的客户端类。 */
    public static void registerClient(IEventBus bus) {
        BotaniaClientSetup.init(bus);
    }

    public static void register(IEventBus bus) {
        // 顺序：方块与物品声明 -> 方块实体 -> 生物实体 -> 注册器事件监听。
        BotaniaBlocks.init();
        BotaniaItems.init();
        MythicBotanyBlocks.init();
        MythicBotanyItems.init();
        ExtraBotanyBlocks.init();
        ExtraBotanyItems.init();
        BotaniaParticles.register(bus);
        // 魔力接收能力与 AE2 无关，必须先于任何魔力内容挂到总线上
        BotaniaForgeCapabilities.register(bus);
        BotaniaAE2.init(bus);
        BotaniaSounds.register(bus);
        ExtraBotanySounds.register(bus);
        BotaniaBlockEntities.init();
        BotaniaMenus.register(bus);
        RuneRitualRecipes.register(bus);
        BotaniaEntities.init();
        BOTANIA.registerEventListeners(bus);
        BotaniaReplica.MYTHICBOTANY_REGISTRATE.registerEventListeners(bus);
        BotaniaReplica.EXTRABOTANY_REGISTRATE.registerEventListeners(bus);
        MinecraftForge.EVENT_BUS
                .addListener((TickEvent.ServerTickEvent event) -> {
                    if (event.phase == TickEvent.Phase.END) {
                        AlfheimPortalHandler.endTick();
                    }
                });
        MinecraftForge.EVENT_BUS
                .addListener((TickEvent.PlayerTickEvent event) -> {
                    if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer serverPlayer && serverPlayer.tickCount % 20 == 0) {
                        if (!Alfheim.isAlfheim(serverPlayer.level()) || !serverPlayer.isAlive()) return;
                        if (AlfheimAccess.canEnter(serverPlayer)) return;
                        serverPlayer.kill();
                    }
                });
        bus.addListener(MythicBotanyWorldgen::register);
        bus.addListener(BotaniaWorldgen::register);
        bus.addListener(BotaniaDatagen::onGatherData);
        MinecraftForge.EVENT_BUS
                .addListener((EntityItemPickupEvent event) -> {
                    if (FlowerPouchItem.onPickupItem(event.getItem(), event.getEntity())) {
                        event.setCanceled(true);
                    }
                });
    }
}
