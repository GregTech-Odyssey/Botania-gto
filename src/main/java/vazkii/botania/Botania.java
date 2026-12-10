package vazkii.botania;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vazkii.botania.common.BotaniaRegistration;

/**
 * 模组入口：内容注册、客户端接线与数据校验都由植物魔法自己挂到本模组的事件总线上。
 *
 * <p>
 * 与主模组合编译的开发构建里这个类不会加载（主模组没有 botania 的 mods.toml 条目），
 * 那种构建由主模组代为调用 {@link BotaniaRegistration}。
 * </p>
 */
@Mod("botania")
public final class Botania {

    public static final Logger LOGGER = LoggerFactory.getLogger("Botania");

    public Botania() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BotaniaRegistration.register(bus);
        if (FMLEnvironment.dist.isClient()) {
            BotaniaRegistration.registerClient(bus);
        }
    }
}
