package top.kzre.colorutils.space;

public final class Srgb extends ColorSpace {

    private static final float[][] PRIMARIES = {
            {0.4124564f, 0.3575761f, 0.1804375f},
            {0.2126729f, 0.7151522f, 0.0721750f},
            {0.0193339f, 0.1191920f, 0.9503041f}
    };

    @Override
    public String name() { return ColorSpaces.SRGB; }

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