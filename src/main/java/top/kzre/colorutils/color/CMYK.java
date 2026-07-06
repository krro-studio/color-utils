package top.kzre.colorutils.color;

public final class CMYK {
    private CMYK() {}

    public static double[] cmyk(double c, double m, double y, double k) {
        return new double[]{c, m, y, k};
    }

    public static double cyan(double[] cmyk)    { return cmyk[0]; }
    public static double magenta(double[] cmyk) { return cmyk[1]; }
    public static double yellow(double[] cmyk)  { return cmyk[2]; }
    public static double black(double[] cmyk)   { return cmyk[3]; }

    public static double[] fromRgb(double[] rgb) {
        double r = rgb[0], g = rgb[1], b = rgb[2];
        double k = 1.0 - Math.max(r, Math.max(g, b));
        if (k >= 0.9999) {
            return new double[]{0.0, 0.0, 0.0, 1.0};
        }
        double c = (1.0 - r - k) / (1.0 - k);
        double m = (1.0 - g - k) / (1.0 - k);
        double y = (1.0 - b - k) / (1.0 - k);
        return new double[]{c, m, y, k};
    }

    public static double[] toRgb(double[] cmyk) {
        double c = cmyk[0], m = cmyk[1], y = cmyk[2], k = cmyk[3];
        double r = (1.0 - c) * (1.0 - k);
        double g = (1.0 - m) * (1.0 - k);
        double b = (1.0 - y) * (1.0 - k);
        return new double[]{
                Math.min(1.0, r),
                Math.min(1.0, g),
                Math.min(1.0, b)
        };
    }
}