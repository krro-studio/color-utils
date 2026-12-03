package top.kzre.colorutils.blend;

public class DifferenceBlend {
    private DifferenceBlend() {}

    // ── difference ──────────────────────────────────────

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
        out[outOff]     = Math.abs(backdrop[bOff] - source[sOff]);
        out[outOff + 1] = Math.abs(backdrop[bOff + 1] - source[sOff + 1]);
        out[outOff + 2] = Math.abs(backdrop[bOff + 2] - source[sOff + 2]);
    }
}
