package top.kzre.colorutils;



/**
 * HDR 传输函数：PQ (ST 2084)、HLG (BT.2100) 以及 Reinhard/ACES 色调映射。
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

    // ── PQ ────────────────────────────────────────────────────

    /**
     * 将线性场景光 Y (0..1 可超出) 转换为 PQ 编码值 (0..1)。
     */
    public static double linearToPq(double y) {
        double Y = Math.max(0.0, y);
        double yPow = Math.pow(Y, PQ_M1);
        double numerator = PQ_C1 + PQ_C2 * yPow;
        double denominator = 1.0 + PQ_C3 * yPow;
        return Math.pow(numerator / denominator, PQ_M2);
    }

    /**
     * 将 PQ 编码值 N (0..1) 解码为线性场景光 Y。
     */
    public static double pqToLinear(double n) {
        double N = Math.max(0.0, n);
        double nPow = Math.pow(N, 1.0 / PQ_M2);
        double numerator = Math.max(0.0, nPow - PQ_C1);
        double denominator = Math.max(1e-10, PQ_C2 - PQ_C3 * nPow);
        return Math.pow(numerator / denominator, 1.0 / PQ_M1);
    }

    // ── HLG ────────────────────────────────────────────────────

    /**
     * 将线性场景光 L (0..1) 转换为 HLG 编码值 V。
     */
    public static double linearToHlg(double l) {
        double L = Math.max(0.0, l);
        if (L <= 1.0 / 12.0) {
            return Math.sqrt(3.0 * L);
        } else {
            return HLG_A * Math.log(12.0 * L - HLG_B) + HLG_C;
        }
    }

    /**
     * 将 HLG 编码值 V (0..1) 解码为线性场景光 L。
     */
    public static double hlgToLinear(double v) {
        double V = Math.max(0.0, v);
        if (V <= 0.5) {
            return (V * V) / 3.0;
        } else {
            return (Math.exp((V - HLG_C) / HLG_A) + HLG_B) / 12.0;
        }
    }

    // ── 色调映射 ───────────────────────────────────────────────

    /**
     * Reinhard 色调映射：HDR -> SDR。
     */
    public static double[] reinhard(double[] rgb) {
        double[] result = new double[3];
        for (int i = 0; i < 3; i++) {
            result[i] = rgb[i] / (1.0 + rgb[i]);
        }
        return result;
    }

    /**
     * ACES 电影色调映射（近似拟合公式）。
     */
    public static double[] aces(double[] rgb) {
        double[] result = new double[3];
        for (int i = 0; i < 3; i++) {
            double x = Math.max(0.0, rgb[i]);
            double numerator = x * (2.51 * x + 0.03);
            double denominator = x * (2.43 * x + 0.59) + 0.14;
            result[i] = MathUtils.clamp01(numerator / denominator);
        }
        return result;
    }
}