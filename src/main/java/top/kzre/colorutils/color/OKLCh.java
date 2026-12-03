package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;
import top.kzre.krro.util.math.KMath;

public final class OKLCh {
    private OKLCh() {}

    public static float[] oklch(float L, float C, float h) {
        return new float[]{L, C, h};
    }

    public static float[] fromOklab(float[] oklab) {
        float L = oklab[0], a = oklab[1], b = oklab[2];
        float C = (float) Math.sqrt(a*a + b*b);
        float h;
        if (C < 1e-10f) {
            h = 0.0f;
        } else {
            h = (float) Math.toDegrees(Math.atan2(b, a));
            h = (h + 360.0f) % 360.0f;
        }
        return new float[]{L, C, h};
    }

    public static float[] toOklab(float[] oklch) {
        float L = oklch[0], C = oklch[1], hRad = (float) Math.toRadians(oklch[2]);
        float a = C * (float) Math.cos(hRad);
        float b = C * (float) Math.sin(hRad);
        return new float[]{L, a, b};
    }

    public static float[] fromRgb(float[] rgb) {
        return fromOklab(OKLab.fromRgb(rgb));
    }

    public static float[] toRgb(float[] oklch) {
        return OKLab.toRgb(toOklab(oklch));
    }

    private static final float ACHROMATIC_EPS = 1e-6f;

    private static float normalizeHue(float h) {
        h = h % 360f;
        return h < 0f ? h + 360f : h;
    }

    /**
     * 在 OKLCh 空间按 ratio 对两个颜色插值。
     * ratio 是 lch1 的权重，[0,1]。
     *
     * L、C 线性插值；H 按 CSS Color 4 的默认规则处理：
     *  - 若一侧 C 接近 0（无彩色），其色相无意义，替换为另一侧色相；
     *  - 两侧色相走最短弧（shorter arc）后再插值。
     */
    public static float[] mix(float[] lch1, float[] lch2, float ratio) {
        float t = KMath.clamp01(ratio);
        float u = 1f - t;

        float L = lch1[0] * t + lch2[0] * u;
        float C = lch1[1] * t + lch2[1] * u;

        boolean achromatic1 = lch1[1] < ACHROMATIC_EPS;
        boolean achromatic2 = lch2[1] < ACHROMATIC_EPS;

        // 两侧都无彩色：色相不参与感知，返回确定值
        if (achromatic1 && achromatic2) {
            return new float[]{L, C, 0f};
        }

        float h1 = normalizeHue(lch1[2]);
        float h2 = normalizeHue(lch2[2]);

        // powerless hue：无彩色一侧的色相被另一侧替换
        if (achromatic1) h1 = h2;
        if (achromatic2) h2 = h1;

        // shorter arc：把差值收敛到 [-180, 180]
        float diff = h2 - h1;
        if (diff > 180f) {
            h2 -= 360f;
        } else if (diff < -180f) {
            h2 += 360f;
        }

        float h = normalizeHue(h1 * t + h2 * u);
        return new float[]{L, C, h};
    }
}