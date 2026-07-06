package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;

/**
 * RGB 颜色空间工具类，所有颜色均为 double[3] (RGB) 或 double[4] (RGBA)，分量 0..1。
 */
public final class RGB {
    private RGB() {}

    // 构造
    public static double[] rgb(double r, double g, double b) {
        return new double[]{r, g, b};
    }

    public static double[] rgba(double r, double g, double b, double a) {
        return new double[]{r, g, b, a};
    }

    // rgb <-> rgba
    public static double[] rgbToRgba(double[] rgb) {
        return new double[]{rgb[0], rgb[1], rgb[2], 1.0};
    }

    public static double[] rgbToRgba(double[] rgb, double a) {
        return new double[]{rgb[0], rgb[1], rgb[2], a};
    }

    public static double[] rgbaToRgb(double[] rgba) {
        return new double[]{rgba[0], rgba[1], rgba[2]};
    }

    public static double[] withAlpha(double[] rgb, double a) {
        return new double[]{rgb[0], rgb[1], rgb[2], a};
    }

    // 访问器
    public static double red(double[] c)   { return c[0]; }
    public static double green(double[] c) { return c[1]; }
    public static double blue(double[] c)  { return c[2]; }
    public static double alpha(double[] c) {
        return c.length > 3 ? c[3] : 1.0;
    }

    // 运算（返回新数组）
    public static double[] add(double[] c1, double[] c2) {
        return new double[]{c1[0]+c2[0], c1[1]+c2[1], c1[2]+c2[2]};
    }

    public static double[] subtract(double[] c1, double[] c2) {
        return new double[]{c1[0]-c2[0], c1[1]-c2[1], c1[2]-c2[2]};
    }

    public static double[] scale(double[] c, double s) {
        return new double[]{c[0]*s, c[1]*s, c[2]*s};
    }

    public static double[] mix(double[] c1, double[] c2, double t) {
        return MathUtils.lerpVec(c1, c2, t);
    }

    public static double[] invert(double[] c) {
        return new double[]{1.0-c[0], 1.0-c[1], 1.0-c[2]};
    }

    public static double[] clamp(double[] c) {
        return new double[]{
                MathUtils.clamp01(c[0]),
                MathUtils.clamp01(c[1]),
                MathUtils.clamp01(c[2])
        };
    }

    // 亮度 (ITU‑R BT.709)
    public static double luminance(double[] c) {
        return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2];
    }

    // 灰度（保留 alpha）
    public static double[] grayscale(double[] c) {
        double y = luminance(c);
        if (c.length > 3) {
            return new double[]{y, y, y, c[3]};
        } else {
            return new double[]{y, y, y};
        }
    }
}