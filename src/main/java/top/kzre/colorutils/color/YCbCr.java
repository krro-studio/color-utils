package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;

public final class YCbCr {
    private YCbCr() {}

    public static double[] ycbcr(double y, double cb, double cr) {
        return new double[]{y, cb, cr};
    }

    public static double y(double[] c)  { return c[0]; }
    public static double cb(double[] c) { return c[1]; }
    public static double cr(double[] c) { return c[2]; }

    // 矩阵定义
    private static final double[][] BT601_FWD = {
            { 0.299,     0.587,     0.114   },
            {-0.168736, -0.331264,  0.5     },
            { 0.5,      -0.418688, -0.081312}
    };
    private static final double[][] BT601_INV = {
            {1.0,  0.0,       1.402   },
            {1.0, -0.344136, -0.714136},
            {1.0,  1.772,     0.0     }
    };
    private static final double[][] BT709_FWD = {
            { 0.2126,    0.7152,    0.0722   },
            {-0.114572, -0.385428,  0.5      },
            { 0.5,      -0.454153, -0.045847 }
    };
    private static final double[][] BT709_INV = {
            {1.0,  0.0,       1.5748   },
            {1.0, -0.187324, -0.468124},
            {1.0,  1.8556,    0.0     }
    };

    public enum Standard { BT601, BT709 }

    public static double[] fromRgb(double[] rgb) {
        return fromRgb(rgb, Standard.BT601);
    }

    public static double[] fromRgb(double[] rgb, Standard std) {
        double[][] mat = (std == Standard.BT601) ? BT601_FWD : BT709_FWD;
        return MathUtils.matrixMultiply(mat, rgb);
    }

    public static double[] toRgb(double[] ycbcr) {
        return toRgb(ycbcr, Standard.BT601);
    }

    public static double[] toRgb(double[] ycbcr, Standard std) {
        double[][] mat = (std == Standard.BT601) ? BT601_INV : BT709_INV;
        double[] rgb = MathUtils.matrixMultiply(mat, ycbcr);
        // 钳制到 [0,1]
        for (int i = 0; i < 3; i++) {
            rgb[i] = MathUtils.clamp01(rgb[i]);
        }
        return rgb;
    }
}