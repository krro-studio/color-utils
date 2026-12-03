package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;
import top.kzre.krro.util.math.KMath;

public final class YCbCr {
    private YCbCr() {}

    public static float[] ycbcr(float y, float cb, float cr) {
        return new float[]{y, cb, cr};
    }

    public static float y(float[] c)  { return c[0]; }
    public static float cb(float[] c) { return c[1]; }
    public static float cr(float[] c) { return c[2]; }

    private static final float[][] BT601_FWD = {
            { 0.299f,     0.587f,     0.114f   },
            {-0.168736f, -0.331264f,  0.5f     },
            { 0.5f,      -0.418688f, -0.081312f}
    };
    private static final float[][] BT601_INV = {
            {1.0f,  0.0f,       1.402f   },
            {1.0f, -0.344136f, -0.714136f},
            {1.0f,  1.772f,     0.0f     }
    };
    private static final float[][] BT709_FWD = {
            { 0.2126f,    0.7152f,    0.0722f   },
            {-0.114572f, -0.385428f,  0.5f      },
            { 0.5f,      -0.454153f, -0.045847f }
    };
    private static final float[][] BT709_INV = {
            {1.0f,  0.0f,       1.5748f   },
            {1.0f, -0.187324f, -0.468124f},
            {1.0f,  1.8556f,    0.0f     }
    };

    public enum Standard { BT601, BT709 }

    public static float[] fromRgb(float[] rgb) {
        return fromRgb(rgb, Standard.BT601);
    }

    public static float[] fromRgb(float[] rgb, Standard std) {
        float[][] mat = (std == Standard.BT601) ? BT601_FWD : BT709_FWD;
        return MathUtils.matrixMultiply(mat, rgb);
    }

    public static float[] toRgb(float[] ycbcr) {
        return toRgb(ycbcr, Standard.BT601);
    }

    public static float[] toRgb(float[] ycbcr, Standard std) {
        float[][] mat = (std == Standard.BT601) ? BT601_INV : BT709_INV;
        float[] rgb = MathUtils.matrixMultiply(mat, ycbcr);
        for (int i = 0; i < 3; i++) {
            rgb[i] = KMath.clamp01(rgb[i]);  // 或 (rgb[i] > 1.0f) ? 1.0f : ((rgb[i] < 0.0f) ? 0.0f : rgb[i])
        }
        return rgb;
    }
}