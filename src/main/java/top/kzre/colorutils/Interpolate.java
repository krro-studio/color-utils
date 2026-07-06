package top.kzre.colorutils;

import top.kzre.colorutils.color.HSL;
import top.kzre.colorutils.color.RGB;

/**
 * 颜色插值算法。
 */
public final class Interpolate {

    private Interpolate() {
        // 工具类
    }

    /**
     * 线性插值两个颜色（在 RGB 空间）。
     *
     * @param c1 起始颜色 [r, g, b]
     * @param c2 结束颜色 [r, g, b]
     * @param t  插值因子，0 = c1, 1 = c2
     * @return 插值结果 [r, g, b]
     */
    public static double[] lerp(double[] c1, double[] c2, double t) {
        return RGB.mix(c1, c2, t);
    }

    /**
     * 在 HSL 空间线性插值（色相走短路径）。
     *
     * @param c1 起始颜色 [r, g, b]
     * @param c2 结束颜色 [r, g, b]
     * @param t  插值因子，0 = c1, 1 = c2
     * @return 插值结果 [r, g, b]
     */
    public static double[] lerpHsl(double[] c1, double[] c2, double t) {
        double[] hsl1 = HSL.fromRgb(c1);
        double[] hsl2 = HSL.fromRgb(c2);
        double[] blended = HSL.mix(hsl1, hsl2, t);
        return HSL.toRgb(blended);
    }

    /**
     * 生成从 c1 到 c2 的 n 个均匀插值颜色（含两端）。
     *
     * @param c1 起始颜色 [r, g, b]
     * @param c2 结束颜色 [r, g, b]
     * @param n  颜色数量，至少为 2
     * @return n 个颜色的数组，每个为 [r, g, b]
     */
    public static double[][] gradient(double[] c1, double[] c2, int n) {
        if (n < 2) {
            return new double[][]{c1, c2};
        }
        double step = 1.0 / (n - 1);
        double[][] colors = new double[n][];
        for (int i = 0; i < n; i++) {
            colors[i] = lerp(c1, c2, i * step);
        }
        return colors;
    }
}