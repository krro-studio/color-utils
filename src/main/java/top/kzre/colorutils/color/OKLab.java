package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;
import top.kzre.krro.util.math.KMath;

public final class OKLab {
    private OKLab() {}

    private static final float[][] M1 = {
            {0.4122214708f, 0.5363325363f, 0.0514459929f},
            {0.2119034982f, 0.6806995451f, 0.1073969566f},
            {0.0883024619f, 0.2817188376f, 0.6299787005f}
    };
    private static final float[][] M2 = {
            { 0.2104542553f,  0.7936177850f, -0.0040720468f},
            { 1.9779984951f, -2.4285922050f,  0.4505937099f},
            { 0.0259040371f,  0.7827717662f, -0.8086757660f}
    };
    private static final float[][] M2_INV = {
            { 1.0f,  0.3963377774f,  0.2158037573f},
            { 1.0f, -0.1055613458f, -0.0638541728f},
            { 1.0f, -0.0894841775f, -1.2914855480f}
    };
    private static final float[][] M1_INV = {
            { 4.0767416621f, -3.3077115913f,  0.2309699292f},
            {-1.2684380046f,  2.6097574011f, -0.3413193965f},
            {-0.0041960863f, -0.7034186147f,  1.7076147010f}
    };

    public static float[] okLab(float L, float a, float b) {
        return new float[]{L, a, b};
    }

    public static float[] fromLinearRgb(float[] linearRgb) {
        float[] lms = MathUtils.matrixMultiply(M1, linearRgb);  // 需要 float 矩阵乘法
        for (int i = 0; i < 3; i++) {
            lms[i] = MathUtils.cubicRoot(lms[i]);               // 需要 float 立方根
        }
        return MathUtils.matrixMultiply(M2, lms);
    }

    public static float[] toLinearRgb(float[] okLab) {
        float[] lms = MathUtils.matrixMultiply(M2_INV, okLab);
        for (int i = 0; i < 3; i++) {
            lms[i] = lms[i] * lms[i] * lms[i];
        }
        float[] rgb = MathUtils.matrixMultiply(M1_INV, lms);
        for (int i = 0; i < 3; i++) {
            rgb[i] = rgb[i] > 0.0f ? rgb[i] : 0.0f;  // Math.max 替代
        }
        return rgb;
    }

    private static float sRgbToLinear(float c) {
        if (c <= 0.04045f) return c / 12.92f;
        return (float) Math.pow((c + 0.055f) / 1.055f, 2.4);
    }
    private static float linearToSRgb(float c) {
        if (c <= 0.0031308f) return 12.92f * c;
        return 1.055f * (float) Math.pow(c, 1.0 / 2.4) - 0.055f;
    }

    public static float[] fromRgb(float[] rgb) {
        float[] linear = new float[3];
        for (int i = 0; i < 3; i++) linear[i] = sRgbToLinear(rgb[i]);
        return fromLinearRgb(linear);
    }

    public static float[] toRgb(float[] okLab) {
        float[] linear = toLinearRgb(okLab);
        float[] rgb = new float[3];
        for (int i = 0; i < 3; i++) {
            float val = linearToSRgb(linear[i]);
            rgb[i] = (val > 1.0f) ? 1.0f : ((val < 0.0f) ? 0.0f : val); // clamp
        }
        return rgb;
    }

    /**
     * 在 OKLab 空间按 ratio 对两个颜色做矩形坐标线性插值。
     * ratio 是 lab1 的权重，[0,1]；ratio=1 返回 lab1，ratio=0 返回 lab2。
     */
    public static float[] mix(float[] lab1, float[] lab2, float ratio) {
        float t = KMath.clamp01(ratio);
        float u = 1f - t;
        return new float[]{
                lab1[0] * t + lab2[0] * u,
                lab1[1] * t + lab2[1] * u,
                lab1[2] * t + lab2[2] * u
        };
    }
}