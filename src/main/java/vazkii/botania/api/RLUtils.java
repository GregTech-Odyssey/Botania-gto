package vazkii.botania.api;

import net.minecraft.resources.ResourceLocation;

/** 植物魔法独立编译，资源路径工具不依赖 GTOLib 或可选联动模组。 */
public final class RLUtils {

    private RLUtils() {}

    private static ResourceLocation fromNamespaceAndPath(String namespace, String path) {
        return new ResourceLocation(namespace, path, null);
    }

    public static ResourceLocation bot(String path) {
        return fromNamespaceAndPath("botania", path);
    }

    public static ResourceLocation exbot(String path) {
        return fromNamespaceAndPath("extrabotany", path);
    }

    public static ResourceLocation mybot(String path) {
        return fromNamespaceAndPath("mythicbotany", path);
    }

    public static ResourceLocation ae(String path) {
        return fromNamespaceAndPath("ae2", path);
    }
}
