package io.taraxacum.finaltech.util;

import io.taraxacum.common.util.ReflectionUtil;
import org.bukkit.Material;

/**
 * 跨版本 Material 常量适配：Bukkit 在版本升级中会重命名枚举字段（如 CHAIN -> IRON_CHAIN），
 * 直接引用新字段会在旧服务端上抛 NoSuchFieldError，因此运行时按候选名反射解析。
 */
public final class VersionedMaterial {

    public static final Material IRON_CHAIN = resolve("IRON_CHAIN", "CHAIN");
    public static final Material TURTLE_SCUTE = resolve("TURTLE_SCUTE", "SCUTE");
    public static final Material SHORT_GRASS = resolve("SHORT_GRASS", "GRASS");

    private VersionedMaterial() {
    }

    public static Material resolve(String... names) {
        for (String name : names) {
            Object value = ReflectionUtil.getStaticValue(Material.class, name);
            if (value instanceof Material material) {
                return material;
            }
        }
        throw new IllegalStateException("No matching Material found for: " + String.join(", ", names));
    }
}
