package top.kzre.colorutils.color;

public final class HSV {
    private HSV() {}

    public static float[] hsv(float h, float s, float v) {
        return new float[]{h, s, v};
    }

    public static float hue(float[] hsv)        { return hsv[0]; }
    public static float saturation(float[] hsv) { return hsv[1]; }
    public static float value(float[] hsv)      { return hsv[2]; }

    public static float[] fromRgb(float[] rgb) {
        float r = rgb[0], g = rgb[1], b = rgb[2];
        float max = (r > g) ? ((r > b) ? r : b) : ((g > b) ? g : b);
        float min = (r < g) ? ((r < b) ? r : b) : ((g < b) ? g : b);
        float d = max - min;
        float v = max;
        if (d == 0.0f) {
            return new float[]{0.0f, 0.0f, v};
        }
        float s = d / max;
        float h;
        if (max == r) {
            h = (g - b) / d + (g < b ? 6.0f : 0.0f);
        } else if (max == g) {
            h = (b - r) / d + 2.0f;
        } else {
            h = (r - g) / d + 4.0f;
        }
        h *= 60.0f;
        return new float[]{h, s, v};
    }

    public static float[] toRgb(float[] hsv) {
        float h = hsv[0], s = hsv[1], v = hsv[2];
        if (s == 0.0f) {
            return new float[]{v, v, v};
        }
        float hi = (float) Math.floor(h / 60.0f) % 6;
        float f = h / 60.0f - (float) Math.floor(h / 60.0f);
        float p = v * (1.0f - s);
        float q = v * (1.0f - f * s);
        float t = v * (1.0f - (1.0f - f) * s);

        switch ((int) hi) {
            case 0:  return new float[]{v, t, p};
            case 1:  return new float[]{q, v, p};
            case 2:  return new float[]{p, v, t};
            case 3:  return new float[]{p, q, v};
            case 4:  return new float[]{t, p, v};
            default: return new float[]{v, p, q};
        }
    }
}