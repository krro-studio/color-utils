package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;

public final class OKLab {
    private OKLab() {}

    // 矩阵常量 (原 Clojure 中的 m1, m2 等)
    private static final double[][] M1 = {
            {0.4122214708, 0.5363325363, 0.0514459929},
            {0.2119034982, 0.6806995451, 0.1073969566},
            {0.0883024619, 0.2817188376, 0.6299787005}
    };
    private static final double[][] M2 = {
            { 0.2104542553,  0.7936177850, -0.0040720468},
            { 1.9779984951, -2.4285922050,  0.4505937099},
            { 0.0259040371,  0.7827717662, -0.8086757660}
    };
    // 逆矩阵（预先计算好以提高性能）
    private static final double[][] M2_INV = {
            { 1.0,  0.3963377774,  0.2158037573},
            { 1.0, -0.1055613458, -0.0638541728},
            { 1.0, -0.0894841775, -1.2914855480}
    };
    private static final double[][] M1_INV = {
            { 4.0767416621, -3.3077115913,  0.2309699292},
            {-1.2684380046,  2.6097574011, -0.3413193965},
            {-0.0041960863, -0.7034186147,  1.7076147010}
    };

    public static double[] okLab(double L, double a, double b) {
        return new double[]{L, a, b};
    }

    /**
     * 线性 RGB (0..1) -> OKLab
     */
    public static double[] fromLinearRgb(double[] linearRgb) {
        double[] lms = MathUtils.matrixMultiply(M1, linearRgb);
        for (int i = 0; i < 3; i++) {
            lms[i] = MathUtils.cubicRoot(lms[i]);
        }
        return MathUtils.matrixMultiply(M2, lms);
    }

    /**
     * OKLab -> 线性 RGB (可能包含超出 0..1 的值)
     */
    public static double[] toLinearRgb(double[] okLab) {
        double[] lms = MathUtils.matrixMultiply(M2_INV, okLab);
        for (int i = 0; i < 3; i++) {
            lms[i] = lms[i] * lms[i] * lms[i];
        }
        double[] rgb = MathUtils.matrixMultiply(M1_INV, lms);
        // 钳制负值（调用者可进一步处理）
        for (int i = 0; i < 3; i++) {
            rgb[i] = Math.max(0.0, rgb[i]);
        }
        return rgb;
    }

    // sRGB 便捷方法（使用 sRGB gamma）
    private static double sRgbToLinear(double c) {
        if (c <= 0.04045) return c / 12.92;
        return Math.pow((c + 0.055) / 1.055, 2.4);
    }
    private static double linearToSRgb(double c) {
        if (c <= 0.0031308) return 12.92 * c;
        return 1.055 * Math.pow(c, 1.0 / 2.4) - 0.055;
    }

    public static double[] fromRgb(double[] rgb) {
        double[] linear = new double[3];
        for (int i = 0; i < 3; i++) linear[i] = sRgbToLinear(rgb[i]);
        return fromLinearRgb(linear);
    }

    public static double[] toRgb(double[] okLab) {
        double[] linear = toLinearRgb(okLab);
        double[] rgb = new double[3];
        for (int i = 0; i < 3; i++) {
            rgb[i] = Math.max(0.0, Math.min(1.0, linearToSRgb(linear[i])));
        }
        return rgb;
    }
}