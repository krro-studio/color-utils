package top.kzre.colorutils.blend;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 混合模式调度工具，支持纯 RGB 和带 alpha 的混合。
 * 提供四种 API 风格，所有方法均为纯函数，线程安全。
 */
public final class Blend {

    private Blend() {
    }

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
            case NORMAL:
                NormalBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case MULTIPLY:
                MultiplyBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case SCREEN:
                ScreenBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case OVERLAY:
                OverlayBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case HARD_LIGHT:
                HardLightBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case SOFT_LIGHT:
                SoftLightBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case DARKEN:
                DarkenBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case LIGHTEN:
                LightenBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case DIFFERENCE:
                DifferenceBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case EXCLUSION:
                ExclusionBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case COLOR_DODGE:
                ColorDodgeBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case COLOR_BURN:
                ColorBurnBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case LINEAR_LIGHT:
                LinearLightBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case VIVID_LIGHT:
                VividLightBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case PIN_LIGHT:
                PinLightBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case HARD_MIX:
                HardMixBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case SUBTRACT:
                SubtractBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case DIVIDE:
                DivideBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
            case LINEAR_BURN:
                LinearBurnBlend.blean(out, outOff, backdrop, bOff, source, sOff);
                break;
            case LINEAR_DODGE:
                LinearDodgeBlend.blend(out, outOff, backdrop, bOff, source, sOff);
                break;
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
            // ── 先把 backdrop / source 全部读进局部变量（out 可能与它们同一数组同位） ──
            float cbR = backdropRGBA[bOff];
            float cbG = backdropRGBA[bOff + 1];
            float cbB = backdropRGBA[bOff + 2];
            float ab = backdropRGBA[bOff + 3];

            float csR = sourceRGBA[sOff];
            float csG = sourceRGBA[sOff + 1];
            float csB = sourceRGBA[sOff + 2];
            float as = sourceRGBA[sOff + 3];

            // ── Step 1: B(Cb, Cs) ──
            blend(mode, out, outOff,
                    new float[]{cbR, cbG, cbB},
                    new float[]{csR, csG, csB});

            // ── Step 2: 按 W3C 规范用 backdrop alpha 插值 ──
            //     effectiveCs = Cs·(1 - ab) + B(Cb, Cs)·ab
            //   αb = 0 时退化为 Cs 本身（解决 multiply 单层变黑）
            //   αb = 1 时退化为 B(Cb, Cs)（与旧实现一致）
            if (ab < 1.0f) {
                float inv = 1.0f - ab;
                out[outOff] = csR * inv + out[outOff] * ab;
                out[outOff + 1] = csG * inv + out[outOff + 1] * ab;
                out[outOff + 2] = csB * inv + out[outOff + 2] * ab;
            }

            // ── Step 3: 以 effectiveCs（alpha = as）over 到 backdrop 上 ──
            //   （用局部变量 cb*/ab 内联 over，避免 out 覆盖 backdrop 后读到脏值）
            float aOut = as + ab * (1.0f - as);
            if (aOut == 0.0f) {
                out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            } else {
                float invA = 1.0f / aOut;
                float k = ab * (1.0f - as);
                out[outOff] = (out[outOff] * as + cbR * k) * invA;
                out[outOff + 1] = (out[outOff + 1] * as + cbG * k) * invA;
                out[outOff + 2] = (out[outOff + 2] * as + cbB * k) * invA;
                out[outOff + 3] = aOut;
            }
        } else {
            // ══════════ DISSOLVE ══════════
            // 语义：以 sourceAlpha 为概率"完全显示 source（alpha=1）"，否则"原样保留 backdrop"。
            // sourceAlpha 只用于抖动概率，绝不参与合成权重——否则会被 α² 削弱。
            float a = sourceRGBA[sOff + 3];
            boolean pickSource = rng.nextFloat() < a;

            if (pickSource) {
                // alpha=1 的 source over 任何 backdrop，结果就是 source 本身（不透明）
                out[outOff]     = sourceRGBA[sOff];
                out[outOff + 1] = sourceRGBA[sOff + 1];
                out[outOff + 2] = sourceRGBA[sOff + 2];
                out[outOff + 3] = 1.0f;
            } else {
                // 未中奖：backdrop 原样拷贝（保留其 rgb 与 alpha）
                System.arraycopy(backdropRGBA, bOff, out, outOff, 4);
            }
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
            // ── 读进局部变量：out 可能与 backdrop/source 别名 ──
            float cbR = backdropRGBA[bOff],     cbG = backdropRGBA[bOff + 1],
                    cbB = backdropRGBA[bOff + 2], ab  = backdropRGBA[bOff + 3];
            float csR = sourceRGBA[sOff],       csG = sourceRGBA[sOff + 1],
                    csB = sourceRGBA[sOff + 2],   as  = sourceRGBA[sOff + 3];

            // 反预乘
            float ncbR = ab > 0f ? cbR / ab : 0f, ncbG = ab > 0f ? cbG / ab : 0f,
                    ncbB = ab > 0f ? cbB / ab : 0f;
            float ncsR = as > 0f ? csR / as : 0f, ncsG = as > 0f ? csG / as : 0f,
                    ncsB = as > 0f ? csB / as : 0f;

            // Step 1: B(Cb, Cs)，非预乘空间
            final float[] tmp = new float[3];
            blend(mode, tmp, 0,
                    new float[]{ncbR, ncbG, ncbB},
                    new float[]{ncsR, ncsG, ncsB});

            // Step 2: effectiveCs = Cs·(1-ab) + B·ab
            float eR = ncsR, eG = ncsG, eB = ncsB;
            if (ab < 1.0f) {
                float inv = 1.0f - ab;
                eR = ncsR * inv + tmp[0] * ab;
                eG = ncsG * inv + tmp[1] * ab;
                eB = ncsB * inv + tmp[2] * ab;
            }

            // Step 3: 预乘 effectiveCs 后 over 到 backdrop —— 展开，不再调 preOver
            float invAs = 1.0f - as;
            out[outOff]     = eR * as + cbR * invAs;
            out[outOff + 1] = eG * as + cbG * invAs;
            out[outOff + 2] = eB * as + cbB * invAs;
            out[outOff + 3] = as + ab * invAs;
            return;
        }

        // ══════════ DISSOLVE ══════════
        // 语义同非预乘版本：以 sourceAlpha 为概率显示完整 source（alpha=1），否则保留 backdrop。
        // 预乘空间中 alpha=1 的像素，其预乘 RGB 恰好等于非预乘 RGB。
        float as = sourceRGBA[sOff + 3];
        boolean pickSource = rng.nextFloat() < as;

        if (pickSource) {
            // 反预乘得到 alpha=1 时的 rgb（as=0 时永不会进此分支，除零保护无害）
            float invAs = as > 0f ? 1.0f / as : 0f;
            out[outOff]     = sourceRGBA[sOff]     * invAs;
            out[outOff + 1] = sourceRGBA[sOff + 1] * invAs;
            out[outOff + 2] = sourceRGBA[sOff + 2] * invAs;
            out[outOff + 3] = 1.0f;
        } else {
            out[outOff]     = backdropRGBA[bOff];
            out[outOff + 1] = backdropRGBA[bOff + 1];
            out[outOff + 2] = backdropRGBA[bOff + 2];
            out[outOff + 3] = backdropRGBA[bOff + 3];
        }
    }
}