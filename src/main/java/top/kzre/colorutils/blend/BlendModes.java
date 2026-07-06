package top.kzre.colorutils.blend;

/**
 * 各混合模式的纯函数实现，操作 float[3] 无 alpha。
 * 所有方法均为静态，返回新数组。
 * 精度 float，无高阶函数，循环展开以提升性能。
 */
public final class BlendModes {

    private BlendModes() {}

    // 内联 clamp01
    private static float clamp01(float v) {
        if (v < 0.0f) return 0.0f;
        if (v > 1.0f) return 1.0f;
        return v;
    }

    // ── 基本模式 ───────────────────────────────────────────
    public static float[] normal(float[] backdrop, float[] source) {
        return new float[]{ source[0], source[1], source[2] };
    }

    public static float[] multiply(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = b[i] * s[i];
        }
        return res;
    }

    public static float[] screen(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = 1.0f - (1.0f - b[i]) * (1.0f - s[i]);
        }
        return res;
    }

    public static float[] darken(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = b[i] < s[i] ? b[i] : s[i];
        }
        return res;
    }

    public static float[] lighten(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = b[i] > s[i] ? b[i] : s[i];
        }
        return res;
    }

    public static float[] difference(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = Math.abs(b[i] - s[i]);
        }
        return res;
    }

    public static float[] exclusion(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = b[i] + s[i] - 2.0f * b[i] * s[i];
        }
        return res;
    }

    // ── 叠加组 ─────────────────────────────────────────────
    public static float[] overlay(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            float bv = b[i], sv = s[i];
            if (bv <= 0.5f) {
                res[i] = 2.0f * bv * sv;
            } else {
                res[i] = 1.0f - 2.0f * (1.0f - bv) * (1.0f - sv);
            }
        }
        return res;
    }

    public static float[] hardLight(float[] b, float[] s) {
        return overlay(s, b); // 参数交换
    }

    public static float[] softLight(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            float bv = b[i], sv = s[i];
            if (sv <= 0.5f) {
                res[i] = bv - bv * (1.0f - 2.0f * sv) * (1.0f - bv);
            } else {
                float d;
                if (bv <= 0.25f) {
                    d = (16.0f * bv - 4.0f) / (4.0f - bv);
                } else {
                    d = (float) Math.sqrt(bv);
                }
                res[i] = bv + (d - bv) * (2.0f * sv - 1.0f);
            }
        }
        return res;
    }

    // ── 减淡/加深组 ─────────────────────────────────────────
    public static float[] colorDodge(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            if (s[i] >= 1.0f) {
                res[i] = 1.0f;
            } else {
                res[i] = clamp01(b[i] / (1.0f - s[i]));
            }
        }
        return res;
    }

    public static float[] colorBurn(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            if (s[i] <= 0.0f) {
                res[i] = b[i];
            } else {
                res[i] = clamp01(1.0f - (1.0f - b[i]) / s[i]);
            }
        }
        return res;
    }

    public static float[] linearLight(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            float val;
            if (s[i] <= 0.5f) {
                val = b[i] + 2.0f * s[i] - 1.0f;
            } else {
                val = b[i] + 2.0f * (s[i] - 0.5f);
            }
            res[i] = clamp01(val);
        }
        return res;
    }

    public static float[] vividLight(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            float val;
            if (s[i] <= 0.5f) {
                float s2 = 2.0f * s[i];
                if (s2 <= 0.0f) {
                    val = b[i];
                } else {
                    val = 1.0f - (1.0f - b[i]) / s2;
                }
            } else {
                float s2 = 2.0f * (s[i] - 0.5f);
                if (s2 >= 1.0f) {
                    val = 1.0f;
                } else {
                    val = b[i] / (1.0f - s2);
                }
            }
            res[i] = clamp01(val);
        }
        return res;
    }

    public static float[] pinLight(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            if (s[i] <= 0.5f) {
                float val = 2.0f * s[i];
                res[i] = b[i] < val ? b[i] : val;
            } else {
                float val = 2.0f * (s[i] - 0.5f);
                res[i] = b[i] > val ? b[i] : val;
            }
        }
        return res;
    }

    public static float[] hardMix(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = (b[i] + s[i] <= 1.0f) ? 0.0f : 1.0f;
        }
        return res;
    }

    // ── 运算组 ─────────────────────────────────────────────
    public static float[] subtract(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = clamp01(b[i] - s[i]);
        }
        return res;
    }

    public static float[] divide(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            if (s[i] == 0.0f) {
                res[i] = 1.0f;
            } else {
                res[i] = clamp01(b[i] / s[i]);
            }
        }
        return res;
    }

    public static float[] linearBurn(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = clamp01(b[i] + s[i] - 1.0f);
        }
        return res;
    }

    public static float[] linearDodge(float[] b, float[] s) {
        float[] res = new float[3];
        for (int i = 0; i < 3; i++) {
            res[i] = clamp01(b[i] + s[i]);
        }
        return res;
    }
}