package top.kzre.colorutils.space;

public final class DisplayP3 extends ColorSpace {

    private static final float[][] PRIMARIES = {
            {0.4865709486482162f, 0.26566769316909306f, 0.1982172852343625f},
            {0.2289745640697488f, 0.6917385218365064f,  0.079286914093745f},
            {0.0f,                0.04511338185890264f, 1.043944368900976f}
    };

    @Override
    public String name() { return ColorSpaces.DISPLAY_P3; }

    @Override
    public float[][] primaries() { return PRIMARIES; }

    @Override
    public float[] whitePoint() { return WhitePoints.D65; }

    @Override
    public float gammaDecode(float encoded) {
        if (encoded <= 0.04045f) {
            return encoded / 12.92f;
        } else {
            return (float) Math.pow((encoded + 0.055f) / 1.055f, 2.4);
        }
    }

    @Override
    public float gammaEncode(float linear) {
        if (linear <= 0.0031308f) {
            return 12.92f * linear;
        } else {
            return 1.055f * (float) Math.pow(linear, 1.0 / 2.4) - 0.055f;
        }
    }
}