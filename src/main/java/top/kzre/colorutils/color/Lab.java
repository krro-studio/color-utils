package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;
import top.kzre.colorutils.space.WhitePoints;

public final class Lab {
    private Lab() {}

    public static float[] lab(float l, float a, float b) {
        return new float[]{l, a, b};
    }

    public static float[] fromXyz(float[] xyz) {
        return fromXyz(xyz, WhitePoints.D65);
    }

    public static float[] fromXyz(float[] xyz, float[] whitePoint) {
        float x = xyz[0] / whitePoint[0];
        float y = xyz[1] / whitePoint[1];
        float z = xyz[2] / whitePoint[2];

        float fx = f(x);
        float fy = f(y);
        float fz = f(z);

        float L = 116.0f * fy - 16.0f;
        float a = 500.0f * (fx - fy);
        float b = 200.0f * (fy - fz);
        return new float[]{L, a, b};
    }

    public static float[] toXyz(float[] lab) {
        return toXyz(lab, WhitePoints.D65);
    }

    public static float[] toXyz(float[] lab, float[] whitePoint) {
        float L = lab[0], a = lab[1], b = lab[2];
        float fy = (L + 16.0f) / 116.0f;
        float fx = fy + a / 500.0f;
        float fz = fy - b / 200.0f;

        float x = invF(fx) * whitePoint[0];
        float y = invF(fy) * whitePoint[1];
        float z = invF(fz) * whitePoint[2];
        return new float[]{x, y, z};
    }

    public static float[] fromRgb(float[] rgb) {
        float[] xyz = sRgbToXyz(rgb);
        return fromXyz(xyz);
    }

    public static float[] toRgb(float[] lab) {
        float[] xyz = toXyz(lab);
        return xyzToSRgb(xyz);
    }

    // ── sRGB ↔ XYZ ───────────────────────────────────────────
    private static final float[][] SRGB_TO_XYZ_MAT = {
            {0.4124564f, 0.3575761f, 0.1804375f},
            {0.2126729f, 0.7151522f, 0.0721750f},
            {0.0193339f, 0.1191920f, 0.9503041f}
    };

    private static float sRgbToLinear(float c) {
        if (c <= 0.04045f)
            return c / 12.92f;
        else
            return (float) Math.pow((c + 0.055f) / 1.055f, 2.4);
    }

    private static float linearToSRgb(float c) {
        if (c <= 0.0031308f)
            return 12.92f * c;
        else
            return 1.055f * (float) Math.pow(c, 1.0 / 2.4) - 0.055f;
    }

    public static float[] sRgbToXyz(float[] rgb) {
        float[] linear = {
                sRgbToLinear(rgb[0]),
                sRgbToLinear(rgb[1]),
                sRgbToLinear(rgb[2])
        };
        return MathUtils.matrixMultiply(SRGB_TO_XYZ_MAT, linear);   // 需要 float 版本
    }

    public static float[] xyzToSRgb(float[] xyz) {
        float[][] inv = MathUtils.invertMatrix(SRGB_TO_XYZ_MAT);   // 需要 float 版本
        float[] linear = MathUtils.matrixMultiply(inv, xyz);
        return new float[]{
                linearToSRgb(linear[0]) > 0.0f ? linearToSRgb(linear[0]) : 0.0f,  // 避免 Math.max
                linearToSRgb(linear[1]) > 0.0f ? linearToSRgb(linear[1]) : 0.0f,
                linearToSRgb(linear[2]) > 0.0f ? linearToSRgb(linear[2]) : 0.0f
        };
    }

    // ── CIE 函数 ────────────────────────────────────────────
    private static float f(float t) {
        if (t > 0.008856f)
            return (float) Math.cbrt(t);
        else
            return (7.787f * t) + (16.0f / 116.0f);
    }

    private static float invF(float t) {
        if (t > 0.206893f)
            return t * t * t;
        else
            return (t - 16.0f / 116.0f) / 7.787f;
    }
}