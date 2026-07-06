package top.kzre.colorutils;

import top.kzre.colorutils.color.HSL;
import top.kzre.colorutils.color.RGB;

/**
 * 颜色插值算法（float 精度）。
 */
public final class Interpolate {

    private Interpolate() {}

    /**
     * 在 RGB 空间线性插值两个颜色。
     *
     * @param c1 起始颜色 [r, g, b]
     * @param c2 结束颜色 [r, g, b]
     * @param t  插值因子，0.0f = c1, 1.0f = c2
     * @return 插值结果 [r, g, b]
     */
    public static float[] lerp(float[] c1, float[] c2, float t) {
        return RGB.mix(c1, c2, t);
    }

    /**
     * 在 HSL 空间线性插值（色相走短路径）。
     *
     * @param c1 起始颜色 [r, g, b]
     * @param c2 结束颜色 [r, g, b]
     * @param t  插值因子，0.0f = c1, 1.0f = c2
     * @return 插值结果 [r, g, b]
     */
    public static float[] lerpHsl(float[] c1, float[] c2, float t) {
        float[] hsl1 = HSL.fromRgb(c1);
        float[] hsl2 = HSL.fromRgb(c2);
        float[] blended = HSL.mix(hsl1, hsl2, t);
        return HSL.toRgb(blended);
    }

    /**
     * 生成从 c1 到 c2 的 n 个均匀插值颜色（含两端）。
     *
     * @param c1 起始颜色 [r, g, b]
     * @param c2 结束颜色 [r, g, b]
     * @param n  颜色数量，至少为 2
     * @return n 个颜色的数组，每个为 float[3]
     */
    public static float[][] gradient(float[] c1, float[] c2, int n) {
        if (n < 2) {
            return new float[][]{c1, c2};
        }
        float step = 1.0f / (n - 1);
        float[][] colors = new float[n][];
        for (int i = 0; i < n; i++) {
            colors[i] = lerp(c1, c2, i * step);
        }
        return colors;
    }
}