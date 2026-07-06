package top.kzre.colorutils.blend;

/**
 * Porter‑Duff 合成操作，所有颜色为 RGBA 数组 [r,g,b,a]，分量 0..1。
 * 精度 float。
 */
public final class PorterDuff {

    private PorterDuff() {}

    public static final String CLEAR      = "clear";
    public static final String SOURCE     = "source";
    public static final String DEST       = "dest";
    public static final String OVER       = "over";
    public static final String IN         = "in";
    public static final String OUT        = "out";
    public static final String ATOP       = "atop";
    public static final String DEST_OVER  = "dest-over";
    public static final String DEST_IN    = "dest-in";
    public static final String DEST_OUT   = "dest-out";
    public static final String DEST_ATOP  = "dest-atop";
    public static final String XOR        = "xor";
    public static final String LIGHTER    = "lighter";

    public static float[] clear(float[] b, float[] s) {
        return new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };
    }

    public static float[] source(float[] b, float[] s) {
        return new float[]{ s[0], s[1], s[2], s[3] };
    }

    public static float[] dest(float[] b, float[] s) {
        return new float[]{ b[0], b[1], b[2], b[3] };
    }

    public static float[] over(float[] b, float[] s) {
        float ab = b[3], as = s[3];
        float aOut = as + ab * (1.0f - as);
        if (aOut == 0.0f) return new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };
        float invA = 1.0f / aOut;
        return new float[]{
                (s[0] * as + b[0] * ab * (1.0f - as)) * invA,
                (s[1] * as + b[1] * ab * (1.0f - as)) * invA,
                (s[2] * as + b[2] * ab * (1.0f - as)) * invA,
                aOut
        };
    }

    public static float[] in(float[] b, float[] s) {
        float aOut = s[3] * b[3];
        if (aOut == 0.0f) return new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };
        return new float[]{ s[0], s[1], s[2], aOut };
    }

    public static float[] out(float[] b, float[] s) {
        float aOut = s[3] * (1.0f - b[3]);
        if (aOut == 0.0f) return new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };
        return new float[]{ s[0], s[1], s[2], aOut };
    }

    public static float[] atop(float[] b, float[] s) {
        float aOut = b[3];
        if (aOut == 0.0f) return new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };
        float invA = 1.0f / aOut;
        float as = s[3];
        return new float[]{
                (s[0] * as + b[0] * (1.0f - as)) * invA,
                (s[1] * as + b[1] * (1.0f - as)) * invA,
                (s[2] * as + b[2] * (1.0f - as)) * invA,
                aOut
        };
    }

    public static float[] destOver(float[] b, float[] s) { return over(s, b); }
    public static float[] destIn(float[] b, float[] s)   { return in(s, b); }
    public static float[] destOut(float[] b, float[] s)  { return out(s, b); }
    public static float[] destAtop(float[] b, float[] s) { return atop(s, b); }

    public static float[] xor(float[] b, float[] s) {
        float ab = b[3], as = s[3];
        float aOut = as * (1.0f - ab) + ab * (1.0f - as);
        if (aOut == 0.0f) return new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };
        float invA = 1.0f / aOut;
        return new float[]{
                (s[0] * as * (1.0f - ab) + b[0] * ab * (1.0f - as)) * invA,
                (s[1] * as * (1.0f - ab) + b[1] * ab * (1.0f - as)) * invA,
                (s[2] * as * (1.0f - ab) + b[2] * ab * (1.0f - as)) * invA,
                aOut
        };
    }

    public static float[] lighter(float[] b, float[] s) {
        float ab = b[3], as = s[3];
        float aOut = (as + ab < 1.0f) ? (as + ab) : 1.0f; // 替代 Math.min
        if (aOut == 0.0f) return new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };
        float invA = 1.0f / aOut;
        return new float[]{
                (s[0] * as + b[0] * ab) * invA,
                (s[1] * as + b[1] * ab) * invA,
                (s[2] * as + b[2] * ab) * invA,
                aOut
        };
    }

    /**
     * 根据操作名执行 Porter‑Duff 合成。
     * @param op 操作名称常量
     * @param backdrop 背景 RGBA (float[4])
     * @param source 源 RGBA (float[4])
     * @return 合成结果 RGBA (float[4])
     */
    public static float[] composite(String op, float[] backdrop, float[] source) {
        switch (op) {
            case CLEAR:      return clear(backdrop, source);
            case SOURCE:     return source(backdrop, source);
            case DEST:       return dest(backdrop, source);
            case OVER:       return over(backdrop, source);
            case IN:         return in(backdrop, source);
            case OUT:        return out(backdrop, source);
            case ATOP:       return atop(backdrop, source);
            case DEST_OVER:  return destOver(backdrop, source);
            case DEST_IN:    return destIn(backdrop, source);
            case DEST_OUT:   return destOut(backdrop, source);
            case DEST_ATOP:  return destAtop(backdrop, source);
            case XOR:        return xor(backdrop, source);
            case LIGHTER:    return lighter(backdrop, source);
            default:
                throw new IllegalArgumentException("Unknown Porter-Duff operation: " + op);
        }
    }
}