package top.kzre.colorutils.space;

/**
 * Display P3 色彩空间。
 * 原色基于 DCI‑P3，传输函数与 sRGB 相同，白点 D65。
 */
public final class DisplayP3 extends ColorSpace {

    private static final double[][] PRIMARIES = {
            {0.4865709486482162, 0.26566769316909306, 0.1982172852343625},
            {0.2289745640697488, 0.6917385218365064,  0.079286914093745},
            {0.0,                0.04511338185890264, 1.043944368900976}
    };

    @Override
    public String name() { return ColorSpaces.DISPLAY_P3; }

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