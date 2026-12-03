package top.kzre.colorutils.blend;

public class PinLightBlend {
    private PinLightBlend() {}

    // ── pinLight ──────────────────────────────────────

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
        for (int i = 0; i < 3; i++) {
            float b = backdrop[bOff + i];
            float s = source[sOff + i];
            if (s <= 0.5f) {
                float val = 2.0f * s;
                out[outOff + i] = Math.min(b, val);
            } else {
                float val = 2.0f * (s - 0.5f);
                out[outOff + i] = Math.max(b, val);
            }
        }
    }
}
