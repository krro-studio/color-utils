package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;
import top.kzre.krro.util.math.KMath;

import java.util.Arrays;

public final class RGB {
    private RGB() {}

    public static float[] rgb(float r, float g, float b) {
        return new float[]{r, g, b};
    }

    public static float[] rgba(float r, float g, float b, float a) {
        return new float[]{r, g, b, a};
    }

    public static float[] rgbToRgba(float[] rgb) {
        return new float[]{rgb[0], rgb[1], rgb[2], 1.0f};
    }

    public static float[] rgbToRgba(float[] rgb, float a) {
        return new float[]{rgb[0], rgb[1], rgb[2], a};
    }

    public static float[] rgbaToRgb(float[] rgba) {
        return new float[]{rgba[0], rgba[1], rgba[2]};
    }

    public static float[] withAlpha(float[] rgb, float a) {
        return new float[]{rgb[0], rgb[1], rgb[2], a};
    }
    public static float[] withAlpha(float[] rgb, float a, float[] out) {
        out[0] = rgb[0];
        out[1] = rgb[1];
        out[2] = rgb[2];
        out[3] = a;
        return out;
    }

    public static float red(float[] c)   { return c[0]; }
    public static float green(float[] c) { return c[1]; }
    public static float blue(float[] c)  { return c[2]; }
    public static float alpha(float[] c) {
        return c.length > 3 ? c[3] : 1.0f;
    }

    public static float[] add(float[] c1, float[] c2) {
        return new float[]{c1[0]+c2[0], c1[1]+c2[1], c1[2]+c2[2]};
    }

    public static float[] subtract(float[] c1, float[] c2) {
        return new float[]{c1[0]-c2[0], c1[1]-c2[1], c1[2]-c2[2]};
    }

    public static float[] scale(float[] c, float s) {
        return new float[]{c[0]*s, c[1]*s, c[2]*s};
    }

    public static float[] mix(float[] c1, float[] c2, float t) {
        return MathUtils.lerpVec(c1, c2, t);   // 需要 float lerpVec
    }

    public static float[] invert(float[] c) {
        return new float[]{1.0f-c[0], 1.0f-c[1], 1.0f-c[2]};
    }

    public static float[] clamp(float[] c) {
        return new float[]{
                KMath.clamp01(c[0]),   // 需要 float clamp01
                KMath.clamp01(c[1]),
                KMath.clamp01(c[2])
        };
    }

    public static float luminance(float[] c) {
        return 0.2126f * c[0] + 0.7152f * c[1] + 0.0722f * c[2];
    }

    public static float[] grayscale(float[] c) {
        float y = luminance(c);
        if (c.length > 3) {
            return new float[]{y, y, y, c[3]};
        } else {
            return new float[]{y, y, y};
        }
    }

    /**
     * 原地预乘alpha
     */
    public static void preMultiAlpha(float[] pixel) {
        float a = pixel[3];
        if (a < 1e-6f) {
            Arrays.fill(pixel, 0f);
        } else {
            pixel[0] *= a;
            pixel[1] *= a;
            pixel[2] *= a;
        }
    }

    /**
     * 原地反预乘alpha
     */
    public static void invPreMultiAlpha(float[] srcColor) {
        float aCol = srcColor[3];
        if (aCol > 1e-6f) {
            float invA = 1.0f / aCol;
            srcColor[0] *= invA;
            srcColor[1] *= invA;
            srcColor[2] *= invA;
        } else {
            Arrays.fill(srcColor, 0f);
        }
    }

}