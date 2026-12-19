package vazkii.botania.common;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraftforge.data.event.GatherDataEvent;

/**
 * 复刻内容的注册器：只注册对象，不产出数据。
 *
 * <p>
 * 复刻内容的外观与文字都是手写资源，注册器的数据生成会写同一路径，因此这里直接关闭。
 * </p>
 */
public final class BotaniaRegistrate extends GTRegistrate {

    private BotaniaRegistrate(String modId) {
        super(modId);
    }

    public static BotaniaRegistrate create(String modId) {
        return new BotaniaRegistrate(modId);
    }

    @Override
    protected void onData(GatherDataEvent event) {}
}
