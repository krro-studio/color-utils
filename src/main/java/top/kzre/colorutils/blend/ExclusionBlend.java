package top.kzre.colorutils.blend;

public class ExclusionBlend {
    private ExclusionBlend() {}

    // ── exclusion ──────────────────────────────────────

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
        out[outOff]     = b0 + s0 - 2.0f * b0 * s0;
        out[outOff + 1] = b1 + s1 - 2.0f * b1 * s1;
        out[outOff + 2] = b2 + s2 - 2.0f * b2 * s2;
    }
}
