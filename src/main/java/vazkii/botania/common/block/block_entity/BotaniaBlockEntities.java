package vazkii.botania.common.block.block_entity;

import com.gto.registrate.util.entry.BlockEntityEntry;

import vazkii.botania.common.BotaniaBlocks;
import vazkii.botania.common.MythicBotanyBlocks;
import vazkii.botania.common.block.mana.ManaPools;

import static vazkii.botania.common.BotaniaRegistration.BOTANIA;

/**
 * 复刻内容的方块实体注册表。
 *
 * <p>
 * 创造、稀释和炫彩池共用独立的方块实体类型，普通池的 {@code botania:mana_pool} 留给 GT 机器；
 * 三种水晶共用一套方块实体与渲染器。
 * </p>
 */
public final class BotaniaBlockEntities {

    private BotaniaBlockEntities() {}

    public static void init() {}

    public static final BlockEntityEntry<AbandonedApothecaryBlockEntity> ABANDONED_APOTHECARY = BOTANIA
            .<AbandonedApothecaryBlockEntity>blockEntity("abandoned_apothecary", AbandonedApothecaryBlockEntity::new)
            .validBlocks(BotaniaBlocks.APOTHECARY_FOREST, BotaniaBlocks.APOTHECARY_PLAINS, BotaniaBlocks.APOTHECARY_MOUNTAIN,
                    BotaniaBlocks.APOTHECARY_FUNGAL, BotaniaBlocks.APOTHECARY_SWAMP, BotaniaBlocks.APOTHECARY_DESERT,
                    BotaniaBlocks.APOTHECARY_TAIGA, BotaniaBlocks.APOTHECARY_MESA, BotaniaBlocks.APOTHECARY_MOSSY,
                    BotaniaBlocks.APOTHECARY_LIVINGROCK, BotaniaBlocks.APOTHECARY_DEEPSLATE)
            .register();

    public static final BlockEntityEntry<ManaPools.Pool> MANA_POOL = BOTANIA.<ManaPools.Pool>blockEntity("mana_pool_variants", ManaPools.Pool::new)
            .validBlocks(
                    BotaniaBlocks.CREATIVE_POOL,
                    BotaniaBlocks.DILUTED_POOL,
                    BotaniaBlocks.FABULOUS_POOL)
            .register();

    public static final BlockEntityEntry<BotaniaBlockEntity> CORPOREA_INDEX = BOTANIA
            .<BotaniaBlockEntity>blockEntity("corporea_index", BotaniaBlockEntity::new)
            .validBlocks(BotaniaBlocks.CORPOREA_INDEX)
            .register();

    public static final BlockEntityEntry<TileReturnPortal> RETURN_PORTAL = BOTANIA
            .<TileReturnPortal>blockEntity("return_portal", TileReturnPortal::new)
            .validBlocks(MythicBotanyBlocks.MB_RETURN_PORTAL)
            .register();

    public static final BlockEntityEntry<PylonBlockEntity> PYLON = BOTANIA
            .<PylonBlockEntity>blockEntity("pylon", PylonBlockEntity::new)
            .validBlocks(
                    BotaniaBlocks.MANA_PYLON,
                    BotaniaBlocks.NATURA_PYLON,
                    BotaniaBlocks.GAIA_PYLON,
                    MythicBotanyBlocks.MB_ALFSTEEL_PYLON)
            .register();
}
