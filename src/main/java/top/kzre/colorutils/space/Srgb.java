package top.kzre.colorutils.space;

/**
 * sRGB 色彩空间实现。
 * 原色：Rec.709，白点：D65，传输函数：sRGB 分段伽马。
 */
public final class Srgb extends ColorSpace {

    private static final double[][] PRIMARIES = {
            {0.4124564, 0.3575761, 0.1804375},
            {0.2126729, 0.7151522, 0.0721750},
            {0.0193339, 0.1191920, 0.9503041}
    };

    @Override
    public String name() { return ColorSpaces.SRGB; }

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