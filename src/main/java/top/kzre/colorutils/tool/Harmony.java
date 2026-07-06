package top.kzre.colorutils.tool;

import top.kzre.colorutils.color.HSL;
import top.kzre.colorutils.color.RGB;

/**
 * 色彩调和工具。
 * 基于 HSL 色相旋转生成多种调和方案，结果颜色均经过钳制保证在 [0,1] 范围内。
 */
public final class Harmony {

    private Harmony() {}

    /**
     * 返回基色的互补色（色相 +180°）。
     */
    public static double[] complementary(double[] rgbColor) {
        double[] hsl = HSL.fromRgb(rgbColor);
        double h = (HSL.hue(hsl) + 180.0) % 360.0;
        double s = HSL.saturation(hsl);
        double l = HSL.lightness(hsl);
        return RGB.clamp(HSL.toRgb(new double[]{h, s, l}));
    }

    /**
     * 返回基色的两个三角色（±120°）。
     */
    public static double[][] triadic(double[] rgbColor) {
        double[] hsl = HSL.fromRgb(rgbColor);
        double h = HSL.hue(hsl);
        double s = HSL.saturation(hsl);
        double l = HSL.lightness(hsl);
        double[] c1 = RGB.clamp(HSL.toRgb(new double[]{(h + 120.0) % 360.0, s, l}));
        double[] c2 = RGB.clamp(HSL.toRgb(new double[]{(h - 120.0 + 360.0) % 360.0, s, l}));
        return new double[][]{c1, c2};
    }

    /**
     * 返回基色的两个分裂互补色（±150°）。
     */
    public static double[][] splitComplementary(double[] rgbColor) {
        double[] hsl = HSL.fromRgb(rgbColor);
        double h = HSL.hue(hsl);
        double s = HSL.saturation(hsl);
        double l = HSL.lightness(hsl);
        double[] c1 = RGB.clamp(HSL.toRgb(new double[]{(h + 150.0) % 360.0, s, l}));
        double[] c2 = RGB.clamp(HSL.toRgb(new double[]{(h - 150.0 + 360.0) % 360.0, s, l}));
        return new double[][]{c1, c2};
    }

    /**
     * 返回基色的三个矩形色（+60°, +180°, +240°）。
     */
    public static double[][] tetradic(double[] rgbColor) {
        double[] hsl = HSL.fromRgb(rgbColor);
        double h = HSL.hue(hsl);
        double s = HSL.saturation(hsl);
        double l = HSL.lightness(hsl);
        double[] c60  = RGB.clamp(HSL.toRgb(new double[]{(h + 60.0) % 360.0, s, l}));
        double[] c180 = RGB.clamp(HSL.toRgb(new double[]{(h + 180.0) % 360.0, s, l}));
        double[] c240 = RGB.clamp(HSL.toRgb(new double[]{(h + 240.0) % 360.0, s, l}));
        return new double[][]{c60, c180, c240};
    }

    /**
     * 交替矩形方案：基色 + 120°, 180°, 300°。
     */
    public static double[][] tetradicAlt(double[] rgbColor) {
        double[] hsl = HSL.fromRgb(rgbColor);
        double h = HSL.hue(hsl);
        double s = HSL.saturation(hsl);
        double l = HSL.lightness(hsl);
        double[] base = rgbColor.clone();
        double[] c120 = RGB.clamp(HSL.toRgb(new double[]{(h + 120.0) % 360.0, s, l}));
        double[] c180 = RGB.clamp(HSL.toRgb(new double[]{(h + 180.0) % 360.0, s, l}));
        double[] c300 = RGB.clamp(HSL.toRgb(new double[]{(h + 300.0) % 360.0, s, l}));
        return new double[][]{base, c120, c180, c300};
    }

    /**
     * 六色调和：基色 + 60°, 120°, 180°, 240°, 300°。
     */
    public static double[][] hexadic(double[] rgbColor) {
        double[] hsl = HSL.fromRgb(rgbColor);
        double h = HSL.hue(hsl);
        double s = HSL.saturation(hsl);
        double l = HSL.lightness(hsl);
        return new double[][]{
                rgbColor.clone(),
                RGB.clamp(HSL.toRgb(new double[]{(h + 60.0) % 360.0, s, l})),
                RGB.clamp(HSL.toRgb(new double[]{(h + 120.0) % 360.0, s, l})),
                RGB.clamp(HSL.toRgb(new double[]{(h + 180.0) % 360.0, s, l})),
                RGB.clamp(HSL.toRgb(new double[]{(h + 240.0) % 360.0, s, l})),
                RGB.clamp(HSL.toRgb(new double[]{(h + 300.0) % 360.0, s, l}))
        };
    }

    /**
     * 单色系：从基色出发，生成 5 个不同明度/饱和度的变体。
     */
    public static double[][] monochromatic(double[] rgbColor) {
        double[] hsl = HSL.fromRgb(rgbColor);
        double h = HSL.hue(hsl);
        double s = HSL.saturation(hsl);
        double l = HSL.lightness(hsl);
        double[] v1 = RGB.clamp(HSL.toRgb(new double[]{h, Math.max(0.0, s - 0.3), l}));
        double[] v2 = RGB.clamp(HSL.toRgb(new double[]{h, Math.min(1.0, s + 0.2), l}));
        double[] v3 = RGB.clamp(HSL.toRgb(new double[]{h, s, Math.max(0.0, l - 0.2)}));
        double[] v4 = RGB.clamp(HSL.toRgb(new double[]{h, s, Math.min(1.0, l + 0.2)}));
        double[] v5 = RGB.clamp(HSL.toRgb(new double[]{h, Math.max(0.0, s - 0.5), Math.min(1.0, l + 0.1)}));
        return new double[][]{v1, v2, v3, v4, v5};
    }
}