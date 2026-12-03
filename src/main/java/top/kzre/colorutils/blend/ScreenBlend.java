package top.kzre.colorutils.blend;

public class ScreenBlend {
    private ScreenBlend() {}

    // ── screen ──────────────────────────────────────

    public static float[] blend(float[] backdrop, float[] source) {
        float[] out = new float[3];
        blend(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void blend(float[] out, float[] backdrop, float[] source) {
        blend(out, 0, backdrop, 0, source, 0);
    }

    public static void blend(float[] out, int outOff, float[] backdrop, float[] source) {
        blend(out, outOff, backdrop, 0, source, 0);
    }

    public static void blend(float[] out, int outOff,
                             float[] backdrop, int bOff,
                             float[] source, int sOff) {
        float b0 = backdrop[bOff], b1 = backdrop[bOff + 1], b2 = backdrop[bOff + 2];
        float s0 = source[sOff], s1 = source[sOff + 1], s2 = source[sOff + 2];
        out[outOff]     = 1.0f - (1.0f - b0) * (1.0f - s0);
        out[outOff + 1] = 1.0f - (1.0f - b1) * (1.0f - s1);
        out[outOff + 2] = 1.0f - (1.0f - b2) * (1.0f - s2);
    }
}
