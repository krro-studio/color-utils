package top.kzre.colorutils;

import top.kzre.krro.util.math.KMath;

import java.util.HashMap;
import java.util.Map;

/**
 * 颜料混合模拟（基于 RYB 减色模型与 Kubelka-Munk 理论）。
 * 精度 float，所有方法均为静态。
 */
public final class Pigment {

    private Pigment() {}

    // ── 颜料库数据结构 ─────────────────────────────────────
    public static class PigmentData {
        public final float[] k; // 吸收系数 [r,g,b]
        public final float[] s; // 散射系数 [r,g,b]

        public PigmentData(float[] k, float[] s) {
            this.k = k;
            this.s = s;
        }
    }

    // ── 默认颜料库（float 数据） ────────────────────────────
    public static final Map<String, PigmentData> DEFAULT_LIBRARY = new HashMap<>();

    static {
        DEFAULT_LIBRARY.put("titanium-white",   new PigmentData(new float[]{0.01f, 0.01f, 0.01f}, new float[]{0.98f, 0.98f, 0.98f}));
        DEFAULT_LIBRARY.put("cadmium-yellow",   new PigmentData(new float[]{0.05f, 0.05f, 0.6f},  new float[]{0.8f,  0.8f,  0.2f}));
        DEFAULT_LIBRARY.put("cadmium-red",      new PigmentData(new float[]{0.6f,  0.1f,  0.1f},  new float[]{0.2f,  0.8f,  0.8f}));
        DEFAULT_LIBRARY.put("ultramarine",      new PigmentData(new float[]{0.1f,  0.1f,  0.6f},  new float[]{0.8f,  0.8f,  0.2f}));
        DEFAULT_LIBRARY.put("burnt-sienna",     new PigmentData(new float[]{0.4f,  0.2f,  0.1f},  new float[]{0.5f,  0.7f,  0.7f}));
        DEFAULT_LIBRARY.put("lamp-black",       new PigmentData(new float[]{0.9f,  0.9f,  0.9f},  new float[]{0.1f,  0.1f,  0.1f}));
        DEFAULT_LIBRARY.put("alizarin-crimson", new PigmentData(new float[]{0.7f,  0.1f,  0.1f},  new float[]{0.2f,  0.8f,  0.8f}));
        DEFAULT_LIBRARY.put("cerulean-blue",    new PigmentData(new float[]{0.1f,  0.1f,  0.7f},  new float[]{0.8f,  0.8f,  0.2f}));
        DEFAULT_LIBRARY.put("yellow-ochre",     new PigmentData(new float[]{0.2f,  0.2f,  0.6f},  new float[]{0.7f,  0.7f,  0.3f}));
        DEFAULT_LIBRARY.put("viridian-green",   new PigmentData(new float[]{0.3f,  0.7f,  0.3f},  new float[]{0.5f,  0.5f,  0.5f}));
        DEFAULT_LIBRARY.put("zinc-white",       new PigmentData(new float[]{0.02f, 0.02f, 0.02f}, new float[]{0.95f, 0.95f, 0.95f}));
    }

    // ── 辅助：获取颜料 ─────────────────────────────────────
    private static PigmentData getPigment(Map<String, PigmentData> lib, String name) {
        PigmentData p = lib.get(name);
        if (p == null) throw new IllegalArgumentException("Unknown pigment: " + name);
        return p;
    }

    // ── RYB 空间转换（float 版本） ──────────────────────────
    private static float[] rgbToRyb(float[] rgb) {
        float r = rgb[0], g = rgb[1], b = rgb[2];
        float i = Math.min(r, Math.min(g, b));
        float r1 = r - i, g1 = g - i, b1 = b - i;
        float y = Math.min(r1, g1);
        float r2 = r1 - y, g2 = g1 - y, b2 = b1 - Math.min(b1, y);
        float n = Math.max(r2, Math.max(g2, b2));
        if (n == 0.0f) return new float[]{0.0f, 0.0f, 0.0f};
        return new float[]{r2 / n, (y + g2) / n, b2 / n};
    }

    private static float[] rybToRgb(float[] ryb) {
        float r = ryb[0], y = ryb[1], b = ryb[2];
        float i = Math.min(r, Math.min(y, b));
        float r1 = r - i, y1 = y - i, b1 = b - i;
        float g = Math.min(y1, b1);
        float y2 = y1 - g, b2 = b1 - g, r2 = r1 + y2;
        float n = Math.max(r2, Math.max(g, b2));
        if (n == 0.0f) return new float[]{0.0f, 0.0f, 0.0f};
        return new float[]{r2 / n, g / n, b2 / n};
    }

    // ── RYB 混合 ──────────────────────────────────────────
    public static float[] mixRyb(float[] c1, float[] c2, float t) {
        float[] ryb1 = rgbToRyb(c1);
        float[] ryb2 = rgbToRyb(c2);
        float[] blended = new float[3];
        for (int i = 0; i < 3; i++) {
            blended[i] = (1.0f - t) * ryb1[i] + t * ryb2[i];
        }
        return rybToRgb(blended);
    }

    // ── Kubelka-Munk 混合 ─────────────────────────────────
    public static float[] kubelkaMunkMix(String p1, String p2, float t,
                                         Map<String, PigmentData> lib) {
        Map<String, PigmentData> library = (lib != null) ? lib : DEFAULT_LIBRARY;
        PigmentData pigment1 = getPigment(library, p1);
        PigmentData pigment2 = getPigment(library, p2);

        float[] K = new float[3];
        float[] S = new float[3];
        for (int i = 0; i < 3; i++) {
            K[i] = (1.0f - t) * pigment1.k[i] + t * pigment2.k[i];
            S[i] = (1.0f - t) * pigment1.s[i] + t * pigment2.s[i];
        }

        float[] R = new float[3];
        for (int i = 0; i < 3; i++) {
            float ks = K[i] / (S[i] > 0.001f ? S[i] : 0.001f);
            float ks2 = ks * ks;
            R[i] = 1.0f + ks - (float) Math.sqrt(ks2 + 2.0f * ks);
        }
        for (int i = 0; i < 3; i++) {
            R[i] = KMath.clamp01(R[i]);
        }
        return R;
    }

    public static float[] kubelkaMunkMix(String p1, String p2, float t) {
        return kubelkaMunkMix(p1, p2, t, DEFAULT_LIBRARY);
    }

    /**
     * 多颜料混合（权重自动归一化）。
     * @param pigments 二维数组，每行 [名称, 权重]，权重为数值
     * @param lib 颜料库，null 则使用默认库
     * @return 混合后的 RGB 颜色 (float[3])
     */
    public static float[] kubelkaMunkMixMultiple(Object[][] pigments,
                                                 Map<String, PigmentData> lib) {
        Map<String, PigmentData> library = (lib != null) ? lib : DEFAULT_LIBRARY;

        float totalWeight = 0.0f;
        for (Object[] p : pigments) {
            totalWeight += ((Number) p[1]).floatValue();
        }

        float[] K = new float[]{0.0f, 0.0f, 0.0f};
        float[] S = new float[]{0.0f, 0.0f, 0.0f};

        for (Object[] p : pigments) {
            String name = (String) p[0];
            float w = ((Number) p[1]).floatValue() / (totalWeight == 0.0f ? 1.0f : totalWeight);
            PigmentData pd = getPigment(library, name);
            for (int i = 0; i < 3; i++) {
                K[i] += w * pd.k[i];
                S[i] += w * pd.s[i];
            }
        }

        float[] R = new float[3];
        for (int i = 0; i < 3; i++) {
            float ks = K[i] / (S[i] > 0.001f ? S[i] : 0.001f);
            float ks2 = ks * ks;
            R[i] = 1.0f + ks - (float) Math.sqrt(ks2 + 2.0f * ks);
        }
        for (int i = 0; i < 3; i++) {
            R[i] = KMath.clamp01(R[i]);
        }
        return R;
    }

    public static float[] kubelkaMunkMixMultiple(Object[][] pigments) {
        return kubelkaMunkMixMultiple(pigments, DEFAULT_LIBRARY);
    }

    // ── Saunderson 修正 ────────────────────────────────────
    public static float[] saundersonCorrect(float[] r, float K1, float K2) {
        float[] out = new float[3];
        for (int i = 0; i < 3; i++) {
            float ri = KMath.clamp01(r[i]);
            out[i] = K1 + ((1.0f - K1) * (1.0f - K2) * ri) / (1.0f - K2 * ri);
        }
        return out;
    }

    public static float[] saundersonCorrect(float[] r) {
        return saundersonCorrect(r, 0.04f, 0.4f);
    }

    // ── 通用混合调度 ─────────────────────────────────────
    /**
     * 颜料混合主函数（返回 float[] 或异常）。
     * @param c1    模式依赖：RYB 模式为 float[] 颜色，Kubelka-Munk 模式为颜料名称字符串
     * @param c2    同 c1；多颜料时可为 null
     * @param t     混合比例（双混合时有效）
     * @param mode  模式："ryb", "kubelka-munk", "kubelka-munk-multiple"
     * @param lib   颜料库（仅 Kubelka-Munk 模式有效）
     * @return 混合后的 RGB 颜色 float[3]
     */
    public static float[] mix(Object c1, Object c2, float t, String mode, Map<String, PigmentData> lib) {
        Map<String, PigmentData> library = (lib != null) ? lib : DEFAULT_LIBRARY;
        switch (mode) {
            case "ryb":
                return mixRyb((float[]) c1, (float[]) c2, t);
            case "kubelka-munk":
                return kubelkaMunkMix((String) c1, (String) c2, t, library);
            case "kubelka-munk-multiple":
                return kubelkaMunkMixMultiple((Object[][]) c1, library);
            default:
                throw new IllegalArgumentException("Unknown pigment mix mode: " + mode);
        }
    }
}