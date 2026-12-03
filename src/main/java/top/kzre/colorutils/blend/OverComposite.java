package top.kzre.colorutils.blend;

public class OverComposite {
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
        float ab = backdrop[bOff + 3];
        float as = source[sOff + 3];
        float aOut = as + ab * (1.0f - as);
        if (aOut == 0.0f) {
            out[outOff] = out[outOff + 1] = out[outOff + 2] = out[outOff + 3] = 0.0f;
            return;
        }
        float invA = 1.0f / aOut;
        out[outOff] = (source[sOff] * as + backdrop[bOff] * ab * (1.0f - as)) * invA;
        out[outOff + 1] = (source[sOff + 1] * as + backdrop[bOff + 1] * ab * (1.0f - as)) * invA;
        out[outOff + 2] = (source[sOff + 2] * as + backdrop[bOff + 2] * ab * (1.0f - as)) * invA;
        out[outOff + 3] = aOut;
    }
}
