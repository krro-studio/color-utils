package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;

public final class HSL {
    private HSL() {}

    public static double[] hsl(double h, double s, double l) {
        return new double[]{h, s, l};
    }

    public static double hue(double[] hsl)        { return hsl[0]; }
    public static double saturation(double[] hsl) { return hsl[1]; }
    public static double lightness(double[] hsl)  { return hsl[2]; }

    /**
     * RGB -> HSL，输入 double[3] 分量 0..1，输出 H(0..360) S(0..1) L(0..1)
     */
    public static double[] fromRgb(double[] rgb) {
        double r = rgb[0], g = rgb[1], b = rgb[2];
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double l = (max + min) / 2.0;

        if (max == min) {
            return new double[]{0.0, 0.0, l};
        }

        double d = max - min;
        double s = l > 0.5 ? d / (2.0 - max - min) : d / (max + min);
        double h;
        if (max == r) {
            h = (g - b) / d + (g < b ? 6.0 : 0.0);
        } else if (max == g) {
            h = (b - r) / d + 2.0;
        } else {
            h = (r - g) / d + 4.0;
        }
        h *= 60.0;
        return new double[]{h, s, l};
    }

    /**
     * HSL -> RGB，输入 H(0..360) S(0..1) L(0..1)，输出 RGB 0..1
     */
    public static double[] toRgb(double[] hsl) {
        double h = hsl[0], s = hsl[1], l = hsl[2];
        if (s == 0.0) {
            return new double[]{l, l, l};
        }

        double q = l < 0.5 ? l * (1.0 + s) : l + s - l * s;
        double p = 2.0 * l - q;
        double hk = h / 360.0;

        double tR = (hk + 1.0/3.0) % 1.0;
        double tG = hk % 1.0;
        double tB = ((hk - 1.0/3.0) % 1.0 + 1.0) % 1.0; // 保证正数

        return new double[]{
                hueToRgb(p, q, tR),
                hueToRgb(p, q, tG),
                hueToRgb(p, q, tB)
        };
    }

    private static double hueToRgb(double p, double q, double t) {
        if (t < 1.0/6.0) return p + (q - p) * 6.0 * t;
        if (t < 0.5)     return q;
        if (t < 2.0/3.0) return p + (q - p) * (2.0/3.0 - t) * 6.0;
        return p;
    }

    /**
     * HSL 空间混合（色相走短路径）
     */
    public static double[] mix(double[] c1, double[] c2, double t) {
        double h1 = c1[0], h2 = c2[0];
        double dh = h2 - h1;
        if (Math.abs(dh) > 180.0) {
            dh -= Math.signum(dh) * 360.0;
        }
        double h = h1 + t * dh;
        h = (h + 360.0) % 360.0;
        double s = MathUtils.lerp(c1[1], c2[1], t);
        double l = MathUtils.lerp(c1[2], c2[2], t);
        return new double[]{h, s, l};
    }
}