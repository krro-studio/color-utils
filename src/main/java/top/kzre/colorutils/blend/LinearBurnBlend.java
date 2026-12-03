package top.kzre.colorutils.blend;

import top.kzre.krro.util.math.KMath;

public class LinearBurnBlend {
    private LinearBurnBlend() {}
    // ── linearBurn ──────────────────────────────────────

    public static float[] blean(float[] backdrop, float[] source) {
        float[] out = new float[3];
        blean(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void blean(float[] out, float[] backdrop, float[] source) {
        blean(out, 0, backdrop, 0, source, 0);
    }

    public static void blean(float[] out, int outOff, float[] backdrop, float[] source) {
        blean(out, outOff, backdrop, 0, source, 0);
    }

    public static void blean(float[] out, int outOff,
                             float[] backdrop, int bOff,
                             float[] source, int sOff) {
        out[outOff]     = KMath.clamp01(backdrop[bOff] + source[sOff] - 1.0f);
        out[outOff + 1] = KMath.clamp01(backdrop[bOff + 1] + source[sOff + 1] - 1.0f);
        out[outOff + 2] = KMath.clamp01(backdrop[bOff + 2] + source[sOff + 2] - 1.0f);
    }

}
