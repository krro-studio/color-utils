package top.kzre.colorutils.blend;

import top.kzre.krro.util.math.KMath;

public class VividLightBlend {
    private VividLightBlend() {}

    // ── vividLight ──────────────────────────────────────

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
            float val;
            if (s <= 0.5f) {
                float s2 = 2.0f * s;
                val = (s2 <= 0.0f) ? b : KMath.clamp01(1.0f - (1.0f - b) / s2);
            } else {
                float s2 = 2.0f * (s - 0.5f);
                val = (s2 >= 1.0f) ? 1.0f : KMath.clamp01(b / (1.0f - s2));
            }
            out[outOff + i] = val;
        }
    }
}
