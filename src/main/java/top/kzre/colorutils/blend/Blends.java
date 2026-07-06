package top.kzre.colorutils.blend;

import top.kzre.colorutils.composite.PorterDuff;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 混合模式调度工具，支持纯 RGB 和带 alpha 的混合。
 */
public final class Blends {

    private Blends() {}

    // ── 模式名称常量 ──────────────────────────────────────
    public static final String NORMAL = "normal";
    public static final String DISSOLVE = "dissolve";
    public static final String MULTIPLY = "multiply";
    public static final String SCREEN = "screen";
    public static final String OVERLAY = "overlay";
    public static final String HARD_LIGHT = "hard-light";
    public static final String SOFT_LIGHT = "soft-light";
    public static final String DARKEN = "darken";
    public static final String LIGHTEN = "lighten";
    public static final String DIFFERENCE = "difference";
    public static final String EXCLUSION = "exclusion";
    public static final String COLOR_DODGE = "color-dodge";
    public static final String COLOR_BURN = "color-burn";
    public static final String LINEAR_LIGHT = "linear-light";
    public static final String VIVID_LIGHT = "vivid-light";
    public static final String PIN_LIGHT = "pin-light";
    public static final String HARD_MIX = "hard-mix";
    public static final String SUBTRACT = "subtract";
    public static final String DIVIDE = "divide";
    public static final String LINEAR_BURN = "linear-burn";
    public static final String LINEAR_DODGE = "linear-dodge";

    @FunctionalInterface
    private interface BlendOperation {
        double[] apply(double[] b, double[] s);
    }

    private static final Map<String, BlendOperation> BLEND_MAP = new HashMap<>();
    static {
        // 溶解模式不在此注册，它需要 alpha，由带alpha的接口单独处理
        BLEND_MAP.put(NORMAL,       BlendModes::normal);
        BLEND_MAP.put(MULTIPLY,     BlendModes::multiply);
        BLEND_MAP.put(SCREEN,       BlendModes::screen);
        BLEND_MAP.put(OVERLAY,      BlendModes::overlay);
        BLEND_MAP.put(HARD_LIGHT,   BlendModes::hardLight);
        BLEND_MAP.put(SOFT_LIGHT,   BlendModes::softLight);
        BLEND_MAP.put(DARKEN,       BlendModes::darken);
        BLEND_MAP.put(LIGHTEN,      BlendModes::lighten);
        BLEND_MAP.put(DIFFERENCE,   BlendModes::difference);
        BLEND_MAP.put(EXCLUSION,    BlendModes::exclusion);
        BLEND_MAP.put(COLOR_DODGE,  BlendModes::colorDodge);
        BLEND_MAP.put(COLOR_BURN,   BlendModes::colorBurn);
        BLEND_MAP.put(LINEAR_LIGHT, BlendModes::linearLight);
        BLEND_MAP.put(VIVID_LIGHT,  BlendModes::vividLight);
        BLEND_MAP.put(PIN_LIGHT,    BlendModes::pinLight);
        BLEND_MAP.put(HARD_MIX,     BlendModes::hardMix);
        BLEND_MAP.put(SUBTRACT,     BlendModes::subtract);
        BLEND_MAP.put(DIVIDE,       BlendModes::divide);
        BLEND_MAP.put(LINEAR_BURN,  BlendModes::linearBurn);
        BLEND_MAP.put(LINEAR_DODGE, BlendModes::linearDodge);
    }

    /**
     * 纯 RGB 混合（无 alpha）。dissolve 模式会抛出异常。
     *
     * @param mode     模式名称，见本类常量
     * @param backdrop 背景色 [r, g, b]
     * @param source   源颜色 [r, g, b]
     * @return 混合结果 [r, g, b]
     */
    public static double[] blend(String mode, double[] backdrop, double[] source) {
        if (DISSOLVE.equals(mode)) {
            throw new IllegalArgumentException(
                    "Dissolve mode requires alpha; use blendWithAlpha");
        }
        BlendOperation op = BLEND_MAP.get(mode);
        if (op == null) {
            throw new IllegalArgumentException("Unknown blend mode: " + mode);
        }
        return op.apply(backdrop, source);
    }

    /**
     * 带 alpha 的混合，使用默认随机源（ThreadLocalRandom）。
     *
     * @param mode         模式名称
     * @param backdropRGBA 背景色 [r, g, b, a]
     * @param sourceRGBA   源颜色 [r, g, b, a]
     * @return 混合结果 [r, g, b, a]
     */
    public static double[] blendWithAlpha(String mode, double[] backdropRGBA, double[] sourceRGBA) {
        return blendWithAlpha(mode, backdropRGBA, sourceRGBA, ThreadLocalRandom.current());
    }

    /**
     * 带 alpha 的混合，可指定随机源（用于溶解模式的可重现性）。
     */
    public static double[] blendWithAlpha(String mode, double[] backdropRGBA,
                                          double[] sourceRGBA, Random rng) {
        if (!DISSOLVE.equals(mode)) {
            // 提取 RGB 分量进行混合
            double[] blendedRgb = blend(mode,
                    new double[]{backdropRGBA[0], backdropRGBA[1], backdropRGBA[2]},
                    new double[]{sourceRGBA[0], sourceRGBA[1], sourceRGBA[2]});
            double[] blendedRgba = {
                    blendedRgb[0], blendedRgb[1], blendedRgb[2], sourceRGBA[3]
            };
            return PorterDuff.over(backdropRGBA, blendedRgba);
        } else {
            // 溶解模式
            double opacity = sourceRGBA[3];
            boolean pickSource = rng.nextDouble() < opacity;
            double[] blendedRgb = pickSource
                    ? new double[]{sourceRGBA[0], sourceRGBA[1], sourceRGBA[2]}
                    : new double[]{backdropRGBA[0], backdropRGBA[1], backdropRGBA[2]};
            double[] blendedRgba = {
                    blendedRgb[0], blendedRgb[1], blendedRgb[2], opacity
            };
            return PorterDuff.over(backdropRGBA, blendedRgba);
        }
    }
}