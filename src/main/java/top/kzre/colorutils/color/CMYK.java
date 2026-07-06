package top.kzre.colorutils.color;

public final class CMYK {
    private CMYK() {}

    public static float[] cmyk(float c, float m, float y, float k) {
        return new float[]{c, m, y, k};
    }

    public static float cyan(float[] cmyk)    { return cmyk[0]; }
    public static float magenta(float[] cmyk) { return cmyk[1]; }
    public static float yellow(float[] cmyk)  { return cmyk[2]; }
    public static float black(float[] cmyk)   { return cmyk[3]; }

    public static float[] fromRgb(float[] rgb) {
        float r = rgb[0], g = rgb[1], b = rgb[2];
        // 用三元表达式计算 max(r, g, b)
        float max = (r > g) ? ((r > b) ? r : b) : ((g > b) ? g : b);
        float k = 1.0f - max;
        if (k >= 0.9999f) {
            return new float[]{0.0f, 0.0f, 0.0f, 1.0f};
        }
        float inv = 1.0f / (1.0f - k);
        float c = (1.0f - r - k) * inv;
        float m = (1.0f - g - k) * inv;
        float y = (1.0f - b - k) * inv;
        return new float[]{c, m, y, k};
    }

    public static float[] toRgb(float[] cmyk) {
        float c = cmyk[0], m = cmyk[1], y = cmyk[2], k = cmyk[3];
        float r = (1.0f - c) * (1.0f - k);
        float g = (1.0f - m) * (1.0f - k);
        float b = (1.0f - y) * (1.0f - k);
        // 用三元表达式 clamp 到 1.0
        return new float[]{
                (r > 1.0f) ? 1.0f : r,
                (g > 1.0f) ? 1.0f : g,
                (b > 1.0f) ? 1.0f : b
        };
    }
}