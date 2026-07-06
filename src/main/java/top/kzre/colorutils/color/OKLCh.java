package top.kzre.colorutils.color;

public final class OKLCh {
    private OKLCh() {}

    public static double[] oklch(double L, double C, double h) {
        return new double[]{L, C, h};
    }

    public static double[] fromOklab(double[] oklab) {
        double L = oklab[0], a = oklab[1], b = oklab[2];
        double C = Math.sqrt(a*a + b*b);
        double h;
        if (C < 1e-10) {
            h = 0.0;
        } else {
            h = Math.toDegrees(Math.atan2(b, a));
            h = (h + 360.0) % 360.0;
        }
        return new double[]{L, C, h};
    }

    public static double[] toOklab(double[] oklch) {
        double L = oklch[0], C = oklch[1], hRad = Math.toRadians(oklch[2]);
        double a = C * Math.cos(hRad);
        double b = C * Math.sin(hRad);
        return new double[]{L, a, b};
    }

    public static double[] fromRgb(double[] rgb) {
        return fromOklab(OKLab.fromRgb(rgb));
    }

    public static double[] toRgb(double[] oklch) {
        return OKLab.toRgb(toOklab(oklch));
    }
}