package vazkii.botania.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import vazkii.botania.extrabotany.common.entity.AuraFireEntity;
import vazkii.botania.extrabotany.common.entity.HolyWaterGrenadeEntity;
import vazkii.botania.extrabotany.common.entity.MagicLandMineEntity;
import vazkii.botania.extrabotany.common.entity.SkullLandMineEntity;
import vazkii.botania.extrabotany.common.entity.SkullMissileEntity;
import vazkii.botania.extrabotany.common.entity.gaia.Gaia;
import vazkii.botania.extrabotany.common.entity.gaia.GaiaIII;
import vazkii.botania.extrabotany.common.lib.LibEntityNames;

import static vazkii.botania.common.registry.BotaniaRegistrars.EXTRABOTANY;

public class ExtraBotanyEntityType {
	public static final EntityType<AuraFireEntity> AURA_FIRE = EXTRABOTANY.entity(LibEntityNames.AURA_FIRE.getPath(),
			EntityType.Builder.<AuraFireEntity>of(AuraFireEntity::new, MobCategory.MISC)
					.sized(0, 0)
					.noSummon()
					.updateInterval(10)
					.clientTrackingRange(10)
					.build(LibEntityNames.AURA_FIRE.toString()));

	public static final EntityType<Gaia> GAIA_LEGACY = EXTRABOTANY.entity(LibEntityNames.GAIA_LEGACY.getPath(),
			EntityType.Builder.<Gaia>of(Gaia::new, MobCategory.MONSTER)
					.sized(0.6F, 1.8F)
					.fireImmune()
					.clientTrackingRange(10)
					.updateInterval(10)
					.build(LibEntityNames.GAIA_LEGACY.toString()));

	public static final EntityType<MagicLandMineEntity> MAGIC_LANDMINE = EXTRABOTANY.entity(LibEntityNames.MAGIC_LANDMINE.getPath(),
			EntityType.Builder.<MagicLandMineEntity>of(MagicLandMineEntity::new, MobCategory.MISC)
					.sized(5F, 0.1F)
					.clientTrackingRange(8)
					.updateInterval(40)
					.build(LibEntityNames.MAGIC_LANDMINE.toString()));

	public static final EntityType<GaiaIII> GAIA_III = EXTRABOTANY.entity(LibEntityNames.GAIA_III.getPath(),
			EntityType.Builder.<GaiaIII>of(GaiaIII::new, MobCategory.MONSTER)
					.sized(0.6F, 1.8F)
					.fireImmune()
					.clientTrackingRange(10)
					.updateInterval(10)
					.build(LibEntityNames.GAIA_III.toString()));

	public static final EntityType<SkullMissileEntity> SKULL_MISSILE = EXTRABOTANY.entity(LibEntityNames.SKULL_MISSILE.getPath(),
			EntityType.Builder.<SkullMissileEntity>of(SkullMissileEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(4)
					.updateInterval(2)
					.build(LibEntityNames.SKULL_MISSILE.toString()));

	public static final EntityType<SkullLandMineEntity.Default> SKULL_LANDMINE_BLUE = EXTRABOTANY.entity(LibEntityNames.SKULL_LANDMINE_BLUE.getPath(),
			EntityType.Builder.<SkullLandMineEntity.Default>of(SkullLandMineEntity.Default::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(8)
					.updateInterval(40)
					.build(LibEntityNames.SKULL_LANDMINE_BLUE.toString()));

	public static final EntityType<SkullLandMineEntity.Danger> SKULL_LANDMINE_RED = EXTRABOTANY.entity(LibEntityNames.SKULL_LANDMINE_RED.getPath(),
			EntityType.Builder.<SkullLandMineEntity.Danger>of(SkullLandMineEntity.Danger::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(8)
					.updateInterval(40)
					.build(LibEntityNames.SKULL_LANDMINE_RED.toString()));

	public static final EntityType<SkullLandMineEntity.Disarm> SKULL_LANDMINE_GREEN = EXTRABOTANY.entity(LibEntityNames.SKULL_LANDMINE_GREEN.getPath(),
			EntityType.Builder.<SkullLandMineEntity.Disarm>of(SkullLandMineEntity.Disarm::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(8)
					.updateInterval(40)
					.build(LibEntityNames.SKULL_LANDMINE_GREEN.toString()));

	public static final EntityType<HolyWaterGrenadeEntity> HOLY_WATER_GRENADE = EXTRABOTANY.entity(LibEntityNames.HOLY_WATER_GRENADE.getPath(),
			EntityType.Builder.<HolyWaterGrenadeEntity>of(HolyWaterGrenadeEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(LibEntityNames.HOLY_WATER_GRENADE.toString()));

	static {
		EXTRABOTANY.entityAttributes(GAIA_LEGACY, Gaia::createGaiaAttributes);
		EXTRABOTANY.entityAttributes(GAIA_III, GaiaIII::createGaiaAttributes);
	}

	public static void init() {}
}
