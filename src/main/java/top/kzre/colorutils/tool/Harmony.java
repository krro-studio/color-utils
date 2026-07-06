package top.kzre.colorutils.tool;

import top.kzre.colorutils.color.HSL;
import top.kzre.colorutils.color.RGB;

/**
 * 色彩调和工具（float 精度）。
 * 基于 HSL 色相旋转生成多种调和方案，结果颜色均经过钳制保证在 [0,1] 范围内。
 */
public final class Harmony {

    private Harmony() {}

    public static float[] complementary(float[] rgbColor) {
        float[] hsl = HSL.fromRgb(rgbColor);
        float h = (HSL.hue(hsl) + 180.0f) % 360.0f;
        float s = HSL.saturation(hsl);
        float l = HSL.lightness(hsl);
        return RGB.clamp(HSL.toRgb(new float[]{h, s, l}));
    }

    public static float[][] triadic(float[] rgbColor) {
        float[] hsl = HSL.fromRgb(rgbColor);
        float h = HSL.hue(hsl);
        float s = HSL.saturation(hsl);
        float l = HSL.lightness(hsl);
        float[] c1 = RGB.clamp(HSL.toRgb(new float[]{(h + 120.0f) % 360.0f, s, l}));
        float[] c2 = RGB.clamp(HSL.toRgb(new float[]{(h - 120.0f + 360.0f) % 360.0f, s, l}));
        return new float[][]{c1, c2};
    }

    public static float[][] splitComplementary(float[] rgbColor) {
        float[] hsl = HSL.fromRgb(rgbColor);
        float h = HSL.hue(hsl);
        float s = HSL.saturation(hsl);
        float l = HSL.lightness(hsl);
        float[] c1 = RGB.clamp(HSL.toRgb(new float[]{(h + 150.0f) % 360.0f, s, l}));
        float[] c2 = RGB.clamp(HSL.toRgb(new float[]{(h - 150.0f + 360.0f) % 360.0f, s, l}));
        return new float[][]{c1, c2};
    }

    public static float[][] tetradic(float[] rgbColor) {
        float[] hsl = HSL.fromRgb(rgbColor);
        float h = HSL.hue(hsl);
        float s = HSL.saturation(hsl);
        float l = HSL.lightness(hsl);
        float[] c60  = RGB.clamp(HSL.toRgb(new float[]{(h + 60.0f) % 360.0f, s, l}));
        float[] c180 = RGB.clamp(HSL.toRgb(new float[]{(h + 180.0f) % 360.0f, s, l}));
        float[] c240 = RGB.clamp(HSL.toRgb(new float[]{(h + 240.0f) % 360.0f, s, l}));
        return new float[][]{c60, c180, c240};
    }

    public static float[][] tetradicAlt(float[] rgbColor) {
        float[] hsl = HSL.fromRgb(rgbColor);
        float h = HSL.hue(hsl);
        float s = HSL.saturation(hsl);
        float l = HSL.lightness(hsl);
        float[] base = rgbColor.clone();
        float[] c120 = RGB.clamp(HSL.toRgb(new float[]{(h + 120.0f) % 360.0f, s, l}));
        float[] c180 = RGB.clamp(HSL.toRgb(new float[]{(h + 180.0f) % 360.0f, s, l}));
        float[] c300 = RGB.clamp(HSL.toRgb(new float[]{(h + 300.0f) % 360.0f, s, l}));
        return new float[][]{base, c120, c180, c300};
    }

    public static float[][] hexadic(float[] rgbColor) {
        float[] hsl = HSL.fromRgb(rgbColor);
        float h = HSL.hue(hsl);
        float s = HSL.saturation(hsl);
        float l = HSL.lightness(hsl);
        return new float[][]{
                rgbColor.clone(),
                RGB.clamp(HSL.toRgb(new float[]{(h + 60.0f) % 360.0f, s, l})),
                RGB.clamp(HSL.toRgb(new float[]{(h + 120.0f) % 360.0f, s, l})),
                RGB.clamp(HSL.toRgb(new float[]{(h + 180.0f) % 360.0f, s, l})),
                RGB.clamp(HSL.toRgb(new float[]{(h + 240.0f) % 360.0f, s, l})),
                RGB.clamp(HSL.toRgb(new float[]{(h + 300.0f) % 360.0f, s, l}))
        };
    }

    public static float[][] monochromatic(float[] rgbColor) {
        float[] hsl = HSL.fromRgb(rgbColor);
        float h = HSL.hue(hsl);
        float s = HSL.saturation(hsl);
        float l = HSL.lightness(hsl);
        float[] v1 = RGB.clamp(HSL.toRgb(new float[]{h, Math.max(0.0f, s - 0.3f), l}));
        float[] v2 = RGB.clamp(HSL.toRgb(new float[]{h, Math.min(1.0f, s + 0.2f), l}));
        float[] v3 = RGB.clamp(HSL.toRgb(new float[]{h, s, Math.max(0.0f, l - 0.2f)}));
        float[] v4 = RGB.clamp(HSL.toRgb(new float[]{h, s, Math.min(1.0f, l + 0.2f)}));
        float[] v5 = RGB.clamp(HSL.toRgb(new float[]{h, Math.max(0.0f, s - 0.5f), Math.min(1.0f, l + 0.1f)}));
        return new float[][]{v1, v2, v3, v4, v5};
    }
}