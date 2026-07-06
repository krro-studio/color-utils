package top.kzre.colorutils.space;

/**
 * Adobe RGB (1998) 色彩空间。
 * 原色矩阵基于其规范，白点 D65，伽马 2.2（精确值 563/256）。
 */
public final class AdobeRgb extends ColorSpace {

    private static final double GAMMA = 2.19921875; // 563/256

    private static final double[][] PRIMARIES = {
            {0.5767309, 0.1855540, 0.1881852},
            {0.2973769, 0.6273491, 0.0752741},
            {0.0270343, 0.0706872, 0.9911085}
    };

    @Override
    public String name() { return ColorSpaces.ADOBE_RGB; }

    @Override
    public double[][] primaries() { return PRIMARIES; }

    @Override
    public double[] whitePoint() { return WhitePoints.D65; }

    @Override
    public double gammaDecode(double encoded) {
        return Math.pow(encoded, GAMMA);
    }

    @Override
    public double gammaEncode(double linear) {
        return Math.pow(linear, 1.0 / GAMMA);
    }
}