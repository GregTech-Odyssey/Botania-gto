package vazkii.botania.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;

import vazkii.botania.mythicbotany.MythicBotany;
import vazkii.botania.mythicbotany.alfheim.content.AlfPixie;
import vazkii.botania.mythicbotany.mjoellnir.Mjoellnir;

import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

public class MythicBotanyEntities {
	public static final EntityType<AlfPixie> alfPixie = MYTHICBOTANY.entity("alf_pixie",
			EntityType.Builder.<AlfPixie>of(AlfPixie::new, MobCategory.CREATURE)
					.sized(1, 1)
					.setUpdateInterval(3)
					.setTrackingRange(16)
					.setShouldReceiveVelocityUpdates(true)
					.build(MythicBotany.MOD_ID + "_alf_pixie"));
	public static final EntityType<Mjoellnir> mjoellnir = MYTHICBOTANY.entity("mjoellnir",
			EntityType.Builder.<Mjoellnir>of(Mjoellnir::new, MobCategory.MISC)
					.sized(0.6f, 0.9f)
					.clientTrackingRange(20)
					.build(MythicBotany.MOD_ID + "_mjoellnir"));

	static {
		MYTHICBOTANY.entityAttributeSupplier(alfPixie, AlfPixie::entityAttributes);
	}

	public static void createSpawnPlacement(SpawnPlacementRegisterEvent event) {
		event.register(alfPixie, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AlfPixie::canSpawnAt, SpawnPlacementRegisterEvent.Operation.REPLACE);
	}

	public static void init() {}
}
