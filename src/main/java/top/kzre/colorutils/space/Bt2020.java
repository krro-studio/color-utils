package top.kzre.colorutils.space;

public final class Bt2020 extends ColorSpace {

    private static final float[][] PRIMARIES = {
            {0.636958f, 0.144617f, 0.168881f},
            {0.262700f, 0.677998f, 0.059302f},
            {0.000000f, 0.028073f, 1.060985f}
    };

    @Override
    public String name() { return ColorSpaces.BT2020; }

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