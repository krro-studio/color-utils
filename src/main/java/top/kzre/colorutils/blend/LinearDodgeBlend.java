package top.kzre.colorutils.blend;

import top.kzre.krro.util.math.KMath;

/**
 * 各混合模式的纯函数实现，操作无 alpha 的 float[3] RGB 分量。
 * 提供四种 API 风格，所有方法均为纯函数，线程安全。
 */
final class LinearDodgeBlend {

    private LinearDodgeBlend() {}

    // ── linearDodge ──────────────────────────────────────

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
        out[outOff]     = KMath.clamp01(backdrop[bOff] + source[sOff]);
        out[outOff + 1] = KMath.clamp01(backdrop[bOff + 1] + source[sOff + 1]);
        out[outOff + 2] = KMath.clamp01(backdrop[bOff + 2] + source[sOff + 2]);
    }
}