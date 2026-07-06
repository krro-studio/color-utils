package top.kzre.colorutils;

import top.kzre.colorutils.color.OKLab;
import top.kzre.colorutils.space.ColorSpace;

/**
 * 色域映射工具。
 * 支持相对色度、绝对色度以及感知意图（SGCK 与简单 OKLab 缩放）。
 */
public final class Gamut {

    private Gamut() {}

    // ── 意图常量 ─────────────────────────────────────────
    public static final String RELATIVE_COLORIMETRIC = "relative-colorimetric";
    public static final String ABSOLUTE_COLORIMETRIC = "absolute-colorimetric";
    public static final String PERCEPTUAL = "perceptual";

    // ── 辅助方法 ─────────────────────────────────────────
    private static boolean withinGamut(double[] rgb) {
        for (double v : rgb) {
            if (v < 0.0 || v > 1.0) return false;
        }
        return true;
    }

    private static double[] clip(double[] rgb) {
        double[] res = new double[3];
        for (int i = 0; i < 3; i++) {
            res[i] = MathUtils.clamp01(rgb[i]);
        }
        return res;
    }

    // ── 相对色度 ─────────────────────────────────────────
    public static double[] relativeColorimetric(ColorSpace src, ColorSpace dst, double[] rgb) {
        double[] srcWp = src.whitePoint();
        double[] dstWp = dst.whitePoint();
        double[] xyz = src.toXyz(rgb);
        double[] adapted = java.util.Arrays.equals(srcWp, dstWp)
                ? xyz
                : ChromaticAdaptation.adapt(xyz, srcWp, dstWp);
        return clip(dst.fromXyz(adapted));
    }

    // ── 绝对色度 ─────────────────────────────────────────
    public static double[] absoluteColorimetric(ColorSpace src, ColorSpace dst, double[] rgb) {
        double[] xyz = src.toXyz(rgb);
        return clip(dst.fromXyz(xyz));
    }

    // ── 感知：OKLab 简单缩放 ─────────────────────────────
    private static double[] perceptualOklab(double[] adaptedXyz, ColorSpace dstSpace) {
        double[] dstRgb = dstSpace.fromXyz(adaptedXyz);
        double[] linear = new double[3];
        for (int i = 0; i < 3; i++) {
            linear[i] = dstSpace.gammaDecode(dstRgb[i]);
        }
        double[] oklab = OKLab.fromLinearRgb(linear);
        double L = oklab[0];
        double a = oklab[1];
        double b = oklab[2];
        double C = Math.sqrt(a * a + b * b);

        if (L > 1.0 || L < 0.0 || C == 0.0) {
            return clip(dstSpace.fromXyz(adaptedXyz));
        }

        double factor = 1.0;
        while (factor > 0.01) {
            double[] scaledOklab = {L, a * factor, b * factor};
            double[] lin = OKLab.toLinearRgb(scaledOklab);
            double[] enc = new double[3];
            for (int i = 0; i < 3; i++) {
                enc[i] = dstSpace.gammaEncode(lin[i]);
            }
            if (withinGamut(enc)) {
                return clip(enc);
            }
            factor *= 0.95;
        }
        return clip(dstSpace.fromXyz(adaptedXyz));
    }

    // ── SGCK 辅助：估计色域边界 ──────────────────────────
    private static double estimateGamutBoundary(ColorSpace dstSpace, double L, double h) {
        double low = 0.0;
        double high = 0.6;
        while (high - low > 0.0001) {
            double mid = (low + high) / 2.0;
            double a = mid * Math.cos(h);
            double b = mid * Math.sin(h);
            double[] lin = OKLab.toLinearRgb(new double[]{L, a, b});
            double[] enc = new double[3];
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
    private static double[] perceptualSgck(double[] adaptedXyz, ColorSpace dstSpace,
                                           double compressionStrength, boolean lightnessAdjust) {
        double[] dstRgb = dstSpace.fromXyz(adaptedXyz);
        double[] linear = new double[3];
        for (int i = 0; i < 3; i++) {
            linear[i] = dstSpace.gammaDecode(dstRgb[i]);
        }
        double[] oklab = OKLab.fromLinearRgb(linear);
        double L = oklab[0];
        double a = oklab[1];
        double b = oklab[2];
        double C = Math.sqrt(a * a + b * b);

        if (C < 1e-10) {
            return clip(dstSpace.fromXyz(adaptedXyz));
        }

        double h = Math.atan2(b, a);
        double Cmax = estimateGamutBoundary(dstSpace, L, h);
        double effStr = lightnessAdjust
                ? compressionStrength * (0.5 + 0.5 * (1.0 - L))
                : compressionStrength;
        double Cprime;
        if (C > Cmax) {
            double ratio = (C - Cmax) / Cmax;
            Cprime = Cmax * (1.0 + effStr * MathUtils.sigmoid(ratio));
        } else {
            Cprime = C;
        }
        double scale = Cprime / C;
        double aPrime = a * scale;
        double bPrime = b * scale;

        double[] lin = OKLab.toLinearRgb(new double[]{L, aPrime, bPrime});
        double[] enc = new double[3];
        for (int i = 0; i < 3; i++) {
            enc[i] = dstSpace.gammaEncode(lin[i]);
        }
        return clip(enc);
    }

    // ── 主调度方法 ───────────────────────────────────────
    /**
     * 将颜色从源空间映射到目标空间。
     *
     * @param srcSpace 源色彩空间
     * @param dstSpace 目标色彩空间
     * @param intent   意图关键字：relative-colorimetric, absolute-colorimetric, perceptual
     * @param rgb      源空间编码 RGB（分量 0..1）
     * @param opts     可选参数，对于 perceptual 意图可包含 mode（"oklab"/"sgck"）、
     *                 compression-strength（默认 0.7）、lightness-adjust（默认 true）
     * @return 目标空间编码 RGB
     */
    public static double[] mapColor(ColorSpace srcSpace, ColorSpace dstSpace,
                                    String intent, double[] rgb, Object... opts) {
        double[] srcWp = srcSpace.whitePoint();
        double[] dstWp = dstSpace.whitePoint();
        double[] xyz = srcSpace.toXyz(rgb);
        double[] adapted = java.util.Arrays.equals(srcWp, dstWp)
                ? xyz
                : ChromaticAdaptation.adapt(xyz, srcWp, dstWp);

        switch (intent) {
            case RELATIVE_COLORIMETRIC:
                return clip(dstSpace.fromXyz(adapted));
            case ABSOLUTE_COLORIMETRIC:
                return clip(dstSpace.fromXyz(xyz));
            case PERCEPTUAL: {
                // 解析可选参数
                String mode = "sgck";
                double compressionStrength = 0.7;
                boolean lightnessAdjust = true;
                for (int i = 0; i < opts.length; i += 2) {
                    if (i + 1 >= opts.length) break;
                    Object key = opts[i];
                    Object val = opts[i + 1];
                    if (":mode".equals(key) || "mode".equals(key)) {
                        mode = val.toString();
                    } else if (":compression-strength".equals(key) || "compression-strength".equals(key)) {
                        compressionStrength = ((Number) val).doubleValue();
                    } else if (":lightness-adjust".equals(key) || "lightness-adjust".equals(key)) {
                        lightnessAdjust = (Boolean) val;
                    }
                }
                if ("oklab".equals(mode)) {
                    return perceptualOklab(adapted, dstSpace);
                } else { // sgck 作为默认
                    return perceptualSgck(adapted, dstSpace, compressionStrength, lightnessAdjust);
                }
            }
            default:
                throw new IllegalArgumentException("Unknown intent: " + intent);
        }
    }
}