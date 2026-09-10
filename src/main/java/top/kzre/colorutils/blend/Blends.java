package top.kzre.colorutils.blend;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 混合模式调度工具，支持纯 RGB 和带 alpha 的混合。
 * 提供四种 API 风格，所有方法均为纯函数，线程安全。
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

    // ── 纯 RGB 混合（无 alpha） ──────────────────────────

    public static float[] blend(String mode, float[] backdrop, float[] source) {
        float[] out = new float[3];
        blend(mode, out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void blend(String mode, float[] out, float[] backdrop, float[] source) {
        blend(mode, out, 0, backdrop, 0, source, 0);
    }

    public static void blend(String mode, float[] out, int outOff, float[] backdrop, float[] source) {
        blend(mode, out, outOff, backdrop, 0, source, 0);
    }

    public static void blend(String mode, float[] out, int outOff,
                             float[] backdrop, int bOff,
                             float[] source, int sOff) {
        if (DISSOLVE.equals(mode)) {
            throw new IllegalArgumentException(
                    "Dissolve mode requires alpha; use blendWithAlpha");
        }
        switch (mode) {
            case NORMAL:       BlendModes.normal(out, outOff, backdrop, bOff, source, sOff); break;
            case MULTIPLY:     BlendModes.multiply(out, outOff, backdrop, bOff, source, sOff); break;
            case SCREEN:       BlendModes.screen(out, outOff, backdrop, bOff, source, sOff); break;
            case OVERLAY:      BlendModes.overlay(out, outOff, backdrop, bOff, source, sOff); break;
            case HARD_LIGHT:   BlendModes.hardLight(out, outOff, backdrop, bOff, source, sOff); break;
            case SOFT_LIGHT:   BlendModes.softLight(out, outOff, backdrop, bOff, source, sOff); break;
            case DARKEN:       BlendModes.darken(out, outOff, backdrop, bOff, source, sOff); break;
            case LIGHTEN:      BlendModes.lighten(out, outOff, backdrop, bOff, source, sOff); break;
            case DIFFERENCE:   BlendModes.difference(out, outOff, backdrop, bOff, source, sOff); break;
            case EXCLUSION:    BlendModes.exclusion(out, outOff, backdrop, bOff, source, sOff); break;
            case COLOR_DODGE:  BlendModes.colorDodge(out, outOff, backdrop, bOff, source, sOff); break;
            case COLOR_BURN:   BlendModes.colorBurn(out, outOff, backdrop, bOff, source, sOff); break;
            case LINEAR_LIGHT: BlendModes.linearLight(out, outOff, backdrop, bOff, source, sOff); break;
            case VIVID_LIGHT:  BlendModes.vividLight(out, outOff, backdrop, bOff, source, sOff); break;
            case PIN_LIGHT:    BlendModes.pinLight(out, outOff, backdrop, bOff, source, sOff); break;
            case HARD_MIX:     BlendModes.hardMix(out, outOff, backdrop, bOff, source, sOff); break;
            case SUBTRACT:     BlendModes.subtract(out, outOff, backdrop, bOff, source, sOff); break;
            case DIVIDE:       BlendModes.divide(out, outOff, backdrop, bOff, source, sOff); break;
            case LINEAR_BURN:  BlendModes.linearBurn(out, outOff, backdrop, bOff, source, sOff); break;
            case LINEAR_DODGE: BlendModes.linearDodge(out, outOff, backdrop, bOff, source, sOff); break;
            default:
                throw new IllegalArgumentException("Unknown blend mode: " + mode);
        }
    }

    // ── 带 alpha 的混合 ──────────────────────────────────

    public static float[] blendWithAlpha(String mode, float[] backdropRGBA, float[] sourceRGBA) {
        float[] out = new float[4];
        blendWithAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, ThreadLocalRandom.current());
        return out;
    }

    public static void blendWithAlpha(String mode, float[] out, float[] backdropRGBA, float[] sourceRGBA) {
        blendWithAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, ThreadLocalRandom.current());
    }

    public static void blendWithAlpha(String mode, float[] out, int outOff,
                                      float[] backdropRGBA, float[] sourceRGBA) {
        blendWithAlpha(mode, out, outOff, backdropRGBA, 0, sourceRGBA, 0, ThreadLocalRandom.current());
    }

    public static void blendWithAlpha(String mode, float[] out, int outOff,
                                      float[] backdropRGBA, int bOff,
                                      float[] sourceRGBA, int sOff) {
        blendWithAlpha(mode, out, outOff, backdropRGBA, bOff, sourceRGBA, sOff, ThreadLocalRandom.current());
    }

    public static float[] blendWithAlpha(String mode, float[] backdropRGBA,
                                         float[] sourceRGBA, Random rng) {
        float[] out = new float[4];
        blendWithAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, rng);
        return out;
    }

    public static void blendWithAlpha(String mode, float[] out,
                                      float[] backdropRGBA,
                                      float[] sourceRGBA, Random rng) {
        blendWithAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, rng);
    }

    public static void blendWithAlpha(String mode, float[] out, int outOff,
                                      float[] backdropRGBA,
                                      float[] sourceRGBA, Random rng) {
        blendWithAlpha(mode, out, outOff, backdropRGBA, 0, sourceRGBA, 0, rng);
    }

    public static void blendWithAlpha(String mode,
                                      float[] out, int outOff,
                                      float[] backdropRGBA, int bOff,
                                      float[] sourceRGBA, int sOff,
                                      Random rng) {
        if (!DISSOLVE.equals(mode)) {
            // 提取 RGB 分量，调用无 alpha 混合（写入 out[offset..offset+2]）
            blend(mode,out, outOff,
                    new float[]{backdropRGBA[bOff], backdropRGBA[bOff+1], backdropRGBA[bOff+2]},
                    new float[]{sourceRGBA[sOff], sourceRGBA[sOff+1], sourceRGBA[sOff+2]});
            // 写入 alpha（源透明度）
            out[outOff + 3] = sourceRGBA[sOff + 3];
            // 应用 Porter-Duff over（原地修改 out[offset..offset+3]）
            PorterDuff.over(out, outOff, backdropRGBA, bOff, out, outOff);
        } else {
            // 溶解模式
            float opacity = sourceRGBA[sOff + 3];
            boolean pickSource = rng.nextFloat() < opacity;
            if (pickSource) {
                out[outOff]     = sourceRGBA[sOff];
                out[outOff + 1] = sourceRGBA[sOff + 1];
                out[outOff + 2] = sourceRGBA[sOff + 2];
            } else {
                out[outOff]     = backdropRGBA[bOff];
                out[outOff + 1] = backdropRGBA[bOff + 1];
                out[outOff + 2] = backdropRGBA[bOff + 2];
            }
            out[outOff + 3] = opacity;
            // 应用 Porter-Duff over
            PorterDuff.over(out, outOff, backdropRGBA, bOff, out, outOff);
        }
    }


    public static float[] blendWithPreAlpha(String mode, float[] backdropRGBA, float[] sourceRGBA) {
        float[] out = new float[4];
        blendWithPreAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, ThreadLocalRandom.current());
        return out;
    }

    public static void blendWithPreAlpha(String mode, float[] out, float[] backdropRGBA, float[] sourceRGBA) {
        blendWithPreAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, ThreadLocalRandom.current());
    }

    public static void blendWithPreAlpha(String mode, float[] out, int outOff,
                                      float[] backdropRGBA, float[] sourceRGBA) {
        blendWithPreAlpha(mode, out, outOff, backdropRGBA, 0, sourceRGBA, 0, ThreadLocalRandom.current());
    }

    public static void blendWithPreAlpha(String mode, float[] out, int outOff,
                                      float[] backdropRGBA, int bOff,
                                      float[] sourceRGBA, int sOff) {
        blendWithPreAlpha(mode, out, outOff, backdropRGBA, bOff, sourceRGBA, sOff, ThreadLocalRandom.current());
    }

    public static float[] blendWithPreAlpha(String mode, float[] backdropRGBA,
                                         float[] sourceRGBA, Random rng) {
        float[] out = new float[4];
        blendWithPreAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, rng);
        return out;
    }

    public static void blendWithPreAlpha(String mode, float[] out,
                                      float[] backdropRGBA,
                                      float[] sourceRGBA, Random rng) {
        blendWithPreAlpha(mode, out, 0, backdropRGBA, 0, sourceRGBA, 0, rng);
    }

    public static void blendWithPreAlpha(String mode, float[] out, int outOff,
                                      float[] backdropRGBA,
                                      float[] sourceRGBA, Random rng) {
        blendWithPreAlpha(mode, out, outOff, backdropRGBA, 0, sourceRGBA, 0, rng);
    }

    public static void blendWithPreAlpha(String mode,
                                         float[] out, int outOff,
                                         float[] backdropRGBA, int bOff,
                                         float[] sourceRGBA, int sOff,
                                         Random rng) {
        if (!DISSOLVE.equals(mode)) {
            // 提取 RGB 分量，调用无 alpha 混合（写入 out[offset..offset+2]）
            blend(mode,out, outOff,
                    new float[]{backdropRGBA[bOff], backdropRGBA[bOff+1], backdropRGBA[bOff+2]},
                    new float[]{sourceRGBA[sOff], sourceRGBA[sOff+1], sourceRGBA[sOff+2]});
            // 写入 alpha（源透明度）
            out[outOff + 3] = sourceRGBA[sOff + 3];
            // 应用 Porter-Duff over（原地修改 out[offset..offset+3]）
            PorterDuff.preOver(out, outOff, backdropRGBA, bOff, out, outOff);
        } else {
            // 溶解模式
            float opacity = sourceRGBA[sOff + 3];
            boolean pickSource = rng.nextFloat() < opacity;
            if (pickSource) {
                out[outOff]     = sourceRGBA[sOff];
                out[outOff + 1] = sourceRGBA[sOff + 1];
                out[outOff + 2] = sourceRGBA[sOff + 2];
            } else {
                out[outOff]     = backdropRGBA[bOff];
                out[outOff + 1] = backdropRGBA[bOff + 1];
                out[outOff + 2] = backdropRGBA[bOff + 2];
            }
            out[outOff + 3] = opacity;
            // 应用 Porter-Duff over
            PorterDuff.preOver(out, outOff, backdropRGBA, bOff, out, outOff);
        }
    }
}