package top.kzre.colorutils.space;

/**
 * ProPhoto RGB 色彩空间（常称为 ROMM RGB）。
 * 原色矩阵极广，白点 D50，伽马 1.8。
 */
public final class ProPhotoRgb extends ColorSpace {

    private static final double GAMMA = 1.8;

    private static final double[][] PRIMARIES = {
            {0.7976749, 0.1351917, 0.0313534},
            {0.2880402, 0.7118741, 0.0000857},
            {0.0,       0.0,       0.8252100}
    };

    @Override
    public String name() { return ColorSpaces.PROPHOTO_RGB; }

    @Override
    public double[][] primaries() { return PRIMARIES; }

    @Override
    public double[] whitePoint() { return WhitePoints.D50; }

    @Override
    public double gammaDecode(double encoded) {
        return Math.pow(encoded, GAMMA);
    }

    @Override
    public double gammaEncode(double linear) {
        return Math.pow(linear, 1.0 / GAMMA);
    }
}