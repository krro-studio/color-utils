package top.kzre.colorutils.color;

public final class OKLCh {
    private OKLCh() {}

    public static float[] oklch(float L, float C, float h) {
        return new float[]{L, C, h};
    }

    public static float[] fromOklab(float[] oklab) {
        float L = oklab[0], a = oklab[1], b = oklab[2];
        float C = (float) Math.sqrt(a*a + b*b);
        float h;
        if (C < 1e-10f) {
            h = 0.0f;
        } else {
            h = (float) Math.toDegrees(Math.atan2(b, a));
            h = (h + 360.0f) % 360.0f;
        }
        return new float[]{L, C, h};
    }

    public static float[] toOklab(float[] oklch) {
        float L = oklch[0], C = oklch[1], hRad = (float) Math.toRadians(oklch[2]);
        float a = C * (float) Math.cos(hRad);
        float b = C * (float) Math.sin(hRad);
        return new float[]{L, a, b};
    }

    public static float[] fromRgb(float[] rgb) {
        return fromOklab(OKLab.fromRgb(rgb));
    }

    public static float[] toRgb(float[] oklch) {
        return OKLab.toRgb(toOklab(oklch));
    }
}