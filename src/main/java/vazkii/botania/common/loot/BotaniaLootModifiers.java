/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.loot;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import static vazkii.botania.common.registry.BotaniaRegistrars.BOTANIA;

public class BotaniaLootModifiers {
	public static final LootItemConditionType TRUE_GUARDIAN_KILLER = BOTANIA.register(Registries.LOOT_CONDITION_TYPE, "true_guardian_killer", new LootItemConditionType(new TrueGuardianKiller.Serializer()));
	public static final LootItemConditionType ENABLE_RELICS = BOTANIA.register(Registries.LOOT_CONDITION_TYPE, "enable_relics", new LootItemConditionType(new EnableRelics.Serializer()));
	public static final LootItemConditionType KILLED_BY_REAL_PLAYER = BOTANIA.register(Registries.LOOT_CONDITION_TYPE, "killed_by_player", new LootItemConditionType(new RealPlayerCondition.Serializer()));
	public static final LootItemFunctionType BIND_UUID = BOTANIA.register(Registries.LOOT_FUNCTION_TYPE, "bind_uuid", new LootItemFunctionType(new BindUuid.Serializer()));

	public static void init() {}

}
