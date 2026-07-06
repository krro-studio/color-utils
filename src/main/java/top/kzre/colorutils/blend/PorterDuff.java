package top.kzre.colorutils.blend;

/**
 * Porter‑Duff 合成操作，所有颜色为 RGBA 数组 [r,g,b,a]，分量 0..1。
 */
public final class PorterDuff {

    private PorterDuff() {}

    // ── 操作名称常量 ──────────────────────────────────────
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

    // ── 基础合成 ──────────────────────────────────────────
    public static double[] clear(double[] b, double[] s) {
        return new double[]{ 0.0, 0.0, 0.0, 0.0 };
    }

    public static double[] source(double[] b, double[] s) {
        return new double[]{ s[0], s[1], s[2], s[3] };
    }

    public static double[] dest(double[] b, double[] s) {
        return new double[]{ b[0], b[1], b[2], b[3] };
    }

    public static double[] over(double[] b, double[] s) {
        double ab = b[3], as = s[3];
        double aOut = as + ab * (1.0 - as);
        if (aOut == 0.0) return new double[]{ 0, 0, 0, 0 };
        double invA = 1.0 / aOut;
        return new double[]{
                (s[0] * as + b[0] * ab * (1.0 - as)) * invA,
                (s[1] * as + b[1] * ab * (1.0 - as)) * invA,
                (s[2] * as + b[2] * ab * (1.0 - as)) * invA,
                aOut
        };
    }

    public static double[] in(double[] b, double[] s) {
        double aOut = s[3] * b[3];
        if (aOut == 0.0) return new double[]{ 0, 0, 0, 0 };
        return new double[]{ s[0], s[1], s[2], aOut };
    }

    public static double[] out(double[] b, double[] s) {
        double aOut = s[3] * (1.0 - b[3]);
        if (aOut == 0.0) return new double[]{ 0, 0, 0, 0 };
        return new double[]{ s[0], s[1], s[2], aOut };
    }

    public static double[] atop(double[] b, double[] s) {
        double aOut = b[3];
        if (aOut == 0.0) return new double[]{ 0, 0, 0, 0 };
        double invA = 1.0 / aOut;
        double as = s[3];
        return new double[]{
                (s[0] * as + b[0] * (1.0 - as)) * invA,
                (s[1] * as + b[1] * (1.0 - as)) * invA,
                (s[2] * as + b[2] * (1.0 - as)) * invA,
                aOut
        };
    }

    // 对称变体
    public static double[] destOver(double[] b, double[] s) { return over(s, b); }
    public static double[] destIn(double[] b, double[] s)   { return in(s, b); }
    public static double[] destOut(double[] b, double[] s)  { return out(s, b); }
    public static double[] destAtop(double[] b, double[] s) { return atop(s, b); }

    public static double[] xor(double[] b, double[] s) {
        double ab = b[3], as = s[3];
        double aOut = as * (1.0 - ab) + ab * (1.0 - as);
        if (aOut == 0.0) return new double[]{ 0, 0, 0, 0 };
        double invA = 1.0 / aOut;
        return new double[]{
                (s[0] * as * (1.0 - ab) + b[0] * ab * (1.0 - as)) * invA,
                (s[1] * as * (1.0 - ab) + b[1] * ab * (1.0 - as)) * invA,
                (s[2] * as * (1.0 - ab) + b[2] * ab * (1.0 - as)) * invA,
                aOut
        };
    }

    public static double[] lighter(double[] b, double[] s) {
        double ab = b[3], as = s[3];
        double aOut = Math.min(1.0, as + ab);
        if (aOut == 0.0) return new double[]{ 0, 0, 0, 0 };
        double invA = 1.0 / aOut;
        return new double[]{
                (s[0] * as + b[0] * ab) * invA,
                (s[1] * as + b[1] * ab) * invA,
                (s[2] * as + b[2] * ab) * invA,
                aOut
        };
    }

    /**
     * 根据操作名执行 Porter‑Duff 合成。
     * @param op 操作名称常量（见本类静态字段）
     * @param backdrop 背景 RGBA
     * @param source 源 RGBA
     * @return 合成结果 RGBA
     */
    public static double[] composite(String op, double[] backdrop, double[] source) {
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