package top.kzre.colorutils.space;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 色彩空间注册表与名称常量。
 */
public final class ColorSpaces {

    // ── 名称常量 ──────────────────────────────────────────
    public static final String SRGB = "srgb";
    public static final String ADOBE_RGB = "adobe-rgb";
    public static final String DISPLAY_P3 = "display-p3";
    public static final String PROPHOTO_RGB = "prophoto-rgb";
    public static final String BT2020 = "bt2020";

    private static final Map<String, ColorSpace> SPACE_MAP = new ConcurrentHashMap<>();

    static {
        register(new Srgb());
        register(new AdobeRgb());
        register(new DisplayP3());
        register(new ProPhotoRgb());
        register(new Bt2020());
    }

    private ColorSpaces() {}

    /**
     * 注册色彩空间。若名称已存在则覆盖。
     */
    public static void register(ColorSpace space) {
        SPACE_MAP.put(space.name(), space);
    }

    /**
     * 根据名称获取色彩空间实例。
     * @throws IllegalArgumentException 若名称未注册
     */
    public static ColorSpace get(String name) {
        ColorSpace space = SPACE_MAP.get(name);
        if (space == null) {
            throw new IllegalArgumentException("Unknown color space: " + name);
        }
        return space;
    }

    /** 检查名称是否已注册 */
    public static boolean contains(String name) {
        return SPACE_MAP.containsKey(name);
    }
}