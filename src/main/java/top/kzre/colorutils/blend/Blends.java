package top.kzre.colorutils.blend;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 混合模式调度工具，支持纯 RGB 和带 alpha 的混合。
 * 精度 float，无高阶函数，直接调用 BlendModes 静态方法。
 */
public final class Blends {

    private Blends() {}

    // ── 模式名称常量（保持不变）───────────────────────────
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

    /**
     * 纯 RGB 混合（无 alpha），float 版本。dissolve 模式会抛异常。
     */
    public static float[] blend(String mode, float[] backdrop, float[] source) {
        if (DISSOLVE.equals(mode)) {
            throw new IllegalArgumentException(
                    "Dissolve mode requires alpha; use blendWithAlpha");
        }
        // 直接根据模式名称调用 BlendModes 的静态方法
        switch (mode) {
            case NORMAL:       return BlendModes.normal(backdrop, source);
            case MULTIPLY:     return BlendModes.multiply(backdrop, source);
            case SCREEN:       return BlendModes.screen(backdrop, source);
            case OVERLAY:      return BlendModes.overlay(backdrop, source);
            case HARD_LIGHT:   return BlendModes.hardLight(backdrop, source);
            case SOFT_LIGHT:   return BlendModes.softLight(backdrop, source);
            case DARKEN:       return BlendModes.darken(backdrop, source);
            case LIGHTEN:      return BlendModes.lighten(backdrop, source);
            case DIFFERENCE:   return BlendModes.difference(backdrop, source);
            case EXCLUSION:    return BlendModes.exclusion(backdrop, source);
            case COLOR_DODGE:  return BlendModes.colorDodge(backdrop, source);
            case COLOR_BURN:   return BlendModes.colorBurn(backdrop, source);
            case LINEAR_LIGHT: return BlendModes.linearLight(backdrop, source);
            case VIVID_LIGHT:  return BlendModes.vividLight(backdrop, source);
            case PIN_LIGHT:    return BlendModes.pinLight(backdrop, source);
            case HARD_MIX:     return BlendModes.hardMix(backdrop, source);
            case SUBTRACT:     return BlendModes.subtract(backdrop, source);
            case DIVIDE:       return BlendModes.divide(backdrop, source);
            case LINEAR_BURN:  return BlendModes.linearBurn(backdrop, source);
            case LINEAR_DODGE: return BlendModes.linearDodge(backdrop, source);
            default:
                throw new IllegalArgumentException("Unknown blend mode: " + mode);
        }
    }

    /**
     * 带 alpha 的混合，默认随机源。
     */
    public static float[] blendWithAlpha(String mode, float[] backdropRGBA, float[] sourceRGBA) {
        return blendWithAlpha(mode, backdropRGBA, sourceRGBA, ThreadLocalRandom.current());
    }

    /**
     * 带 alpha 的混合，可指定随机源（用于溶解模式的可重现性）。
     */
    public static float[] blendWithAlpha(String mode, float[] backdropRGBA,
                                         float[] sourceRGBA, Random rng) {
        if (!DISSOLVE.equals(mode)) {
            // 提取 RGB 分量，调用无 alpha 混合
            float[] bgr = {backdropRGBA[0], backdropRGBA[1], backdropRGBA[2]};
            float[] src = {sourceRGBA[0], sourceRGBA[1], sourceRGBA[2]};
            float[] blendedRgb = blend(mode, bgr, src);
            // 带源透明度的结果
            float[] blendedRgba = {
                    blendedRgb[0], blendedRgb[1], blendedRgb[2], sourceRGBA[3]
            };
            // Porter-Duff over
            return porterDuffOver(backdropRGBA, blendedRgba);
        } else {
            // 溶解模式
            float opacity = sourceRGBA[3];
            boolean pickSource = rng.nextFloat() < opacity;
            float[] blendedRgb;
            if (pickSource) {
                blendedRgb = new float[]{sourceRGBA[0], sourceRGBA[1], sourceRGBA[2]};
            } else {
                blendedRgb = new float[]{backdropRGBA[0], backdropRGBA[1], backdropRGBA[2]};
            }
            float[] blendedRgba = {
                    blendedRgb[0], blendedRgb[1], blendedRgb[2], opacity
            };
            return porterDuffOver(backdropRGBA, blendedRgba);
        }
    }

    /**
     * 内联 Porter-Duff over 运算：将源混合到背景上。
     * Cs, Cd 均为预乘 alpha 或不预乘？这里假设输入未预乘，标准公式：
     *   Co = Cs * as + Cd * ad * (1 - as) / ao
     *   ao = as + ad * (1 - as)
     * 若 ao == 0，结果为全 0。
     */
    private static float[] porterDuffOver(float[] bg, float[] fg) {
        float ad = bg[3];
        float as = fg[3];
        float ao = as + ad * (1.0f - as);
        if (ao == 0.0f) {
            return new float[]{0.0f, 0.0f, 0.0f, 0.0f};
        }
        float invAo = 1.0f / ao;
        float r = (fg[0] * as + bg[0] * ad * (1.0f - as)) * invAo;
        float g = (fg[1] * as + bg[1] * ad * (1.0f - as)) * invAo;
        float b = (fg[2] * as + bg[2] * ad * (1.0f - as)) * invAo;
        return new float[]{r, g, b, ao};
    }
}