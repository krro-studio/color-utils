package top.kzre.colorutils.blend;

public class OverlayBlend {
    private OverlayBlend() {}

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
            out[outOff + i] = (b <= 0.5f) ? (2.0f * b * s) : (1.0f - 2.0f * (1.0f - b) * (1.0f - s));
        }
    }
}
