package top.kzre.colorutils.space;

public final class ProPhotoRgb extends ColorSpace {

    private static final float GAMMA = 1.8f;

    private static final float[][] PRIMARIES = {
            {0.7976749f, 0.1351917f, 0.0313534f},
            {0.2880402f, 0.7118741f, 0.0000857f},
            {0.0f,       0.0f,       0.8252100f}
    };

    @Override
    public String name() { return ColorSpaces.PROPHOTO_RGB; }

    @Override
    public float[][] primaries() { return PRIMARIES; }

    @Override
    public float[] whitePoint() { return WhitePoints.D50; }  // 注意：D50

    @Override
    public float gammaDecode(float encoded) {
        return (float) Math.pow(encoded, GAMMA);
    }

    @Override
    public float gammaEncode(float linear) {
        return (float) Math.pow(linear, 1.0f / GAMMA);
    }
}