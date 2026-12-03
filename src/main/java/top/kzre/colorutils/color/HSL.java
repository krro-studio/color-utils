package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;
import top.kzre.krro.util.math.KMath;

public final class HSL {
    private HSL() {}

    public static float[] hsl(float h, float s, float l) {
        return new float[]{h, s, l};
    }

    public static float hue(float[] hsl)        { return hsl[0]; }
    public static float saturation(float[] hsl) { return hsl[1]; }
    public static float lightness(float[] hsl)  { return hsl[2]; }

    public static float[] fromRgb(float[] rgb) {
        float r = rgb[0], g = rgb[1], b = rgb[2];
        float max = (r > g) ? ((r > b) ? r : b) : ((g > b) ? g : b);
        float min = (r < g) ? ((r < b) ? r : b) : ((g < b) ? g : b);
        float l = (max + min) / 2.0f;

        if (max == min) {
            return new float[]{0.0f, 0.0f, l};
        }

        float d = max - min;
        float s = l > 0.5f ? d / (2.0f - max - min) : d / (max + min);
        float h;
        if (max == r) {
            h = (g - b) / d + (g < b ? 6.0f : 0.0f);
        } else if (max == g) {
            h = (b - r) / d + 2.0f;
        } else {
            h = (r - g) / d + 4.0f;
        }
        h *= 60.0f;
        return new float[]{h, s, l};
    }

    public static float[] toRgb(float[] hsl) {
        float h = hsl[0], s = hsl[1], l = hsl[2];
        if (s == 0.0f) {
            return new float[]{l, l, l};
        }

        float q = l < 0.5f ? l * (1.0f + s) : l + s - l * s;
        float p = 2.0f * l - q;
        float hk = h / 360.0f;

        float tR = (hk + 1.0f/3.0f) % 1.0f;
        float tG = hk % 1.0f;
        float tB = ((hk - 1.0f/3.0f) % 1.0f + 1.0f) % 1.0f;

        return new float[]{
                hueToRgb(p, q, tR),
                hueToRgb(p, q, tG),
                hueToRgb(p, q, tB)
        };
    }

    private static float hueToRgb(float p, float q, float t) {
        if (t < 1.0f/6.0f) return p + (q - p) * 6.0f * t;
        if (t < 0.5f)      return q;
        if (t < 2.0f/3.0f) return p + (q - p) * (2.0f/3.0f - t) * 6.0f;
        return p;
    }

    public static float[] mix(float[] c1, float[] c2, float t) {
        float h1 = c1[0], h2 = c2[0];
        float dh = h2 - h1;
        if (Math.abs(dh) > 180.0f) {
            dh -= Math.signum(dh) * 360.0f;
        }
        float h = h1 + t * dh;
        h = (h + 360.0f) % 360.0f;
        float s = KMath.lerp(c1[1], c2[1], t);      // 假设 MathUtils 有 float lerp
        float l = KMath.lerp(c1[2], c2[2], t);
        return new float[]{h, s, l};
    }
}