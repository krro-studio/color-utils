package top.kzre.colorutils.tool;

import top.kzre.colorutils.Distance;
import top.kzre.colorutils.MathUtils;

/**
 * 色盲模拟与 WCAG 可访问性评估。
 */
public final class Accessibility {

    private Accessibility() {}

    // ══════════════════════════════════════════════════════
    // 色盲模拟矩阵（基于 LMS 空间）
    // ══════════════════════════════════════════════════════
    private static final double[][] PROTANOPIA_MATRIX = {
            {0.56667, 0.43333, 0.0},
            {0.55833, 0.44167, 0.0},
            {0.0,     0.0,     1.0}
    };

    private static final double[][] DEUTERANOPIA_MATRIX = {
            {0.625,   0.375,   0.0},
            {0.7,     0.3,     0.0},
            {0.0,     0.0,     1.0}
    };

    private static final double[][] TRITANOPIA_MATRIX = {
            {0.95,    0.05,    0.0},
            {0.0,     0.43333, 0.56667},
            {0.0,     0.475,   0.525}
    };

    // ── 通用模拟 ────────────────────────────────────────
    private static double[] simulate(double[][] matrix, double[] rgb) {
        return MathUtils.matrixMultiply(matrix, rgb);
    }

    // ── 公开模拟函数 ────────────────────────────────────

    /** 模拟红绿色盲（红色盲）。 */
    public static double[] simulateProtanopia(double[] rgb) {
        return simulate(PROTANOPIA_MATRIX, rgb);
    }

    /** 模拟红绿色盲（绿色盲）。 */
    public static double[] simulateDeuteranopia(double[] rgb) {
        return simulate(DEUTERANOPIA_MATRIX, rgb);
    }

    /** 模拟蓝黄色盲。 */
    public static double[] simulateTritanopia(double[] rgb) {
        return simulate(TRITANOPIA_MATRIX, rgb);
    }

    /**
     * 根据类型返回模拟后的颜色。
     * @param type 类型： "protanopia", "deuteranopia", "tritanopia"
     */
    public static double[] simulateColorBlindness(double[] rgb, String type) {
        switch (type) {
            case "protanopia":   return simulateProtanopia(rgb);
            case "deuteranopia": return simulateDeuteranopia(rgb);
            case "tritanopia":   return simulateTritanopia(rgb);
            default:
                throw new IllegalArgumentException("Unknown color blindness type: " + type);
        }
    }

    // ══════════════════════════════════════════════════════
    // WCAG 对比度（委托给 Distance 模块）
    // ══════════════════════════════════════════════════════

    /** 计算两个 sRGB 颜色之间的 WCAG 对比度。 */
    public static double contrastRatio(double[] rgb1, double[] rgb2) {
        return Distance.contrastRatio(rgb1, rgb2);
    }

    /**
     * 检查两个颜色是否满足 WCAG AA 级对比度要求。
     * @param largeText 若为 true，阈值降为 3.0，否则 4.5
     */
    public static boolean meetsWcagAA(double[] rgb1, double[] rgb2, boolean largeText) {
        double cr = contrastRatio(rgb1, rgb2);
        return largeText ? cr >= 3.0 : cr >= 4.5;
    }

    /**
     * 检查两个颜色是否满足 WCAG AAA 级对比度要求。
     * @param largeText 若为 true，阈值降为 4.5，否则 7.0
     */
    public static boolean meetsWcagAAA(double[] rgb1, double[] rgb2, boolean largeText) {
        double cr = contrastRatio(rgb1, rgb2);
        return largeText ? cr >= 4.5 : cr >= 7.0;
    }
}