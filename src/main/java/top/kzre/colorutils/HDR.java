package top.kzre.colorutils;

/**
 * HDR 传输函数：PQ (ST 2084)、HLG (BT.2100) 以及 Reinhard/ACES 色调映射。
 * 精度保持 double，内部自行实现 clamp01。
 */
public final class HDR {

    private HDR() {
        // 工具类，禁止实例化
    }

    // ── PQ 常量 ────────────────────────────────────────────
    private static final double PQ_M1 = 0.1593017578125;
    private static final double PQ_M2 = 78.84375;
    private static final double PQ_C1 = 0.8359375;
    private static final double PQ_C2 = 18.8515625;
    private static final double PQ_C3 = 18.6875;

    // ── HLG 常量 ────────────────────────────────────────────
    private static final double HLG_A = 0.17883277;
    private static final double HLG_B = 0.28466892;
    private static final double HLG_C = 0.55991073;

    // ── 内联 clamp01 (double) ────────────────────────────────
    private static double clamp01(double x) {
        if (x < 0.0) return 0.0;
        if (x > 1.0) return 1.0;
        return x;
    }

    // ── PQ ────────────────────────────────────────────────────
    public static double linearToPq(double y) {
        double Y = Math.max(0.0, y);
        double yPow = Math.pow(Y, PQ_M1);
        double numerator = PQ_C1 + PQ_C2 * yPow;
        double denominator = 1.0 + PQ_C3 * yPow;
        return Math.pow(numerator / denominator, PQ_M2);
    }

    public static double pqToLinear(double n) {
        double N = Math.max(0.0, n);
        double nPow = Math.pow(N, 1.0 / PQ_M2);
        double numerator = Math.max(0.0, nPow - PQ_C1);
        double denominator = Math.max(1e-10, PQ_C2 - PQ_C3 * nPow);
        return Math.pow(numerator / denominator, 1.0 / PQ_M1);
    }

    // ── HLG ────────────────────────────────────────────────────
    public static double linearToHlg(double l) {
        double L = Math.max(0.0, l);
        if (L <= 1.0 / 12.0) {
            return Math.sqrt(3.0 * L);
        } else {
            return HLG_A * Math.log(12.0 * L - HLG_B) + HLG_C;
        }
    }

    public static double hlgToLinear(double v) {
        double V = Math.max(0.0, v);
        if (V <= 0.5) {
            return (V * V) / 3.0;
        } else {
            return (Math.exp((V - HLG_C) / HLG_A) + HLG_B) / 12.0;
        }
    }

    // ── 色调映射 ───────────────────────────────────────────────
    public static double[] reinhard(double[] rgb) {
        double[] result = new double[3];
        for (int i = 0; i < 3; i++) {
            result[i] = rgb[i] / (1.0 + rgb[i]);
        }
        return result;
    }

    public static double[] aces(double[] rgb) {
        double[] result = new double[3];
        for (int i = 0; i < 3; i++) {
            double x = Math.max(0.0, rgb[i]);
            double numerator = x * (2.51 * x + 0.03);
            double denominator = x * (2.43 * x + 0.59) + 0.14;
            result[i] = clamp01(numerator / denominator);   // 使用内联的 clamp01
        }
        return result;
    }
}