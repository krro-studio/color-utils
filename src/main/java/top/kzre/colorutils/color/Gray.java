package top.kzre.colorutils.color;

public final class Gray {
    private Gray() {}

    public static float[] gray(float y) {
        return new float[]{y};
    }

    public static float fromRgb(float[] rgb) {
        return RGB.luminance(rgb);
    }

    public static float[] toRgb(float[] g) {
        float y = g[0];
        return new float[]{y, y, y};
    }
}