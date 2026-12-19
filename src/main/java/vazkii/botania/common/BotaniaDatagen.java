package vazkii.botania.common;

import net.minecraftforge.data.event.GatherDataEvent;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import vazkii.botania.Botania;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 植物魔法自己的数据校验：复刻内容在语言文件里登记名字，数据生成时检查有没有漏。
 *
 * <p>
 * 语言文件是手写资源，不再由主模组的语言生成器代写；漏登记的键会在这里报出来，
 * 避免新内容只显示注册名。繁体语言只提示、不阻断。
 * </p>
 */
public final class BotaniaDatagen {

    private static final String[] REQUIRED_LOCALES = { "en_us", "zh_cn" };
    private static final String WARNING_LOCALE = "zh_tw";

    private BotaniaDatagen() {}

    public static void onGatherData(GatherDataEvent event) {
        if (!event.includeClient() && !event.includeServer()) return;

        Map<String, ObjectOpenHashSet<String>> namespaces = new Object2ObjectOpenHashMap<>();
        for (String key : BotaniaLang.keys()) {
            namespaces.computeIfAbsent(namespaceOf(key), ns -> new ObjectOpenHashSet<>()).add(key);
        }

        StringBuilder missing = new StringBuilder();
        for (Map.Entry<String, ObjectOpenHashSet<String>> entry : namespaces.entrySet()) {
            String namespace = entry.getKey();
            ObjectOpenHashSet<String> keys = entry.getValue();
            for (String locale : REQUIRED_LOCALES) {
                ObjectOpenHashSet<String> absent = missingKeys(namespace, locale, keys);
                if (absent == null) {
                    missing.append("  assets/").append(namespace).append("/lang/").append(locale).append(".json 缺失，共 ").append(keys.size()).append(" 条\n");
                } else if (!absent.isEmpty()) {
                    missing.append("  ").append(namespace).append('/').append(locale).append(" 缺少 ").append(absent.size()).append(" 条：").append(sample(absent)).append('\n');
                }
            }
            ObjectOpenHashSet<String> absent = missingKeys(namespace, WARNING_LOCALE, keys);
            if (absent != null && !absent.isEmpty()) {
                Botania.LOGGER.warn("Botania {} 语言缺少 {} 条复刻内容的名字（{}）：{}", WARNING_LOCALE, absent.size(), namespace, sample(absent));
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Botania 复刻内容缺少语言条目（请补到 Botania/src/main/resources/assets/<命名空间>/lang）：\n" + missing);
        }
    }

    /** 返回缺失的键；语言文件不存在时返回 null。 */
    private static ObjectOpenHashSet<String> missingKeys(String namespace, String locale, ObjectOpenHashSet<String> keys) {
        JsonObject lang = readLang(namespace, locale);
        if (lang == null) return null;
        ObjectOpenHashSet<String> absent = new ObjectOpenHashSet<>();
        for (String key : keys) {
            if (!lang.has(key)) absent.add(key);
        }
        return absent;
    }

    private static JsonObject readLang(String namespace, String locale) {
        String path = "/assets/" + namespace + "/lang/" + locale + ".json";
        try (var stream = BotaniaDatagen.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) return null;
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (Exception e) {
            throw new IllegalStateException("读取语言文件失败: " + path, e);
        }
    }

    private static String sample(ObjectOpenHashSet<String> keys) {
        StringBuilder builder = new StringBuilder();
        int shown = 0;
        for (String key : keys) {
            if (shown == 8) {
                builder.append("…");
                break;
            }
            if (shown > 0) builder.append(", ");
            builder.append(key);
            shown++;
        }
        return builder.toString();
    }

    private static String namespaceOf(String key) {
        if (key.startsWith("block.") || key.startsWith("item.") || key.startsWith("entity.") || key.startsWith("itemGroup.")) {
            int start = key.indexOf('.') + 1;
            int end = key.indexOf('.', start);
            return end > start ? key.substring(start, end) : key.substring(start);
        }
        return "botania";
    }
}
