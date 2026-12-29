package vazkii.botania.mythicbotany;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import vazkii.botania.common.block.block_entity.MythicBotanyBlockEntities;
import vazkii.botania.common.entity.MythicBotanyEntities;
import vazkii.botania.common.item.MythicBotanyItems;
import vazkii.botania.common.item.equipment.tool.terrasteel.TerraShattererItem;
import vazkii.botania.common.item.equipment.tool.terrasteel.TerraTruncatorItem;
import vazkii.botania.mythicbotany.alfheim.content.AlfPixieRender;
import vazkii.botania.mythicbotany.alfheim.teleporter.AlfheimPortalHandler;
import vazkii.botania.mythicbotany.alfheim.teleporter.RenderReturnPortal;
import vazkii.botania.mythicbotany.mimir.RenderYggdrasilBranch;
import vazkii.botania.mythicbotany.mjoellnir.RenderEntityMjoellnir;
import vazkii.botania.mythicbotany.mjoellnir.RenderMjoellnir;
import vazkii.botania.mythicbotany.patchouli.PageRitualInfo;
import vazkii.botania.mythicbotany.patchouli.PageRitualPattern;
import vazkii.botania.mythicbotany.pylon.RenderAlfsteelPylon;
import vazkii.botania.mythicbotany.rune.RenderRuneHolder;
import vazkii.patchouli.client.book.ClientBookRegistry;

@Mod.EventBusSubscriber(modid = MythicBotany.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MythicBotanyClient {
	private static final ResourceLocation MJOELLNIR_MODEL = MythicBotany.resource("block/mjoellnir");

	private MythicBotanyClient() {}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(MythicBotanyEntities.alfPixie, AlfPixieRender::new);
		event.registerEntityRenderer(MythicBotanyEntities.mjoellnir, RenderEntityMjoellnir::new);

		event.registerBlockEntityRenderer(MythicBotanyBlockEntities.RETURN_PORTAL, RenderReturnPortal::new);
		event.registerBlockEntityRenderer(MythicBotanyBlockEntities.YGGDRASIL_BRANCH, mgr -> new RenderYggdrasilBranch());
		event.registerBlockEntityRenderer(MythicBotanyBlockEntities.MJOELLNIR, mgr -> new RenderMjoellnir());
		event.registerBlockEntityRenderer(MythicBotanyBlockEntities.ALFSTEEL_PYLON, RenderAlfsteelPylon::new);
		event.registerBlockEntityRenderer(MythicBotanyBlockEntities.RUNE_HOLDER, mgr -> new RenderRuneHolder());
		event.registerBlockEntityRenderer(MythicBotanyBlockEntities.CENTRAL_RUNE_HOLDER, mgr -> new RenderRuneHolder());
	}

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, AlfheimPortalHandler::renderGameOverlay);
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> AlfheimPortalHandler.clientInPortalTime = 0);
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.Clone e) -> AlfheimPortalHandler.clientInPortalTime = 0);
		event.enqueueWork(() -> {
			ItemProperties.register(MythicBotanyItems.alfsteelAxe, MythicBotany.resource("active"),
					(stack, world, entity, seed) -> entity instanceof Player p && !TerraTruncatorItem.shouldBreak(p) ? 0 : 1);
			ItemProperties.register(MythicBotanyItems.alfsteelPick, MythicBotany.resource("tipped"),
					(stack, level, entity, seed) -> TerraShattererItem.isTipped(stack) ? 1 : 0);
			ItemProperties.register(MythicBotanyItems.alfsteelPick, MythicBotany.resource("active"),
					(stack, level, entity, seed) -> TerraShattererItem.isEnabled(stack) ? 1 : 0);

			ClientBookRegistry.INSTANCE.pageTypes.put(MythicBotany.resource("ritual_pattern"), PageRitualPattern.class);
			ClientBookRegistry.INSTANCE.pageTypes.put(MythicBotany.resource("ritual_info"), PageRitualInfo.class);
		});
	}

	@SubscribeEvent
	public static void registerModels(ModelEvent.RegisterAdditional event) {
		event.register(MJOELLNIR_MODEL);
	}

	@SubscribeEvent
	public static void onModelBake(ModelEvent.BakingCompleted event) {
		RenderMjoellnir.model = event.getModels().get(MJOELLNIR_MODEL);
	}
}
