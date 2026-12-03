package top.kzre.colorutils.blend;

/**
 * Porter‑Duff 合成操作，所有颜色为 RGBA 数组 [r,g,b,a]，分量 0..1。
 * 提供四种 API 风格，所有方法均为纯函数，线程安全。
 */
public final class Composite {

    private Composite() {}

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
            case CLEAR:      ClearComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case SOURCE:     SourceComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST:       DestComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case OVER:       OverComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case IN:         InComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case OUT:        OutComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case ATOP:       AtopComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_OVER:  DestOverComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_IN:    DestInComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_OUT:   DestOutComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case DEST_ATOP:  DestAtopComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case XOR:        XorComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            case LIGHTER:    LighterComposite.composite(out, outOff, backdrop, bOff, source, sOff); break;
            default:
                throw new IllegalArgumentException("Unknown Porter-Duff operation: " + op);
        }
    }
}