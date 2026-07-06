package top.kzre.colorutils.space;

import java.awt.*;

/**
 * ITU‑R BT.2020 色彩空间（宽色域）。
 * 注意：此处使用 sRGB 传输函数作为临时替代，实际标准为 PQ/HLG。
 */
public final class Bt2020 extends ColorSpace {

    private static final double[][] PRIMARIES = {
            {0.636958, 0.144617, 0.168881},
            {0.262700, 0.677998, 0.059302},
            {0.000000, 0.028073, 1.060985}
    };

    @Override
    public String name() { return ColorSpaces.BT2020; }

    @Override
    public double[][] primaries() { return PRIMARIES; }

    @Override
    public double[] whitePoint() { return WhitePoints.D65; }

    @Override
    public double gammaDecode(double encoded) {
        if (encoded <= 0.04045) {
            return encoded / 12.92;
        } else {
            return Math.pow((encoded + 0.055) / 1.055, 2.4);
        }
    }

    @Override
    public double gammaEncode(double linear) {
        if (linear <= 0.0031308) {
            return 12.92 * linear;
        } else {
            return 1.055 * Math.pow(linear, 1.0 / 2.4) - 0.055;
        }
    }
}