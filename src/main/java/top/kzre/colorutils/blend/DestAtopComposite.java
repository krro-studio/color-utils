package top.kzre.colorutils.blend;

public class DestAtopComposite {
    public static float[] composite(float[] backdrop, float[] source) {
        float[] out = new float[4];
        composite(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void composite(float[] out, float[] backdrop, float[] source) {
        composite(out, 0, backdrop, 0, source, 0);
    }

    public static void composite(float[] out, int outOff, float[] backdrop, float[] source) {
        composite(out, outOff, backdrop, 0, source, 0);
    }

    public static void composite(float[] out, int outOff,
                                 float[] backdrop, int bOff,
                                 float[] source, int sOff) {
        AtopComposite.composite(out, outOff, source, sOff, backdrop, bOff);  // 参数交换
    }
}
