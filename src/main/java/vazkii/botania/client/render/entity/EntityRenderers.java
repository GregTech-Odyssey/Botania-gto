package vazkii.botania.client.render.entity;

import com.google.common.base.Suppliers;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import vazkii.botania.api.block_entity.SpecialFlowerBlockEntity;
import vazkii.botania.client.render.block_entity.*;
import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.block.MythicBotanyBlocks;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntities;
import vazkii.botania.common.block.block_entity.GaiaHeadBlockEntity;
import vazkii.botania.common.entity.BotaniaEntities;
import vazkii.botania.common.registry.BotaniaRegistrars;
import vazkii.botania.common.registry.FlowerEntry;
import vazkii.botania.mythicbotany.mimir.RenderYggdrasilBranch;
import vazkii.botania.mythicbotany.pylon.RenderAlfsteelPylon;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class EntityRenderers {
	public interface EntityRendererConsumer {
		<E extends Entity> void accept(EntityType<? extends E> entityType,
				EntityRendererProvider<E> entityRendererFactory);
	}

	public static void registerEntityRenderers(EntityRendererConsumer consumer) {
		consumer.accept(BotaniaEntities.MANA_BURST, NoopRenderer::new);
		consumer.accept(BotaniaEntities.PLAYER_MOVER, NoopRenderer::new);
		consumer.accept(BotaniaEntities.FLAME_RING, NoopRenderer::new);
		consumer.accept(BotaniaEntities.MAGIC_LANDMINE, MagicLandmineRenderer::new);
		consumer.accept(BotaniaEntities.MAGIC_MISSILE, NoopRenderer::new);
		consumer.accept(BotaniaEntities.FALLING_STAR, NoopRenderer::new);
		consumer.accept(BotaniaEntities.ENDER_AIR, NoopRenderer::new);
		consumer.accept(BotaniaEntities.THROWN_ITEM, ItemEntityRenderer::new);
		consumer.accept(BotaniaEntities.PIXIE, PixieRenderer::new);
		consumer.accept(BotaniaEntities.DOPPLEGANGER, GaiaGuardianRenderer::new);
		consumer.accept(BotaniaEntities.SPARK, ManaSparkRenderer::new);
		consumer.accept(BotaniaEntities.CORPOREA_SPARK, CorporeaSparkRenderer::new);
		consumer.accept(BotaniaEntities.POOL_MINECART, ManaPoolMinecartRenderer::new);
		consumer.accept(BotaniaEntities.PINK_WITHER, PinkWitherRenderer::new);
		consumer.accept(BotaniaEntities.MANA_STORM, ManaStormRenderer::new);
		consumer.accept(BotaniaEntities.BABYLON_WEAPON, BabylonWeaponRenderer::new);

		consumer.accept(BotaniaEntities.THORN_CHAKRAM, ThrownItemRenderer::new);
		consumer.accept(BotaniaEntities.VINE_BALL, ThrownItemRenderer::new);
		consumer.accept(BotaniaEntities.ENDER_AIR_BOTTLE, ThrownItemRenderer::new);
	}

	public static void addAuxiliaryPlayerRenders(PlayerRenderer renderer,
			Consumer<RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>> consumer) {
		consumer.accept(new ContributorFancinessHandler(renderer));
		consumer.accept(new ManaTabletRenderHandler(renderer));
		consumer.accept(new TerrasteelHelmetLayer(renderer));
	}

	public interface BERConsumer {
		<E extends BlockEntity> void register(BlockEntityType<E> type, BlockEntityRendererProvider<? super E> factory);
	}

	public static void registerBlockEntityRenderers(BERConsumer consumer) {
		consumer.register(BotaniaBlockEntities.ALTAR, PetalApothecaryBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.SPREADER, ManaSpreaderBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.POOL, ManaPoolBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.LARGE_POOL, LargeManaPoolBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.RUNE_ALTAR, RunicAltarBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.PYLON, PylonBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.ENCHANTER, ManaEnchanterBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.ALF_PORTAL, AlfheimPortalBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.MINI_ISLAND, FloatingFlowerBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.TINY_POTATO, TinyPotatoBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.STARFIELD, StarfieldCreatorBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.BREWERY, BotanicalBreweryBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.TERRA_PLATE, TerrestrialAgglomerationPlateBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.RED_STRING_COMPARATOR, RedStringBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.RED_STRING_CONTAINER, RedStringBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.RED_STRING_DISPENSER, RedStringBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.RED_STRING_FERTILIZER, RedStringBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.RED_STRING_INTERCEPTOR, RedStringBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.RED_STRING_RELAY, RedStringBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.PRISM, ManaPrismBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.CORPOREA_INDEX, CorporeaIndexBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.PUMP, ManaPumpBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.CORPOREA_CRYSTAL_CUBE, CorporeaCrystalCubeBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.INCENSE_PLATE, IncensePlateBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.HOURGLASS, HoveringHourglassBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.SPARK_CHANGER, SparkTinkererBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.COCOON, CocoonBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.LIGHT_RELAY, LuminizerBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.BELLOWS, BellowsBlockEntityRenderer::new);
		@SuppressWarnings("unchecked")
		BlockEntityRendererProvider<GaiaHeadBlockEntity> gaia = ctx -> (BlockEntityRenderer<GaiaHeadBlockEntity>) (BlockEntityRenderer<?>) new GaiaHeadBlockEntityRenderer(ctx);
		consumer.register(BotaniaBlockEntities.GAIA_HEAD, gaia);
		consumer.register(BotaniaBlockEntities.TERU_TERU_BOZU, TeruTeruBozuBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.AVATAR, AvatarBlockEntityRenderer::new);
		consumer.register(BotaniaBlockEntities.ANIMATED_TORCH, AnimatedTorchBlockEntityRenderer::new);

		for (FlowerEntry<?> entry : BotaniaRegistrars.allFlowerEntries()) {
			registerFlowerRenderer(consumer, entry);
		}
	}

	private static <T extends SpecialFlowerBlockEntity> void registerFlowerRenderer(BERConsumer consumer, FlowerEntry<T> entry) {
		consumer.register(entry.blockEntityType(), SpecialFlowerBlockEntityRenderer::new);
		if (entry.hasSplitFloatingBlockEntity()) {
			consumer.register(entry.floatingBlockEntityType(), SpecialFlowerBlockEntityRenderer::new);
		}
	}

	public static final Supplier<Map<Block, Function<Block, TEISR>>> BE_ITEM_RENDERER_FACTORIES = Suppliers.memoize(() -> Map.ofEntries(
			Map.entry(BotaniaBlocks.manaPylon, PylonBlockEntityRenderer.ItemRenderer::new),
			Map.entry(BotaniaBlocks.naturaPylon, PylonBlockEntityRenderer.ItemRenderer::new),
			Map.entry(BotaniaBlocks.gaiaPylon, PylonBlockEntityRenderer.ItemRenderer::new),
			Map.entry(MythicBotanyBlocks.alfsteelPylon, RenderAlfsteelPylon.ItemRenderer::new),
			Map.entry(MythicBotanyBlocks.yggdrasilBranch, RenderYggdrasilBranch.ItemRenderer::new),
			Map.entry(BotaniaBlocks.teruTeruBozu, TEISR::new),
			Map.entry(BotaniaBlocks.avatar, TEISR::new),
			Map.entry(BotaniaBlocks.bellows, TEISR::new),
			Map.entry(BotaniaBlocks.brewery, TEISR::new),
			Map.entry(BotaniaBlocks.corporeaIndex, TEISR::new),
			Map.entry(BotaniaBlocks.hourglass, TEISR::new)
	));

	private EntityRenderers() {}
}
