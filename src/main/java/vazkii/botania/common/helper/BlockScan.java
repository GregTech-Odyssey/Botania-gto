package vazkii.botania.common.helper;

import com.google.common.collect.AbstractIterator;
import com.suried.gtoutils.spatial.LevelSectionScanner;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/** 按 X、Y、Z 顺序逐行读取区段，允许调用方提前停止，避免加载后续区块。 */
public final class BlockScan {
	private BlockScan() {}

	public static Iterable<BlockPos> xyz(Level level, BlockPos center, int rangeX, int rangeY, int rangeZ, Predicate<BlockState> match) {
		return () -> new AbstractIterator<>() {
			private final LevelSectionScanner sections = new LevelSectionScanner(level);
			private final int minX = center.getX() - rangeX;
			private final int minY = center.getY() - rangeY;
			private final int minZ = center.getZ() - rangeZ;
			private long checked;
			private long empty;
			private int x = minX;
			private int y = minY;
			private int z = minZ;

			private long sectionBit() {
				int dx = (x >> 4) - (minX >> 4);
				int dy = (y >> 4) - (minY >> 4);
				int dz = (z >> 4) - (minZ >> 4);
				return (dx | dy | dz) < 4 ? 1L << (dx * 16 + dy * 4 + dz) : 0;
			}

			@Override
			protected BlockPos computeNext() {
				for (; x <= center.getX() + rangeX; x++, y = minY) {
					for (; y <= center.getY() + rangeY; y++, z = minZ) {
						while (z <= center.getZ() + rangeZ) {
							int last = Math.min(z | 15, center.getZ() + rangeZ);
							long bit = sectionBit();
							if ((empty & bit) != 0) {
								z = last + 1;
								continue;
							}
							BlockState uniform = sections.seek(x >> 4, y >> 4, z >> 4);
							if ((checked & bit) == 0) {
								checked |= bit;
								if (uniform == null ? !sections.mayContain(match) : !match.test(uniform)) {
									empty |= bit;
									z = last + 1;
									continue;
								}
							}
							while (z <= last) {
								int current = z++;
								if (uniform != null || match.test(sections.get(x & 15, y & 15, current & 15))) {
									return new BlockPos(x, y, current);
								}
							}
						}
					}
				}
				return endOfData();
			}
		};
	}
}
