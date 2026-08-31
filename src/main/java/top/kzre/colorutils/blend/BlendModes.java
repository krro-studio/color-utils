package top.kzre.colorutils.blend;

import top.kzre.krro.util.math.KMath;

/**
 * 各混合模式的纯函数实现，操作无 alpha 的 float[3] RGB 分量。
 * 提供四种 API 风格，所有方法均为纯函数，线程安全。
 */
public final class BlendModes {

    private BlendModes() {}

    // ── normal ──────────────────────────────────────────

    public static float[] normal(float[] backdrop, float[] source) {
        float[] out = new float[3];
        normal(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void normal(float[] out, float[] backdrop, float[] source) {
        normal(out, 0, backdrop, 0, source, 0);
    }

    public static void normal(float[] out, int outOff, float[] backdrop, float[] source) {
        normal(out, outOff, backdrop, 0, source, 0);
    }

    public static void normal(float[] out, int outOff,
                              float[] backdrop, int bOff,
                              float[] source, int sOff) {
        System.arraycopy(source, sOff, out, outOff, 3);
    }

    // ── multiply ──────────────────────────────────────

    public static float[] multiply(float[] backdrop, float[] source) {
        float[] out = new float[3];
        multiply(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void multiply(float[] out, float[] backdrop, float[] source) {
        multiply(out, 0, backdrop, 0, source, 0);
    }

    public static void multiply(float[] out, int outOff, float[] backdrop, float[] source) {
        multiply(out, outOff, backdrop, 0, source, 0);
    }

    public static void multiply(float[] out, int outOff,
                                float[] backdrop, int bOff,
                                float[] source, int sOff) {
        out[outOff]     = backdrop[bOff] * source[sOff];
        out[outOff + 1] = backdrop[bOff + 1] * source[sOff + 1];
        out[outOff + 2] = backdrop[bOff + 2] * source[sOff + 2];
    }

    // ── screen ──────────────────────────────────────

    public static float[] screen(float[] backdrop, float[] source) {
        float[] out = new float[3];
        screen(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void screen(float[] out, float[] backdrop, float[] source) {
        screen(out, 0, backdrop, 0, source, 0);
    }

    public static void screen(float[] out, int outOff, float[] backdrop, float[] source) {
        screen(out, outOff, backdrop, 0, source, 0);
    }

    public static void screen(float[] out, int outOff,
                              float[] backdrop, int bOff,
                              float[] source, int sOff) {
        float b0 = backdrop[bOff], b1 = backdrop[bOff + 1], b2 = backdrop[bOff + 2];
        float s0 = source[sOff], s1 = source[sOff + 1], s2 = source[sOff + 2];
        out[outOff]     = 1.0f - (1.0f - b0) * (1.0f - s0);
        out[outOff + 1] = 1.0f - (1.0f - b1) * (1.0f - s1);
        out[outOff + 2] = 1.0f - (1.0f - b2) * (1.0f - s2);
    }

    // ── darken ──────────────────────────────────────

    public static float[] darken(float[] backdrop, float[] source) {
        float[] out = new float[3];
        darken(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void darken(float[] out, float[] backdrop, float[] source) {
        darken(out, 0, backdrop, 0, source, 0);
    }

    public static void darken(float[] out, int outOff, float[] backdrop, float[] source) {
        darken(out, outOff, backdrop, 0, source, 0);
    }

    public static void darken(float[] out, int outOff,
                              float[] backdrop, int bOff,
                              float[] source, int sOff) {
        out[outOff]     = Math.min(backdrop[bOff], source[sOff]);
        out[outOff + 1] = Math.min(backdrop[bOff + 1], source[sOff + 1]);
        out[outOff + 2] = Math.min(backdrop[bOff + 2], source[sOff + 2]);
    }

    // ── lighten ──────────────────────────────────────

    public static float[] lighten(float[] backdrop, float[] source) {
        float[] out = new float[3];
        lighten(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void lighten(float[] out, float[] backdrop, float[] source) {
        lighten(out, 0, backdrop, 0, source, 0);
    }

    public static void lighten(float[] out, int outOff, float[] backdrop, float[] source) {
        lighten(out, outOff, backdrop, 0, source, 0);
    }

    public static void lighten(float[] out, int outOff,
                               float[] backdrop, int bOff,
                               float[] source, int sOff) {
        out[outOff]     = Math.max(backdrop[bOff], source[sOff]);
        out[outOff + 1] = Math.max(backdrop[bOff + 1], source[sOff + 1]);
        out[outOff + 2] = Math.max(backdrop[bOff + 2], source[sOff + 2]);
    }

    // ── difference ──────────────────────────────────────

    public static float[] difference(float[] backdrop, float[] source) {
        float[] out = new float[3];
        difference(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void difference(float[] out, float[] backdrop, float[] source) {
        difference(out, 0, backdrop, 0, source, 0);
    }

    public static void difference(float[] out, int outOff, float[] backdrop, float[] source) {
        difference(out, outOff, backdrop, 0, source, 0);
    }

    public static void difference(float[] out, int outOff,
                                  float[] backdrop, int bOff,
                                  float[] source, int sOff) {
        out[outOff]     = Math.abs(backdrop[bOff] - source[sOff]);
        out[outOff + 1] = Math.abs(backdrop[bOff + 1] - source[sOff + 1]);
        out[outOff + 2] = Math.abs(backdrop[bOff + 2] - source[sOff + 2]);
    }

    // ── exclusion ──────────────────────────────────────

    public static float[] exclusion(float[] backdrop, float[] source) {
        float[] out = new float[3];
        exclusion(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void exclusion(float[] out, float[] backdrop, float[] source) {
        exclusion(out, 0, backdrop, 0, source, 0);
    }

    public static void exclusion(float[] out, int outOff, float[] backdrop, float[] source) {
        exclusion(out, outOff, backdrop, 0, source, 0);
    }

    public static void exclusion(float[] out, int outOff,
                                 float[] backdrop, int bOff,
                                 float[] source, int sOff) {
        float b0 = backdrop[bOff], b1 = backdrop[bOff + 1], b2 = backdrop[bOff + 2];
        float s0 = source[sOff], s1 = source[sOff + 1], s2 = source[sOff + 2];
        out[outOff]     = b0 + s0 - 2.0f * b0 * s0;
        out[outOff + 1] = b1 + s1 - 2.0f * b1 * s1;
        out[outOff + 2] = b2 + s2 - 2.0f * b2 * s2;
    }

    // ── overlay ──────────────────────────────────────

    public static float[] overlay(float[] backdrop, float[] source) {
        float[] out = new float[3];
        overlay(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void overlay(float[] out, float[] backdrop, float[] source) {
        overlay(out, 0, backdrop, 0, source, 0);
    }

    public static void overlay(float[] out, int outOff, float[] backdrop, float[] source) {
        overlay(out, outOff, backdrop, 0, source, 0);
    }

    public static void overlay(float[] out, int outOff,
                               float[] backdrop, int bOff,
                               float[] source, int sOff) {
        for (int i = 0; i < 3; i++) {
            float b = backdrop[bOff + i];
            float s = source[sOff + i];
            out[outOff + i] = (b <= 0.5f) ? (2.0f * b * s) : (1.0f - 2.0f * (1.0f - b) * (1.0f - s));
        }
    }

    // ── hardLight ──────────────────────────────────────

    public static float[] hardLight(float[] backdrop, float[] source) {
        float[] out = new float[3];
        hardLight(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void hardLight(float[] out, float[] backdrop, float[] source) {
        hardLight(out, 0, backdrop, 0, source, 0);
    }

    public static void hardLight(float[] out, int outOff, float[] backdrop, float[] source) {
        hardLight(out, outOff, backdrop, 0, source, 0);
    }

    public static void hardLight(float[] out, int outOff,
                                 float[] backdrop, int bOff,
                                 float[] source, int sOff) {
        // hardLight(backdrop, source) = overlay(source, backdrop)
        overlay(out, outOff, source, sOff, backdrop, bOff);
    }

    // ── softLight ──────────────────────────────────────

    public static float[] softLight(float[] backdrop, float[] source) {
        float[] out = new float[3];
        softLight(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void softLight(float[] out, float[] backdrop, float[] source) {
        softLight(out, 0, backdrop, 0, source, 0);
    }

    public static void softLight(float[] out, int outOff, float[] backdrop, float[] source) {
        softLight(out, outOff, backdrop, 0, source, 0);
    }

    public static void softLight(float[] out, int outOff,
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

    // ── colorDodge ──────────────────────────────────────

    public static float[] colorDodge(float[] backdrop, float[] source) {
        float[] out = new float[3];
        colorDodge(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void colorDodge(float[] out, float[] backdrop, float[] source) {
        colorDodge(out, 0, backdrop, 0, source, 0);
    }

    public static void colorDodge(float[] out, int outOff, float[] backdrop, float[] source) {
        colorDodge(out, outOff, backdrop, 0, source, 0);
    }

    public static void colorDodge(float[] out, int outOff,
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

    // ── colorBurn ──────────────────────────────────────

    public static float[] colorBurn(float[] backdrop, float[] source) {
        float[] out = new float[3];
        colorBurn(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void colorBurn(float[] out, float[] backdrop, float[] source) {
        colorBurn(out, 0, backdrop, 0, source, 0);
    }

    public static void colorBurn(float[] out, int outOff, float[] backdrop, float[] source) {
        colorBurn(out, outOff, backdrop, 0, source, 0);
    }

    public static void colorBurn(float[] out, int outOff,
                                 float[] backdrop, int bOff,
                                 float[] source, int sOff) {
        for (int i = 0; i < 3; i++) {
            float s = source[sOff + i];
            if (s <= 0.0f) {
                out[outOff + i] = backdrop[bOff + i];
            } else {
                out[outOff + i] = KMath.clamp01(1.0f - (1.0f - backdrop[bOff + i]) / s);
            }
        }
    }

    // ── linearLight ──────────────────────────────────────

    public static float[] linearLight(float[] backdrop, float[] source) {
        float[] out = new float[3];
        linearLight(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void linearLight(float[] out, float[] backdrop, float[] source) {
        linearLight(out, 0, backdrop, 0, source, 0);
    }

    public static void linearLight(float[] out, int outOff, float[] backdrop, float[] source) {
        linearLight(out, outOff, backdrop, 0, source, 0);
    }

    public static void linearLight(float[] out, int outOff,
                                   float[] backdrop, int bOff,
                                   float[] source, int sOff) {
        for (int i = 0; i < 3; i++) {
            float b = backdrop[bOff + i];
            float s = source[sOff + i];
            float val = (s <= 0.5f) ? (b + 2.0f * s - 1.0f) : (b + 2.0f * (s - 0.5f));
            out[outOff + i] = KMath.clamp01(val);
        }
    }

    // ── vividLight ──────────────────────────────────────

    public static float[] vividLight(float[] backdrop, float[] source) {
        float[] out = new float[3];
        vividLight(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void vividLight(float[] out, float[] backdrop, float[] source) {
        vividLight(out, 0, backdrop, 0, source, 0);
    }

    public static void vividLight(float[] out, int outOff, float[] backdrop, float[] source) {
        vividLight(out, outOff, backdrop, 0, source, 0);
    }

    public static void vividLight(float[] out, int outOff,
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

    // ── pinLight ──────────────────────────────────────

    public static float[] pinLight(float[] backdrop, float[] source) {
        float[] out = new float[3];
        pinLight(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void pinLight(float[] out, float[] backdrop, float[] source) {
        pinLight(out, 0, backdrop, 0, source, 0);
    }

    public static void pinLight(float[] out, int outOff, float[] backdrop, float[] source) {
        pinLight(out, outOff, backdrop, 0, source, 0);
    }

    public static void pinLight(float[] out, int outOff,
                                float[] backdrop, int bOff,
                                float[] source, int sOff) {
        for (int i = 0; i < 3; i++) {
            float b = backdrop[bOff + i];
            float s = source[sOff + i];
            if (s <= 0.5f) {
                float val = 2.0f * s;
                out[outOff + i] = Math.min(b, val);
            } else {
                float val = 2.0f * (s - 0.5f);
                out[outOff + i] = Math.max(b, val);
            }
        }
    }

    // ── hardMix ──────────────────────────────────────

    public static float[] hardMix(float[] backdrop, float[] source) {
        float[] out = new float[3];
        hardMix(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void hardMix(float[] out, float[] backdrop, float[] source) {
        hardMix(out, 0, backdrop, 0, source, 0);
    }

    public static void hardMix(float[] out, int outOff, float[] backdrop, float[] source) {
        hardMix(out, outOff, backdrop, 0, source, 0);
    }

    public static void hardMix(float[] out, int outOff,
                               float[] backdrop, int bOff,
                               float[] source, int sOff) {
        for (int i = 0; i < 3; i++) {
            out[outOff + i] = (backdrop[bOff + i] + source[sOff + i] <= 1.0f) ? 0.0f : 1.0f;
        }
    }

    // ── subtract ──────────────────────────────────────

    public static float[] subtract(float[] backdrop, float[] source) {
        float[] out = new float[3];
        subtract(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void subtract(float[] out, float[] backdrop, float[] source) {
        subtract(out, 0, backdrop, 0, source, 0);
    }

    public static void subtract(float[] out, int outOff, float[] backdrop, float[] source) {
        subtract(out, outOff, backdrop, 0, source, 0);
    }

    public static void subtract(float[] out, int outOff,
                                float[] backdrop, int bOff,
                                float[] source, int sOff) {
        out[outOff]     = KMath.clamp01(backdrop[bOff] - source[sOff]);
        out[outOff + 1] = KMath.clamp01(backdrop[bOff + 1] - source[sOff + 1]);
        out[outOff + 2] = KMath.clamp01(backdrop[bOff + 2] - source[sOff + 2]);
    }

    // ── divide ──────────────────────────────────────

    public static float[] divide(float[] backdrop, float[] source) {
        float[] out = new float[3];
        divide(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void divide(float[] out, float[] backdrop, float[] source) {
        divide(out, 0, backdrop, 0, source, 0);
    }

    public static void divide(float[] out, int outOff, float[] backdrop, float[] source) {
        divide(out, outOff, backdrop, 0, source, 0);
    }

    public static void divide(float[] out, int outOff,
                              float[] backdrop, int bOff,
                              float[] source, int sOff) {
        for (int i = 0; i < 3; i++) {
            float s = source[sOff + i];
            out[outOff + i] = (s == 0.0f) ? 1.0f : KMath.clamp01(backdrop[bOff + i] / s);
        }
    }

    // ── linearBurn ──────────────────────────────────────

    public static float[] linearBurn(float[] backdrop, float[] source) {
        float[] out = new float[3];
        linearBurn(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void linearBurn(float[] out, float[] backdrop, float[] source) {
        linearBurn(out, 0, backdrop, 0, source, 0);
    }

    public static void linearBurn(float[] out, int outOff, float[] backdrop, float[] source) {
        linearBurn(out, outOff, backdrop, 0, source, 0);
    }

    public static void linearBurn(float[] out, int outOff,
                                  float[] backdrop, int bOff,
                                  float[] source, int sOff) {
        out[outOff]     = KMath.clamp01(backdrop[bOff] + source[sOff] - 1.0f);
        out[outOff + 1] = KMath.clamp01(backdrop[bOff + 1] + source[sOff + 1] - 1.0f);
        out[outOff + 2] = KMath.clamp01(backdrop[bOff + 2] + source[sOff + 2] - 1.0f);
    }

    // ── linearDodge ──────────────────────────────────────

    public static float[] linearDodge(float[] backdrop, float[] source) {
        float[] out = new float[3];
        linearDodge(out, 0, backdrop, 0, source, 0);
        return out;
    }

    public static void linearDodge(float[] out, float[] backdrop, float[] source) {
        linearDodge(out, 0, backdrop, 0, source, 0);
    }

    public static void linearDodge(float[] out, int outOff, float[] backdrop, float[] source) {
        linearDodge(out, outOff, backdrop, 0, source, 0);
    }

    public static void linearDodge(float[] out, int outOff,
                                   float[] backdrop, int bOff,
                                   float[] source, int sOff) {
        out[outOff]     = KMath.clamp01(backdrop[bOff] + source[sOff]);
        out[outOff + 1] = KMath.clamp01(backdrop[bOff + 1] + source[sOff + 1]);
        out[outOff + 2] = KMath.clamp01(backdrop[bOff + 2] + source[sOff + 2]);
    }
}