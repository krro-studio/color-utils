package top.kzre.colorutils.space;

public final class AdobeRgb extends ColorSpace {

    private static final float GAMMA = 2.19921875f; // 563/256

    private static final float[][] PRIMARIES = {
            {0.5767309f, 0.1855540f, 0.1881852f},
            {0.2973769f, 0.6273491f, 0.0752741f},
            {0.0270343f, 0.0706872f, 0.9911085f}
    };

    @Override
    public String name() { return ColorSpaces.ADOBE_RGB; }

    @Override
    public float[][] primaries() { return PRIMARIES; }

    @Override
    public float[] whitePoint() { return WhitePoints.D65; }

    @Override
    public float gammaDecode(float encoded) {
        return (float) Math.pow(encoded, GAMMA);
    }

    @Override
    public float gammaEncode(float linear) {
        return (float) Math.pow(linear, 1.0f / GAMMA);
    }
}