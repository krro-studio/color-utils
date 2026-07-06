package top.kzre.colorutils.color;

public final class HSV {
    private HSV() {}

    public static double[] hsv(double h, double s, double v) {
        return new double[]{h, s, v};
    }

    public static double hue(double[] hsv)        { return hsv[0]; }
    public static double saturation(double[] hsv) { return hsv[1]; }
    public static double value(double[] hsv)      { return hsv[2]; }

    public static double[] fromRgb(double[] rgb) {
        double r = rgb[0], g = rgb[1], b = rgb[2];
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double d = max - min;
        double v = max;
        if (d == 0.0) {
            return new double[]{0.0, 0.0, v};
        }
        double s = d / max;
        double h;
        if (max == r) {
            h = (g - b) / d + (g < b ? 6.0 : 0.0);
        } else if (max == g) {
            h = (b - r) / d + 2.0;
        } else {
            h = (r - g) / d + 4.0;
        }
        h *= 60.0;
        return new double[]{h, s, v};
    }

    public static double[] toRgb(double[] hsv) {
        double h = hsv[0], s = hsv[1], v = hsv[2];
        if (s == 0.0) {
            return new double[]{v, v, v};
        }
        double hi = Math.floor(h / 60.0) % 6;
        double f = h / 60.0 - Math.floor(h / 60.0);
        double p = v * (1.0 - s);
        double q = v * (1.0 - f * s);
        double t = v * (1.0 - (1.0 - f) * s);

        switch ((int) hi) {
            case 0:  return new double[]{v, t, p};
            case 1:  return new double[]{q, v, p};
            case 2:  return new double[]{p, v, t};
            case 3:  return new double[]{p, q, v};
            case 4:  return new double[]{t, p, v};
            default: return new double[]{v, p, q};
        }
    }
}