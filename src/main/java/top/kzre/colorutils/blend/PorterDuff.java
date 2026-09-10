package top.kzre.colorutils.blend;

/**
 * Porter‑Duff 合成操作，所有颜色为 RGBA 数组 [r,g,b,a]，分量 0..1。
 * 提供四种 API 风格，所有方法均为纯函数，线程安全。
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

    // ── CLEAR ──────────────────────────────────────────

    public static float[] clear(float[] backdrop, float[] source) {
        float[] out = new float[4];
        clear(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void clear(float[] out, float[] backdrop, float[] source) {
        clear(out, 0, backdrop, 0, source, 0);
    }

    public static void clear(float[] out, int outOff, float[] backdrop, float[] source) {
        clear(out, outOff, backdrop, 0, source, 0);
    }

    public static void clear(float[] out, int outOff,
                             float[] backdrop, int bOff,
                             float[] source, int sOff) {
        out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
    }

    // ── SOURCE ──────────────────────────────────────────

    public static float[] source(float[] backdrop, float[] source) {
        float[] out = new float[4];
        source(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void source(float[] out, float[] backdrop, float[] source) {
        source(out, 0, backdrop, 0, source, 0);
    }

    public static void source(float[] out, int outOff, float[] backdrop, float[] source) {
        source(out, outOff, backdrop, 0, source, 0);
    }

    public static void source(float[] out, int outOff,
                              float[] backdrop, int bOff,
                              float[] source, int sOff) {
        System.arraycopy(source, sOff, out, outOff, 4);
    }

    // ── DEST ────────────────────────────────────────────

    public static float[] dest(float[] backdrop, float[] source) {
        float[] out = new float[4];
        dest(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void dest(float[] out, float[] backdrop, float[] source) {
        dest(out, 0, backdrop, 0, source, 0);
    }

    public static void dest(float[] out, int outOff, float[] backdrop, float[] source) {
        dest(out, outOff, backdrop, 0, source, 0);
    }

    public static void dest(float[] out, int outOff,
                            float[] backdrop, int bOff,
                            float[] source, int sOff) {
        System.arraycopy(backdrop, bOff, out, outOff, 4);
    }

    // ── OVER ────────────────────────────────────────────

    public static float[] over(float[] backdrop, float[] source) {
        float[] out = new float[4];
        over(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void over(float[] out, float[] backdrop, float[] source) {
        over(out, 0, backdrop, 0, source, 0);
    }

    public static void over(float[] out, int outOff, float[] backdrop, float[] source) {
        over(out, outOff, backdrop, 0, source, 0);
    }

    public static void over(float[] out, int outOff,
                            float[] backdrop, int bOff,
                            float[] source, int sOff) {
        float ab = backdrop[bOff + 3];
        float as = source[sOff + 3];
        float aOut = as + ab * (1.0f - as);
        if (aOut == 0.0f) {
            out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            return;
        }
        float invA = 1.0f / aOut;
        out[outOff]     = (source[sOff] * as + backdrop[bOff] * ab * (1.0f - as)) * invA;
        out[outOff + 1] = (source[sOff + 1] * as + backdrop[bOff + 1] * ab * (1.0f - as)) * invA;
        out[outOff + 2] = (source[sOff + 2] * as + backdrop[bOff + 2] * ab * (1.0f - as)) * invA;
        out[outOff + 3] = aOut;
    }

    // ── PRE-OVER ───────────────────────────────────────
// out = src + dst * (1 - as)
    public static float[] preOver(float[] backdrop, float[] source) {
        float[] out = new float[4];
        preOver(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void preOver(float[] out, float[] backdrop, float[] source) {
        preOver(out, 0, backdrop, 0, source, 0);
    }

    public static void preOver(float[] out, int outOff, float[] backdrop, float[] source) {
        preOver(out, outOff, backdrop, 0, source, 0);
    }

    public static void preOver(float[] out, int outOff,
                               float[] backdrop, int bOff,
                               float[] source, int sOff) {
        float ab = backdrop[bOff + 3];
        float as = source[sOff + 3];
        float invAs = 1.0f - as;
        out[outOff]     = source[sOff]     + backdrop[bOff]     * invAs;
        out[outOff + 1] = source[sOff + 1] + backdrop[bOff + 1] * invAs;
        out[outOff + 2] = source[sOff + 2] + backdrop[bOff + 2] * invAs;
        out[outOff + 3] = as + ab * invAs;
    }


    // ── IN ──────────────────────────────────────────────

    public static float[] in(float[] backdrop, float[] source) {
        float[] out = new float[4];
        in(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void in(float[] out, float[] backdrop, float[] source) {
        in(out, 0, backdrop, 0, source, 0);
    }

    public static void in(float[] out, int outOff, float[] backdrop, float[] source) {
        in(out, outOff, backdrop, 0, source, 0);
    }

    public static void in(float[] out, int outOff,
                          float[] backdrop, int bOff,
                          float[] source, int sOff) {
        float aOut = source[sOff + 3] * backdrop[bOff + 3];
        if (aOut == 0.0f) {
            out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            return;
        }
        out[outOff]     = source[sOff];
        out[outOff + 1] = source[sOff + 1];
        out[outOff + 2] = source[sOff + 2];
        out[outOff + 3] = aOut;
    }

    // ── OUT ─────────────────────────────────────────────

    public static float[] out(float[] backdrop, float[] source) {
        float[] out = new float[4];
        out(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void out(float[] out, float[] backdrop, float[] source) {
        out(out, 0, backdrop, 0, source, 0);
    }

    public static void out(float[] out, int outOff, float[] backdrop, float[] source) {
        out(out, outOff, backdrop, 0, source, 0);
    }

    public static void out(float[] out, int outOff,
                           float[] backdrop, int bOff,
                           float[] source, int sOff) {
        float aOut = source[sOff + 3] * (1.0f - backdrop[bOff + 3]);
        if (aOut == 0.0f) {
            out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            return;
        }
        out[outOff]     = source[sOff];
        out[outOff + 1] = source[sOff + 1];
        out[outOff + 2] = source[sOff + 2];
        out[outOff + 3] = aOut;
    }

    // ── ATOP ────────────────────────────────────────────

    public static float[] atop(float[] backdrop, float[] source) {
        float[] out = new float[4];
        atop(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void atop(float[] out, float[] backdrop, float[] source) {
        atop(out, 0, backdrop, 0, source, 0);
    }

    public static void atop(float[] out, int outOff, float[] backdrop, float[] source) {
        atop(out, outOff, backdrop, 0, source, 0);
    }

    public static void atop(float[] out, int outOff,
                            float[] backdrop, int bOff,
                            float[] source, int sOff) {
        float aOut = backdrop[bOff + 3];
        if (aOut == 0.0f) {
            out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            return;
        }
        float invA = 1.0f / aOut;
        float as = source[sOff + 3];
        out[outOff]     = (source[sOff] * as + backdrop[bOff] * (1.0f - as)) * invA;
        out[outOff + 1] = (source[sOff + 1] * as + backdrop[bOff + 1] * (1.0f - as)) * invA;
        out[outOff + 2] = (source[sOff + 2] * as + backdrop[bOff + 2] * (1.0f - as)) * invA;
        out[outOff + 3] = aOut;
    }

    // ── DEST_OVER ──────────────────────────────────────

    public static float[] destOver(float[] backdrop, float[] source) {
        float[] out = new float[4];
        destOver(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void destOver(float[] out, float[] backdrop, float[] source) {
        destOver(out, 0, backdrop, 0, source, 0);
    }

    public static void destOver(float[] out, int outOff, float[] backdrop, float[] source) {
        destOver(out, outOff, backdrop, 0, source, 0);
    }

    public static void destOver(float[] out, int outOff,
                                float[] backdrop, int bOff,
                                float[] source, int sOff) {
        over(out, outOff, source, sOff, backdrop, bOff);  // 参数交换
    }

    // ── DEST_IN ────────────────────────────────────────

    public static float[] destIn(float[] backdrop, float[] source) {
        float[] out = new float[4];
        destIn(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void destIn(float[] out, float[] backdrop, float[] source) {
        destIn(out, 0, backdrop, 0, source, 0);
    }

    public static void destIn(float[] out, int outOff, float[] backdrop, float[] source) {
        destIn(out, outOff, backdrop, 0, source, 0);
    }

    public static void destIn(float[] out, int outOff,
                              float[] backdrop, int bOff,
                              float[] source, int sOff) {
        in(out, outOff, source, sOff, backdrop, bOff);  // 参数交换
    }

    // ── DEST_OUT ──────────────────────────────────────

    public static float[] destOut(float[] backdrop, float[] source) {
        float[] out = new float[4];
        destOut(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void destOut(float[] out, float[] backdrop, float[] source) {
        destOut(out, 0, backdrop, 0, source, 0);
    }

    public static void destOut(float[] out, int outOff, float[] backdrop, float[] source) {
        destOut(out, outOff, backdrop, 0, source, 0);
    }

    public static void destOut(float[] out, int outOff,
                               float[] backdrop, int bOff,
                               float[] source, int sOff) {
        out(out, outOff, source, sOff, backdrop, bOff);  // 参数交换
    }

    // ── DEST_ATOP ──────────────────────────────────────

    public static float[] destAtop(float[] backdrop, float[] source) {
        float[] out = new float[4];
        destAtop(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void destAtop(float[] out, float[] backdrop, float[] source) {
        destAtop(out, 0, backdrop, 0, source, 0);
    }

    public static void destAtop(float[] out, int outOff, float[] backdrop, float[] source) {
        destAtop(out, outOff, backdrop, 0, source, 0);
    }

    public static void destAtop(float[] out, int outOff,
                                float[] backdrop, int bOff,
                                float[] source, int sOff) {
        atop(out, outOff, source, sOff, backdrop, bOff);  // 参数交换
    }

    // ── XOR ─────────────────────────────────────────────

    public static float[] xor(float[] backdrop, float[] source) {
        float[] out = new float[4];
        xor(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void xor(float[] out, float[] backdrop, float[] source) {
        xor(out, 0, backdrop, 0, source, 0);
    }

    public static void xor(float[] out, int outOff, float[] backdrop, float[] source) {
        xor(out, outOff, backdrop, 0, source, 0);
    }

    public static void xor(float[] out, int outOff,
                           float[] backdrop, int bOff,
                           float[] source, int sOff) {
        float ab = backdrop[bOff + 3];
        float as = source[sOff + 3];
        float aOut = as * (1.0f - ab) + ab * (1.0f - as);
        if (aOut == 0.0f) {
            out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            return;
        }
        float invA = 1.0f / aOut;
        out[outOff]     = (source[sOff] * as * (1.0f - ab) + backdrop[bOff] * ab * (1.0f - as)) * invA;
        out[outOff + 1] = (source[sOff + 1] * as * (1.0f - ab) + backdrop[bOff + 1] * ab * (1.0f - as)) * invA;
        out[outOff + 2] = (source[sOff + 2] * as * (1.0f - ab) + backdrop[bOff + 2] * ab * (1.0f - as)) * invA;
        out[outOff + 3] = aOut;
    }

    // ── LIGHTER ─────────────────────────────────────────

    public static float[] lighter(float[] backdrop, float[] source) {
        float[] out = new float[4];
        lighter(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void lighter(float[] out, float[] backdrop, float[] source) {
        lighter(out, 0, backdrop, 0, source, 0);
    }

    public static void lighter(float[] out, int outOff, float[] backdrop, float[] source) {
        lighter(out, outOff, backdrop, 0, source, 0);
    }

    public static void lighter(float[] out, int outOff,
                               float[] backdrop, int bOff,
                               float[] source, int sOff) {
        float ab = backdrop[bOff + 3];
        float as = source[sOff + 3];
        float aOut = Math.min(as + ab, 1.0f);
        if (aOut == 0.0f) {
            out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            return;
        }
        float invA = 1.0f / aOut;
        out[outOff]     = (source[sOff] * as + backdrop[bOff] * ab) * invA;
        out[outOff + 1] = (source[sOff + 1] * as + backdrop[bOff + 1] * ab) * invA;
        out[outOff + 2] = (source[sOff + 2] * as + backdrop[bOff + 2] * ab) * invA;
        out[outOff + 3] = aOut;
    }

    // ── COMPOSITE (调度) ──────────────────────────────

    public static float[] composite(String op, float[] backdrop, float[] source) {
        float[] out = new float[4];
        composite(op, out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void composite(String op, float[] out, float[] backdrop, float[] source) {
        composite(op, out, 0, backdrop, 0, source, 0);
    }

    public static void composite(String op, float[] out, int outOff, float[] backdrop, float[] source) {
        composite(op, out, outOff, backdrop, 0, source, 0);
    }

    public static void composite(String op, float[] out, int outOff,
                                 float[] backdrop, int bOff,
                                 float[] source, int sOff) {
        switch (op) {
            case CLEAR:      clear(out, outOff, backdrop, bOff, source, sOff); break;
            case SOURCE:     source(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST:       dest(out, outOff, backdrop, bOff, source, sOff); break;
            case OVER:       over(out, outOff, backdrop, bOff, source, sOff); break;
            case IN:         in(out, outOff, backdrop, bOff, source, sOff); break;
            case OUT:        out(out, outOff, backdrop, bOff, source, sOff); break;
            case ATOP:       atop(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_OVER:  destOver(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_IN:    destIn(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_OUT:   destOut(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_ATOP:  destAtop(out, outOff, backdrop, bOff, source, sOff); break;
            case XOR:        xor(out, outOff, backdrop, bOff, source, sOff); break;
            case LIGHTER:    lighter(out, outOff, backdrop, bOff, source, sOff); break;
            default:
                throw new IllegalArgumentException("Unknown Porter-Duff operation: " + op);
        }
    }
}