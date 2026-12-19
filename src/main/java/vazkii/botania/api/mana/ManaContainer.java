package vazkii.botania.api.mana;

/** 方块、物品和网络共用的魔力容器。存取返回实际变化量，模拟时不修改库存。 */
public interface ManaContainer {

    /** 当前存量。转移结算以存取返回值为准。 */
    long getCurrentMana();

    /** 最大容量。只转发、不储存魔力的容器可以返回 0。 */
    long getMaxMana();

    default boolean isFull() {
        return getCurrentMana() >= getMaxMana();
    }

    default long getMaxIORate() {
        return Long.MAX_VALUE;
    }

    /** 按速率倍数计算本次上限，溢出时取 Long.MAX_VALUE。 */
    default long getMaxTransfer(int rateMultiplier) {
        if (rateMultiplier <= 0) return 0;
        long rate = getMaxIORate();
        if (rate <= 0) return 0;
        return rate > Long.MAX_VALUE / rateMultiplier ? Long.MAX_VALUE : rate * rateMultiplier;
    }

    /** 两参数存取不附加倍率限制，实际接收量由容器决定。 */
    long addMana(long amount, boolean simulate);

    long removeMana(long amount, boolean simulate);

    default long addMana(long amount, int rateMultiplier, boolean simulate) {
        return addMana(Math.min(amount, getMaxTransfer(rateMultiplier)), simulate);
    }

    default long removeMana(long amount, int rateMultiplier, boolean simulate) {
        return removeMana(Math.min(amount, getMaxTransfer(rateMultiplier)), simulate);
    }

    default boolean canReceiveManaFromBursts() {
        return false;
    }

    /** 是否允许相邻管道主动抽取。 */
    default boolean canAutoExtractMana() {
        return false;
    }

    /** 是否允许抽取仓或存储总线抽取。 */
    default boolean canExtractMana() {
        return canAutoExtractMana();
    }

    /** 模拟接收，再按实际扣除量交付，剩余部分退回来源。 */
    static long transfer(ManaContainer from, ManaContainer to, long amount) {
        if (amount <= 0 || from == to) return 0;
        long room = to.addMana(amount, true);
        long taken = room > 0 ? from.removeMana(room, false) : 0;
        if (taken <= 0) return 0;
        long given = to.addMana(taken, false);
        if (given < taken) from.addMana(taken - given, false);
        return given;
    }
}
