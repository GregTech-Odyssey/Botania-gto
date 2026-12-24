package vazkii.botania.common.block.flower.generating;

import com.suried.gtoutils.spatial.LevelSectionScanner;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block_entity.GeneratingFlowerBlockEntity;
import vazkii.botania.api.block_entity.RadiusDescriptor;
import vazkii.botania.common.block.BotaniaFlowerBlocks;
import vazkii.botania.common.block.ExtrabotanyFlowerBlocks;
import vazkii.botania.common.block.flower.functional.DaffomillBlockEntity;
import vazkii.botania.common.handler.ExtraBotanySounds;
import vazkii.botania.common.helper.PlayerHelper;
import vazkii.botania.extrabotany.api.block.PassiveFlower;
import vazkii.botania.extrabotany.api.level.Wind;
import vazkii.botania.extrabotany.common.lib.ExtraBotanyTags;
import vazkii.botania.extrabotany.common.lib.LibAdvancementNames;
import vazkii.botania.extrabotany.common.util.SoundEventUtil;
import vazkii.botania.extrabotany.xplat.ExtraBotanyConfig;

import java.util.ArrayList;

import static vazkii.botania.extrabotany.common.lib.ResourceLocationHelper.prefix;

public class BellflowerBlockEntity extends GeneratingFlowerBlockEntity implements PassiveFlower {

	public static final String TAG_DYING = "dying";

	public static int MAX_MANA = 300;
	public static final double GENERATE_MODIFY = 1;
	private static final int SPACE_REQUIRE = 2;
	private static final double WIND_LEVEL_MODIFY = 0.5D;

	private int passiveDecayTicks;
	private boolean dying;
	private int dyingTicks;

	public BellflowerBlockEntity(BlockPos pos, BlockState state) {
		super(ExtrabotanyFlowerBlocks.BELLFLOWER, pos, state);
	}

	@Override
	public void tickFlower() {
		super.tickFlower();

		if (isDying()) {
			sync();
			dyingAnime();
			dyingTicks++;
			return;
		}

		if (getLevel().isClientSide()) {
			return;
		}

		checkToDecay(this);

		if (!getLevel().canSeeSky(getEffectivePos())) {
			return;
		}

		if (ticksExisted % 5 != 0) {
			return;
		}

		if (ticksExisted % (20 * 5) == 0 && getLevel().getRandom().nextInt(2) == 0) {
			getLevel().playSound(null, getEffectivePos(), ExtraBotanySounds.BELL_FLOWER_RING, SoundSource.BLOCKS,
					0.5F, SoundEventUtil.randomPitch(getLevel()));
		}
		addMana(Math.max(0, getGenerateMana()));
		sync();
	}

	private void dyingAnime() {
		if (dyingTicks < 3 * 20) {
			if (dyingTicks % 10 == 0) {
				for (int i = 0; i < 3; i++) {
					double offsetX = getLevel().getRandom().nextDouble() * 2 - 1;
					double offsetY = getLevel().getRandom().nextDouble() * 0.5;
					double offsetZ = getLevel().getRandom().nextDouble() * 2 - 1;

					Vec3 particlePos = Vec3.atCenterOf(getBlockPos())
							.add(offsetX, offsetY, offsetZ);

					getLevel().addParticle(
							ParticleTypes.ANGRY_VILLAGER,
							particlePos.x,
							particlePos.y,
							particlePos.z,
							0, 0.05, 0
					);
				}
			}
			return;
		}
		if (getLevel().isClientSide()) {
			return;
		}
		getLevel().destroyBlock(getBlockPos(), false);
		if (Blocks.DEAD_BUSH.defaultBlockState().canSurvive(getLevel(), getBlockPos())) {
			getLevel().setBlockAndUpdate(getBlockPos(), Blocks.DEAD_BUSH.defaultBlockState());
		}

		var players = PlayerHelper.getRealPlayersIn(getLevel(), new AABB(getBlockPos()).inflate(16));
		for (var player : players) {
			if (PlayerHelper.hasAdvancement((ServerPlayer) player, prefix("main/" + LibAdvancementNames.A_BALDRUPT))) {
				continue;
			}
			PlayerHelper.grantCriterion((ServerPlayer) player, prefix("main/" + LibAdvancementNames.A_BALDRUPT), "code_triggered");
		}
	}

	public int getGenerateMana() {
		double windLevel = Wind.instance().getWindLevel(getLevel(), new Vec3(getEffectivePos().getX(), getEffectivePos().getY(), getEffectivePos().getZ()));
		double negativeBlockModify = countNegativeBlocks();

		return (int) (((windLevel - negativeBlockModify) * getWindLevelModify()) * getGenerateModify());
	}

	public int countNegativeBlocks() {
		int negative = 0;

		BlockPos pos = getEffectivePos();
		int range = getSpaceRequire();
		var candidates = new ArrayList<BlockPos>();
		LevelSectionScanner.betweenClosed(getLevel(), pos.offset(-range, 0, -range), pos.offset(range, range, range),
				state -> !state.isAir(), (state, candidate) -> !candidate.equals(pos), Integer.MAX_VALUE, candidates);
		for (BlockPos pos_ : candidates) {
			BlockState state = getLevel().getBlockState(pos_);
			if (state.is(ExtrabotanyFlowerBlocks.bellflower) || state.is(ExtrabotanyFlowerBlocks.bellflowerFloating)) {
				negative++;
			}
			if (!state.isAir() && !state.is(ExtraBotanyTags.Blocks.BELLFLOWER_IGNORE)) {
				negative++;
			}

			if (state.is(BotaniaFlowerBlocks.daffomill) || state.is(BotaniaFlowerBlocks.daffomillFloating)) {
				checkBeBlew(pos_);
			}
		}

		return negative;
	}

	public void checkBeBlew(BlockPos daffomillPos) {
		var tile = getLevel().getBlockEntity(daffomillPos);
		if (!(tile instanceof DaffomillBlockEntity daffomill)) {
			return;
		}
		if (daffomill.redstoneSignal > 0) {
			return;
		}
		if (daffomill.getWindTicks() <= 0) {
			return;
		}
		var aabb = daffomill.aabbForOrientation();
		Vec3 posVec = Vec3.atCenterOf(getBlockPos());

		if (!aabb.contains(posVec)) {
			return;
		}

		dying = true;
	}

	public int getSpaceRequire() {
		return SPACE_REQUIRE;
	}

	public double getWindLevelModify() {
		return WIND_LEVEL_MODIFY;
	}

	public double getGenerateModify() {
		return ExtraBotanyConfig.common().bellflowerGenerateModify();
	}

	@Override
	public int getMaxMana() {
		return ExtraBotanyConfig.common().bellflowerMaxMana();
	}

	@Override
	public int getColor() {
		return 0xFFFF99;
	}

	@Override
	public @Nullable RadiusDescriptor getRadius() {
		return null;
	}

	@Override
	public void readFromPacketNBT(CompoundTag cmp) {
		super.readFromPacketNBT(cmp);
		setPassiveDecayTicks(cmp.getInt(TAG_PASSIVE_DECAY_TICKS));
		dying = cmp.getBoolean(TAG_DYING);
	}

	@Override
	public void writeToPacketNBT(CompoundTag cmp) {
		super.writeToPacketNBT(cmp);
		cmp.putInt(TAG_PASSIVE_DECAY_TICKS, getPassiveDecayTicks());
		cmp.putBoolean(TAG_DYING, dying);
	}

	@Override
	public int getPassiveDecayTicks() {
		return passiveDecayTicks;
	}

	@Override
	public void setPassiveDecayTicks(int ticks) {
		this.passiveDecayTicks = ticks;
	}

	public boolean isDying() {
		return dying;
	}

	public static class WandHud extends BindableFlowerWandHud<BellflowerBlockEntity> {
		public WandHud(BellflowerBlockEntity flower) {
			super(flower);
		}

		@Override
		public void renderHUD(GuiGraphics gui, Minecraft mc) {
			double windLevel = Wind.instance().getWindLevel(flower.getLevel(), new Vec3(flower.getEffectivePos().getX(), flower.getEffectivePos().getY(), flower.getEffectivePos().getZ()));

			if (flower.isDying()) {
				windLevel = 999;
			}

			Component component = Component.translatable(
					"message.extrabotany.chat.wind_level",
					String.format("%.2f", windLevel)
			);
			int halfWidth = (mc.font.width(component) + 24) / 2;
			int centerX = mc.getWindow().getGuiScaledWidth() / 2;
			int centerY = mc.getWindow().getGuiScaledHeight() / 2;

			super.renderHUD(gui, mc, halfWidth + 2, halfWidth + 2, 48);
			gui.drawString(mc.font, component, centerX - halfWidth + 12, centerY + 34, !flower.isDying() ? 0xFFFFFF : ChatFormatting.DARK_RED.getColor());
		}
	}
}
