package top.kzre.colorutils.tool;

import top.kzre.colorutils.Distance;
import top.kzre.colorutils.MathUtils;

/**
 * 色盲模拟与 WCAG 可访问性评估（float 精度）。
 */
public final class Accessibility {

    private Accessibility() {}

    // ══════════════════════════════════════════════════════
    // 色盲模拟矩阵（基于 LMS 空间，float 精度）
    // ══════════════════════════════════════════════════════
    private static final float[][] PROTANOPIA_MATRIX = {
            {0.56667f, 0.43333f, 0.0f},
            {0.55833f, 0.44167f, 0.0f},
            {0.0f,     0.0f,     1.0f}
    };

    private static final float[][] DEUTERANOPIA_MATRIX = {
            {0.625f,   0.375f,   0.0f},
            {0.7f,     0.3f,     0.0f},
            {0.0f,     0.0f,     1.0f}
    };

    private static final float[][] TRITANOPIA_MATRIX = {
            {0.95f,    0.05f,    0.0f},
            {0.0f,     0.43333f, 0.56667f},
            {0.0f,     0.475f,   0.525f}
    };

    // ── 通用模拟 ────────────────────────────────────────
    private static float[] simulate(float[][] matrix, float[] rgb) {
        return MathUtils.matrixMultiply(matrix, rgb);
    }

    // ── 公开模拟函数 ────────────────────────────────────

    public static float[] simulateProtanopia(float[] rgb) {
        return simulate(PROTANOPIA_MATRIX, rgb);
    }

    public static float[] simulateDeuteranopia(float[] rgb) {
        return simulate(DEUTERANOPIA_MATRIX, rgb);
    }

    public static float[] simulateTritanopia(float[] rgb) {
        return simulate(TRITANOPIA_MATRIX, rgb);
    }

    public static float[] simulateColorBlindness(float[] rgb, String type) {
        switch (type) {
            case "protanopia":   return simulateProtanopia(rgb);
            case "deuteranopia": return simulateDeuteranopia(rgb);
            case "tritanopia":   return simulateTritanopia(rgb);
            default:
                throw new IllegalArgumentException("Unknown color blindness type: " + type);
        }
    }

    // ══════════════════════════════════════════════════════
    // WCAG 对比度（委托给 Distance 的 float 版本）
    // ══════════════════════════════════════════════════════

    public static float contrastRatio(float[] rgb1, float[] rgb2) {
        return Distance.contrastRatio(rgb1, rgb2);
    }

    public static boolean meetsWcagAA(float[] rgb1, float[] rgb2, boolean largeText) {
        float cr = contrastRatio(rgb1, rgb2);
        return largeText ? cr >= 3.0f : cr >= 4.5f;
    }

    public static boolean meetsWcagAAA(float[] rgb1, float[] rgb2, boolean largeText) {
        float cr = contrastRatio(rgb1, rgb2);
        return largeText ? cr >= 4.5f : cr >= 7.0f;
    }
}