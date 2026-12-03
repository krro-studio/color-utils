package top.kzre.colorutils.blend;

import top.kzre.krro.util.math.KMath;

public class DivideBlend {
    private DivideBlend() {}

    // ── divide ──────────────────────────────────────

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
            out[outOff + i] = (s == 0.0f) ? 1.0f : KMath.clamp01(backdrop[bOff + i] / s);
        }
    }
}
