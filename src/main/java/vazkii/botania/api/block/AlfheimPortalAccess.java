package vazkii.botania.api.block;

/**
 * 精灵门方块实体的公共访问接口。
 *
 * <p>
 * 精灵门核心改由整合包注册成机器方块后，客户端计时与渲染仍需要知道门是否激活。
 * 实现方返回当前激活状态、已开启时长与门面朝向。
 * </p>
 */
public interface AlfheimPortalAccess {

    boolean isPortalActive();

    int getPortalTicksOpen();

    /** 0 = 关闭，1 = 沿 X 轴的门面，2 = 沿 Z 轴的门面。 */
    int getPortalOrientation();
}
