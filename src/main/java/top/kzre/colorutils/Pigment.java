package top.kzre.colorutils;



import java.util.HashMap;
import java.util.Map;

/**
 * 颜料混合模拟（基于 RYB 减色模型与 Kubelka-Munk 理论）。
 * 所有方法均为静态，可指定自定义颜料库或使用默认库。
 */
public final class Pigment {

    private Pigment() {}

    // ── 颜料库数据结构 ─────────────────────────────────────
    public static class PigmentData {
        public final double[] k; // 吸收系数 [r,g,b]
        public final double[] s; // 散射系数 [r,g,b]

        public PigmentData(double[] k, double[] s) {
            this.k = k;
            this.s = s;
        }
    }

    // ── 默认颜料库 ─────────────────────────────────────────
    public static final Map<String, PigmentData> DEFAULT_LIBRARY = new HashMap<>();

    static {
        DEFAULT_LIBRARY.put("titanium-white",   new PigmentData(new double[]{0.01, 0.01, 0.01}, new double[]{0.98, 0.98, 0.98}));
        DEFAULT_LIBRARY.put("cadmium-yellow",   new PigmentData(new double[]{0.05, 0.05, 0.6},  new double[]{0.8,  0.8,  0.2}));
        DEFAULT_LIBRARY.put("cadmium-red",      new PigmentData(new double[]{0.6,  0.1,  0.1},  new double[]{0.2,  0.8,  0.8}));
        DEFAULT_LIBRARY.put("ultramarine",      new PigmentData(new double[]{0.1,  0.1,  0.6},  new double[]{0.8,  0.8,  0.2}));
        DEFAULT_LIBRARY.put("burnt-sienna",     new PigmentData(new double[]{0.4,  0.2,  0.1},  new double[]{0.5,  0.7,  0.7}));
        DEFAULT_LIBRARY.put("lamp-black",       new PigmentData(new double[]{0.9,  0.9,  0.9},  new double[]{0.1,  0.1,  0.1}));
        DEFAULT_LIBRARY.put("alizarin-crimson", new PigmentData(new double[]{0.7,  0.1,  0.1},  new double[]{0.2,  0.8,  0.8}));
        DEFAULT_LIBRARY.put("cerulean-blue",    new PigmentData(new double[]{0.1,  0.1,  0.7},  new double[]{0.8,  0.8,  0.2}));
        DEFAULT_LIBRARY.put("yellow-ochre",     new PigmentData(new double[]{0.2,  0.2,  0.6},  new double[]{0.7,  0.7,  0.3}));
        DEFAULT_LIBRARY.put("viridian-green",   new PigmentData(new double[]{0.3,  0.7,  0.3},  new double[]{0.5,  0.5,  0.5}));
        DEFAULT_LIBRARY.put("zinc-white",       new PigmentData(new double[]{0.02, 0.02, 0.02}, new double[]{0.95, 0.95, 0.95}));
    }

    // ── 辅助：获取颜料 ─────────────────────────────────────
    private static PigmentData getPigment(Map<String, PigmentData> lib, String name) {
        PigmentData p = lib.get(name);
        if (p == null) throw new IllegalArgumentException("Unknown pigment: " + name);
        return p;
    }

    // ── RYB 空间转换 ──────────────────────────────────────

    private static double[] rgbToRyb(double[] rgb) {
        double r = rgb[0], g = rgb[1], b = rgb[2];
        double i = Math.min(r, Math.min(g, b));
        double r1 = r - i, g1 = g - i, b1 = b - i;
        double y = Math.min(r1, g1);
        double r2 = r1 - y, g2 = g1 - y, b2 = b1 - Math.min(b1, y);
        double n = Math.max(r2, Math.max(g2, b2));
        if (n == 0.0) return new double[]{0.0, 0.0, 0.0};
        return new double[]{r2 / n, (y + g2) / n, b2 / n};
    }

    private static double[] rybToRgb(double[] ryb) {
        double r = ryb[0], y = ryb[1], b = ryb[2];
        double i = Math.min(r, Math.min(y, b));
        double r1 = r - i, y1 = y - i, b1 = b - i;
        double g = Math.min(y1, b1);
        double y2 = y1 - g, b2 = b1 - g, r2 = r1 + y2;
        double n = Math.max(r2, Math.max(g, b2));
        if (n == 0.0) return new double[]{0.0, 0.0, 0.0};
        return new double[]{r2 / n, g / n, b2 / n};
    }

    // ── RYB 混合 ──────────────────────────────────────────

    /**
     * 在 RYB 空间混合两种 RGB 颜色。
     * @param c1 颜色1 [r,g,b] 0..1
     * @param c2 颜色2 [r,g,b] 0..1
     * @param t  混合比例 0=纯c1, 1=纯c2
     * @return 混合结果 [r,g,b]
     */
    public static double[] mixRyb(double[] c1, double[] c2, double t) {
        double[] ryb1 = rgbToRyb(c1);
        double[] ryb2 = rgbToRyb(c2);
        double[] blended = new double[3];
        for (int i = 0; i < 3; i++) {
            blended[i] = (1 - t) * ryb1[i] + t * ryb2[i];
        }
        return rybToRgb(blended);
    }

    // ── Kubelka-Munk 混合 ─────────────────────────────────

    /**
     * 双颜料 Kubelka-Munk 混合。
     * @param p1 颜料1 名称
     * @param p2 颜料2 名称
     * @param t  混合比例（0=全部 p1, 1=全部 p2）
     * @param lib 颜料库，null 则使用默认库
     * @return 混合后的 RGB 颜色 [r,g,b]
     */
    public static double[] kubelkaMunkMix(String p1, String p2, double t,
                                          Map<String, PigmentData> lib) {
        Map<String, PigmentData> library = (lib != null) ? lib : DEFAULT_LIBRARY;
        PigmentData pigment1 = getPigment(library, p1);
        PigmentData pigment2 = getPigment(library, p2);

        double[] K = new double[3];
        double[] S = new double[3];
        for (int i = 0; i < 3; i++) {
            K[i] = (1 - t) * pigment1.k[i] + t * pigment2.k[i];
            S[i] = (1 - t) * pigment1.s[i] + t * pigment2.s[i];
        }

        double[] R = new double[3];
        for (int i = 0; i < 3; i++) {
            double ks = K[i] / Math.max(S[i], 0.001);
            double ks2 = ks * ks;
            R[i] = 1 + ks - Math.sqrt(ks2 + 2 * ks);
        }
        for (int i = 0; i < 3; i++) {
            R[i] = MathUtils.clamp01(R[i]);
        }
        return R;
    }

    /**
     * 双颜料混合（使用默认颜料库）。
     */
    public static double[] kubelkaMunkMix(String p1, String p2, double t) {
        return kubelkaMunkMix(p1, p2, t, DEFAULT_LIBRARY);
    }

    /**
     * 多颜料混合（权重自动归一化）。
     * @param pigments 二维数组，每行 [名称, 权重]，例如 {{"cadmium-yellow", 1.0}, {"ultramarine", 2.0}}
     * @param lib 颜料库，null 则使用默认库
     * @return 混合后的 RGB 颜色
     */
    public static double[] kubelkaMunkMixMultiple(Object[][] pigments,
                                                  Map<String, PigmentData> lib) {
        Map<String, PigmentData> library = (lib != null) ? lib : DEFAULT_LIBRARY;

        // 计算总权重
        double totalWeight = 0.0;
        for (Object[] p : pigments) {
            totalWeight += ((Number) p[1]).doubleValue();
        }

        double[] K = new double[]{0, 0, 0};
        double[] S = new double[]{0, 0, 0};

        for (Object[] p : pigments) {
            String name = (String) p[0];
            double w = ((Number) p[1]).doubleValue() / (totalWeight == 0 ? 1 : totalWeight);
            PigmentData pd = getPigment(library, name);
            for (int i = 0; i < 3; i++) {
                K[i] += w * pd.k[i];
                S[i] += w * pd.s[i];
            }
        }

        double[] R = new double[3];
        for (int i = 0; i < 3; i++) {
            double ks = K[i] / Math.max(S[i], 0.001);
            double ks2 = ks * ks;
            R[i] = 1 + ks - Math.sqrt(ks2 + 2 * ks);
        }
        for (int i = 0; i < 3; i++) {
            R[i] = MathUtils.clamp01(R[i]);
        }
        return R;
    }

    /**
     * 多颜料混合（使用默认颜料库）。
     */
    public static double[] kubelkaMunkMixMultiple(Object[][] pigments) {
        return kubelkaMunkMixMultiple(pigments, DEFAULT_LIBRARY);
    }

    // ── Saunderson 修正 ────────────────────────────────────

    /**
     * Saunderson 表面反射修正。
     * @param r 原始 RGB 分量 0..1
     * @param K1 内部反射系数（典型值 0.04）
     * @param K2 外部反射系数（典型值 0.4）
     * @return 修正后的分量
     */
    public static double[] saundersonCorrect(double[] r, double K1, double K2) {
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            double ri = MathUtils.clamp01(r[i]);
            out[i] = K1 + ((1 - K1) * (1 - K2) * ri) / (1 - K2 * ri);
        }
        return out;
    }

    /** 使用默认 K1=0.04, K2=0.4 的修正 */
    public static double[] saundersonCorrect(double[] r) {
        return saundersonCorrect(r, 0.04, 0.4);
    }

    // ── 通用混合调度 ─────────────────────────────────────

    /**
     * 颜料混合主函数。
     * @param c1    模式依赖：RYB 模式下为 RGB 颜色数组；Kubelka-Munk 模式下为颜料名称字符串
     * @param c2    同 c1（双颜料/颜色混合时使用）；多颜料混合时可为 null
     * @param t     混合比例（双混合时有效）
     * @param mode  模式： "ryb", "kubelka-munk", "kubelka-munk-multiple"
     * @param lib   颜料库，仅 Kubelka-Munk 模式有效，null 使用默认库
     * @return 混合后的 RGB 颜色 [r,g,b]
     */
    public static Object mix(Object c1, Object c2, double t, String mode, Map<String, PigmentData> lib) {
        Map<String, PigmentData> library = (lib != null) ? lib : DEFAULT_LIBRARY;
        switch (mode) {
            case "ryb":
                return mixRyb((double[]) c1, (double[]) c2, t);
            case "kubelka-munk":
                return kubelkaMunkMix((String) c1, (String) c2, t, library);
            case "kubelka-munk-multiple":
                return kubelkaMunkMixMultiple((Object[][]) c1, library);
            default:
                throw new IllegalArgumentException("Unknown pigment mix mode: " + mode);
        }
    }
}