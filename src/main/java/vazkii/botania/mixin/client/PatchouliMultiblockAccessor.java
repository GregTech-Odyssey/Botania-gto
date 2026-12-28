/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import vazkii.patchouli.common.multiblock.AbstractMultiblock;

import java.util.Map;

@Mixin(value = AbstractMultiblock.class, remap = false)
public interface PatchouliMultiblockAccessor {
	@Accessor("world")
	Level botania$getWorld();

	@Accessor("teCache")
	Map<BlockPos, BlockEntity> botania$getTeCache();
}
