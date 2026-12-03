package top.kzre.colorutils.blend;

public class HardLightBlend {
    private HardLightBlend(){}

    // ── hardLight ──────────────────────────────────────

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
        // hardLight(backdrop, source) = overlay(source, backdrop)
        OverlayBlend.blend(out, outOff, source, sOff, backdrop, bOff);
    }
}
