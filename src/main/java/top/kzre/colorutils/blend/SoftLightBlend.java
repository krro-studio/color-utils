package top.kzre.colorutils.blend;

public class SoftLightBlend {
    private SoftLightBlend() {}

    // ── softLight ──────────────────────────────────────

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
                out[outOff + i] = b - b * (1.0f - 2.0f * s) * (1.0f - b);
            } else {
                float d;
                if (b <= 0.25f) {
                    d = (16.0f * b - 4.0f) / (4.0f - b);
                } else {
                    d = (float) Math.sqrt(b);
                }
                out[outOff + i] = b + (d - b) * (2.0f * s - 1.0f);
            }
        }
    }
}
