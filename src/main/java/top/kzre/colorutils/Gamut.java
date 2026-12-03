package top.kzre.colorutils;

import top.kzre.colorutils.color.OKLab;
import top.kzre.colorutils.space.ColorSpace;
import top.kzre.krro.util.math.KMath;

/**
 * 色域映射工具（float 精度）。
 * 支持相对色度、绝对色度以及感知意图（SGCK 与简单 OKLab 缩放）。
 */
public final class Gamut {

    private Gamut() {}

    // ── 意图常量 ─────────────────────────────────────────
    public static final String RELATIVE_COLORIMETRIC = "relative-colorimetric";
    public static final String ABSOLUTE_COLORIMETRIC = "absolute-colorimetric";
    public static final String PERCEPTUAL = "perceptual";

    // ── 辅助方法 ─────────────────────────────────────────
    private static boolean withinGamut(float[] rgb) {
        for (float v : rgb) {
            if (v < 0.0f || v > 1.0f) return false;
        }
        return true;
    }

    private static float[] clip(float[] rgb) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = KMath.clamp01(rgb[i]);
        }
        return res;
    }

    // ── 相对色度 ─────────────────────────────────────────
    public static float[] relativeColorimetric(ColorSpace src, ColorSpace dst, float[] rgb) {
        float[] srcWp = src.whitePoint();
        float[] dstWp = dst.whitePoint();
        float[] xyz = src.toXyz(rgb);
        float[] adapted = java.util.Arrays.equals(srcWp, dstWp)
                ? xyz
                : ChromaticAdaptation.adapt(xyz, srcWp, dstWp);
        return clip(dst.fromXyz(adapted));
    }

    // ── 绝对色度 ─────────────────────────────────────────
    public static float[] absoluteColorimetric(ColorSpace src, ColorSpace dst, float[] rgb) {
        float[] xyz = src.toXyz(rgb);
        return clip(dst.fromXyz(xyz));
    }

    // ── 感知：OKLab 简单缩放 ─────────────────────────────
    private static float[] perceptualOklab(float[] adaptedXyz, ColorSpace dstSpace) {
        float[] dstRgb = dstSpace.fromXyz(adaptedXyz);
        float[] linear = new float[3];
        for (int i = 0; i < 3; i++) {
            linear[i] = dstSpace.gammaDecode(dstRgb[i]);
        }
        float[] oklab = OKLab.fromLinearRgb(linear);
        float L = oklab[0];
        float a = oklab[1];
        float b = oklab[2];
        float C = (float) Math.sqrt(a * a + b * b);

        if (L > 1.0f || L < 0.0f || C == 0.0f) {
            return clip(dstSpace.fromXyz(adaptedXyz));
        }

        float factor = 1.0f;
        while (factor > 0.01f) {
            float[] scaledOklab = {L, a * factor, b * factor};
            float[] lin = OKLab.toLinearRgb(scaledOklab);
            float[] enc = new float[3];
            for (int i = 0; i < 3; i++) {
                enc[i] = dstSpace.gammaEncode(lin[i]);
            }
            if (withinGamut(enc)) {
                return clip(enc);
            }
            factor *= 0.95f;
        }
        return clip(dstSpace.fromXyz(adaptedXyz));
    }

    // ── SGCK 辅助：估计色域边界 ──────────────────────────
    private static float estimateGamutBoundary(ColorSpace dstSpace, float L, float h) {
        float low = 0.0f;
        float high = 0.6f;
        while (high - low > 0.0001f) {
            float mid = (low + high) / 2.0f;
            float a = mid * (float) Math.cos(h);
            float b = mid * (float) Math.sin(h);
            float[] lin = OKLab.toLinearRgb(new float[]{L, a, b});
            float[] enc = new float[3];
            for (int i = 0; i < 3; i++) {
                enc[i] = dstSpace.gammaEncode(lin[i]);
            }
            if (withinGamut(enc)) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return low;
    }

    // ── 感知：SGCK ───────────────────────────────────────
    private static float[] perceptualSgck(float[] adaptedXyz, ColorSpace dstSpace,
                                          float compressionStrength, boolean lightnessAdjust) {
        float[] dstRgb = dstSpace.fromXyz(adaptedXyz);
        float[] linear = new float[3];
        for (int i = 0; i < 3; i++) {
            linear[i] = dstSpace.gammaDecode(dstRgb[i]);
        }
        float[] oklab = OKLab.fromLinearRgb(linear);
        float L = oklab[0];
        float a = oklab[1];
        float b = oklab[2];
        float C = (float) Math.sqrt(a * a + b * b);

        if (C < 1e-10f) {
            return clip(dstSpace.fromXyz(adaptedXyz));
        }

        float h = (float) Math.atan2(b, a);
        float Cmax = estimateGamutBoundary(dstSpace, L, h);
        float effStr = lightnessAdjust
                ? compressionStrength * (0.5f + 0.5f * (1.0f - L))
                : compressionStrength;
        float Cprime;
        if (C > Cmax) {
            float ratio = (C - Cmax) / Cmax;
            Cprime = Cmax * (1.0f + effStr * MathUtils.sigmoid(ratio));
        } else {
            Cprime = C;
        }
        float scale = Cprime / C;
        float aPrime = a * scale;
        float bPrime = b * scale;

        float[] lin = OKLab.toLinearRgb(new float[]{L, aPrime, bPrime});
        float[] enc = new float[3];
        for (int i = 0; i < 3; i++) {
            enc[i] = dstSpace.gammaEncode(lin[i]);
        }
        return clip(enc);
    }

    // ── 主调度方法 ───────────────────────────────────────
    /**
     * 将颜色从源空间映射到目标空间（float 版本）。
     *
     * @param srcSpace 源色彩空间
     * @param dstSpace 目标色彩空间
     * @param intent   意图关键字
     * @param rgb      源空间编码 RGB（分量 0..1, float[3]）
     * @param opts     可选参数键值对，支持字符串键 ":mode", ":compression-strength", ":lightness-adjust"
     * @return 目标空间编码 RGB (float[3])
     */
    public static float[] mapColor(ColorSpace srcSpace, ColorSpace dstSpace,
                                   String intent, float[] rgb, Object... opts) {
        float[] srcWp = srcSpace.whitePoint();
        float[] dstWp = dstSpace.whitePoint();
        float[] xyz = srcSpace.toXyz(rgb);
        float[] adapted = java.util.Arrays.equals(srcWp, dstWp)
                ? xyz
                : ChromaticAdaptation.adapt(xyz, srcWp, dstWp);

        switch (intent) {
            case RELATIVE_COLORIMETRIC:
                return clip(dstSpace.fromXyz(adapted));
            case ABSOLUTE_COLORIMETRIC:
                return clip(dstSpace.fromXyz(xyz));
            case PERCEPTUAL: {
                String mode = "sgck";
                float compressionStrength = 0.7f;
                boolean lightnessAdjust = true;
                for (int i = 0; i < opts.length; i += 2) {
                    if (i + 1 >= opts.length) break;
                    Object key = opts[i];
                    Object val = opts[i + 1];
                    if (":mode".equals(key) || "mode".equals(key)) {
                        mode = val.toString();
                    } else if (":compression-strength".equals(key) || "compression-strength".equals(key)) {
                        compressionStrength = ((Number) val).floatValue();
                    } else if (":lightness-adjust".equals(key) || "lightness-adjust".equals(key)) {
                        lightnessAdjust = (Boolean) val;
                    }
                }
                if ("oklab".equals(mode)) {
                    return perceptualOklab(adapted, dstSpace);
                } else {
                    return perceptualSgck(adapted, dstSpace, compressionStrength, lightnessAdjust);
                }
            }
            default:
                throw new IllegalArgumentException("Unknown intent: " + intent);
        }
    }
}