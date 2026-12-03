package top.kzre.colorutils.blend;

import top.kzre.krro.util.math.KMath;

public class ColorDodgeBlend {
    private ColorDodgeBlend() {}


    // ── colorDodge ──────────────────────────────────────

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
            float s = source[sOff + i];
            if (s >= 1.0f) {
                out[outOff + i] = 1.0f;
            } else {
                out[outOff + i] = KMath.clamp01(backdrop[bOff + i] / (1.0f - s));
            }
        }
    }
}
