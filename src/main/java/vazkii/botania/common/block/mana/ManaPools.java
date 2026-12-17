package vazkii.botania.common.block.mana;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vazkii.botania.api.mana.ManaContainer;
import vazkii.botania.api.state.BotaniaStateProperties.OptionalDyeColor;
import vazkii.botania.common.BotaniaReplica;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntities;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntity;

import java.util.List;
import java.util.Optional;

import static vazkii.botania.api.state.BotaniaStateProperties.OPTIONAL_DYE_COLOR;

/** 稀释、创造和炫彩魔力池。 */
public final class ManaPools {

    private ManaPools() {}

    public static class PoolBlock extends Block implements EntityBlock {

        private static final VoxelShape NORMAL_SHAPE;
        private static final VoxelShape DILUTED_SHAPE;
        private static final VoxelShape CREATIVE_SHAPE;
        private static final VoxelShape NORMAL_SHAPE_INTERACT;
        private static final VoxelShape DILUTED_SHAPE_INTERACT;
        private static final VoxelShape CREATIVE_SHAPE_INTERACT;

        static {
            NORMAL_SHAPE_INTERACT = box(0, 0, 0, 16, 8, 16);
            DILUTED_SHAPE_INTERACT = box(0, 0, 0, 16, 6, 16);
            CREATIVE_SHAPE_INTERACT = box(0, 0, 0, 16, 10, 16);

            VoxelShape cutout = box(2, 2, 2, 14, 16, 14);
            VoxelShape dilutedCutout = box(1, 1, 1, 15, 6, 15);

            NORMAL_SHAPE = Shapes.join(NORMAL_SHAPE_INTERACT, cutout, BooleanOp.ONLY_FIRST);
            DILUTED_SHAPE = Shapes.join(DILUTED_SHAPE_INTERACT, dilutedCutout, BooleanOp.ONLY_FIRST);
            CREATIVE_SHAPE = Shapes.join(CREATIVE_SHAPE_INTERACT, cutout, BooleanOp.ONLY_FIRST);
        }

        public enum Variant {
            DEFAULT,
            CREATIVE,
            DILUTED,
            FABULOUS
        }

        public final Variant variant;

        public PoolBlock(Variant variant, Properties properties) {
            super(properties);
            this.variant = variant;
            registerDefaultState(defaultBlockState().setValue(OPTIONAL_DYE_COLOR, OptionalDyeColor.NONE));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(OPTIONAL_DYE_COLOR);
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            if (variant == Variant.CREATIVE) {
                for (int i = 0; i < 2; i++) {
                    tooltip.add(Component.translatable("botaniamisc.creativePool" + i).withStyle(ChatFormatting.GRAY));
                }
            } else if (variant == Variant.FABULOUS) {
                tooltip.add(Component.translatable("botaniamisc.fabulousPool0").withStyle(ChatFormatting.GRAY));
            }
        }

        @NotNull
        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return switch (variant) {
                case DILUTED -> DILUTED_SHAPE;
                case CREATIVE -> CREATIVE_SHAPE;
                case DEFAULT, FABULOUS -> NORMAL_SHAPE;
            };
        }

        @NotNull
        @Override
        public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
            return switch (variant) {
                case DILUTED -> DILUTED_SHAPE_INTERACT;
                case CREATIVE -> CREATIVE_SHAPE_INTERACT;
                case DEFAULT, FABULOUS -> NORMAL_SHAPE_INTERACT;
            };
        }

        @NotNull
        @Override
        public InteractionResult use(@NotNull BlockState state, Level level, @NotNull BlockPos pos, Player player,
                                     @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof Pool pool)) {
                return super.use(state, level, pos, player, hand, hit);
            }
            ItemStack stack = player.getItemInHand(hand);

            // 花瓣与蘑菇给池染色，黏土球清除颜色
            Optional<DyeColor> itemColor = colorOf(stack);
            if (itemColor.isPresent()) {
                if (!itemColor.equals(pool.getColor())) {
                    pool.setColor(itemColor);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide());
                }
                return InteractionResult.PASS;
            }
            if (stack.is(net.minecraft.world.item.Items.CLAY_BALL) && pool.getColor().isPresent()) {
                pool.setColor(Optional.empty());
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            return super.use(state, level, pos, player, hand, hit);
        }

        /** 依物品注册名推断颜色：{@code botania:<color>_petal} 与 {@code botania:<color>_mushroom}。 */
        private static Optional<DyeColor> colorOf(ItemStack stack) {
            if (stack.isEmpty()) return Optional.empty();
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!"botania".equals(id.getNamespace())) return Optional.empty();
            String path = id.getPath();
            String colorName;
            if (path.endsWith("_petal")) {
                colorName = path.substring(0, path.length() - "_petal".length());
            } else if (path.endsWith("_mushroom")) {
                colorName = path.substring(0, path.length() - "_mushroom".length());
            } else {
                return Optional.empty();
            }
            return Optional.ofNullable(DyeColor.byName(colorName, null));
        }

        @NotNull
        @Override
        public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
            return new Pool(pos, state);
        }

        @Nullable
        @Override
        @SuppressWarnings("unchecked")
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return null;
        }

        @NotNull
        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }

        @Override
        public boolean hasAnalogOutputSignal(BlockState state) {
            return true;
        }

        @Override
        public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
            return level.getBlockEntity(pos) instanceof Pool pool ? Pool.calculateComparatorLevel(pool.getCurrentMana(), pool.getMaxMana()) : 0;
        }
    }

    /**
     * 魔力池方块实体。
     *
     * <p>
     * 移植原模组的魔力存储、注入物品传输、输出模式与钥匙锁定；火花附着与注入配方由后续类接入。
     * 客户端只同步储量与颜色，视觉由方块模型负责。
     * </p>
     */
    public static class Pool extends BotaniaBlockEntity implements ManaContainer {

        public static final long MAX_MANA = 1_000_000L;

        /** 稀释池需要保存亚尔夫海姆晶柱中的魔力，其他池由各自的实现决定。 */
        private final boolean storageEnabled;
        @SaveToDisk
        @SyncToClient
        protected long mana;
        @SaveToDisk
        @SyncToClient
        private int colorId = -1;

        public Pool(BlockPos pos, BlockState state) {
            this(BotaniaBlockEntities.MANA_POOL.get(), pos, state);
        }

        public Pool(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
            this.storageEnabled = state.getBlock() instanceof PoolBlock pool && pool.variant == PoolBlock.Variant.DILUTED;
        }

        // ==================== 储量 ====================

        @Override
        public long getCurrentMana() {
            return storageEnabled ? mana : 0;
        }

        @Override
        public long getMaxMana() {
            return storageEnabled ? 10_000L : MAX_MANA;
        }

        /** 下方是魔力销毁器时视为永不装满。 */
        public boolean isVoidBelow() {
            return level != null && level.getBlockState(worldPosition.below()).getBlock() == BotaniaReplica.BOTANIA.getBlock("mana_void");
        }

        @Override
        public boolean isFull() {
            return !storageEnabled || (!isVoidBelow() && mana >= getMaxMana());
        }

        @Override
        public long addMana(long amount, boolean simulate) {
            if (!storageEnabled || amount <= 0) return 0;
            long room = isVoidBelow() ? amount : Math.max(0, getMaxMana() - mana);
            long change = Math.min(amount, room);
            if (change > 0 && !simulate) {
                setMana(mana + Math.min(change, Math.max(0, getMaxMana() - mana)));
            }
            return change;
        }

        @Override
        public long removeMana(long amount, boolean simulate) {
            if (!storageEnabled) return 0;
            long change = Math.min(amount, mana);
            if (change <= 0) return 0;
            if (!simulate) {
                setMana(mana - change);
            }
            return change;
        }

        protected void setMana(long value) {
            mana = value;
        }

        // ==================== 输出与传输 ====================

        @Override
        public boolean canAutoExtractMana() {
            return true;
        }

        @Override
        public boolean canReceiveManaFromBursts() {
            return true;
        }

        // ==================== 颜色与钥匙 ====================

        public Optional<DyeColor> getColor() {
            return colorId < 0 ? Optional.empty() : Optional.of(DyeColor.byId(colorId));
        }

        public void setColor(Optional<DyeColor> color) {
            int id = color.map(DyeColor::getId).orElse(-1);
            if (id != colorId) {
                colorId = id;
                markDispatchable();
            }
        }

        public long getAvailableSpaceForMana() {
            if (isVoidBelow()) return Long.MAX_VALUE;
            return Math.max(0, getMaxMana() - mana);
        }

        // ==================== 比较器 ====================

        public static int calculateComparatorLevel(long mana, long max) {
            int val = (int) ((double) mana / (double) max * 15.0);
            if (mana > 0) {
                val = Math.max(val, 1);
            }
            return Math.min(val, 15);
        }

        // ==================== 存盘 ====================

        @NotNull
        @Override
        public String toString() {
            return "Pool{" + worldPosition + ", mana=" + mana + "}";
        }
    }
}
