package top.kzre.colorutils;

/**
 * 颜色距离与对比度计算。
 * 包括 CIE76、CIE94、CIEDE2000 色差以及 WCAG 相对亮度和对比度。
 */
public final class Distance {

    private Distance() {
        // 工具类，禁止实例化
    }

    // ── 常量 ────────────────────────────────────────────────
    private static final double KL = 1.0;
    private static final double KC = 1.0;
    private static final double KH = 1.0;
    private static final double K1 = 0.045;
    private static final double K2 = 0.015;

    // ── ΔE76 ────────────────────────────────────────────────
    /**
     * CIE76 色差：两个 CIELAB 颜色之间的欧几里得距离。
     * @param lab1 第一个 Lab 颜色 [L, a, b]
     * @param lab2 第二个 Lab 颜色 [L, a, b]
     * @return ΔE76 值
     */
    public static double deltaE76(double[] lab1, double[] lab2) {
        double dL = lab1[0] - lab2[0];
        double da = lab1[1] - lab2[1];
        double db = lab1[2] - lab2[2];
        return Math.sqrt(dL * dL + da * da + db * db);
    }

    // ── ΔE94 ────────────────────────────────────────────────
    /**
     * CIE94 色差：加权距离，常用于纺织品。
     * @param lab1 第一个 Lab 颜色
     * @param lab2 第二个 Lab 颜色
     * @return ΔE94 值
     */
    public static double deltaE94(double[] lab1, double[] lab2) {
        double L1 = lab1[0], a1 = lab1[1], b1 = lab1[2];
        double L2 = lab2[0], a2 = lab2[1], b2 = lab2[2];

        double dL = L1 - L2;
        double C1 = Math.sqrt(a1 * a1 + b1 * b1);
        double C2 = Math.sqrt(a2 * a2 + b2 * b2);
        double dC = C1 - C2;

        double da = a1 - a2;
        double db = b1 - b2;
        double dH2 = da * da + db * db - dC * dC;
        double dH = (dH2 >= 0.0) ? Math.sqrt(dH2) : 0.0;

        double SL = 1.0;
        double SC = 1.0 + K1 * C1;
        double SH = 1.0 + K2 * C1;

        double dLSl = dL / (KL * SL);
        double dCSc = dC / (KC * SC);
        double dHSh = dH / (KH * SH);

        return Math.sqrt(dLSl * dLSl + dCSc * dCSc + dHSh * dHSh);
    }

    // ── ΔE2000 ──────────────────────────────────────────────
    /**
     * CIEDE2000 色差：目前最准确的感知色差公式。
     * @param lab1 第一个 Lab 颜色
     * @param lab2 第二个 Lab 颜色
     * @return ΔE2000 值
     */
    public static double deltaE2000(double[] lab1, double[] lab2) {
        double L1 = lab1[0], a1 = lab1[1], b1 = lab1[2];
        double L2 = lab2[0], a2 = lab2[1], b2 = lab2[2];

        // 1. 计算 C1, C2
        double C1 = Math.sqrt(a1 * a1 + b1 * b1);
        double C2 = Math.sqrt(a2 * a2 + b2 * b2);
        double C_ = (C1 + C2) / 2.0;

        // 2. 计算 G
        double C_7 = Math.pow(C_, 7);
        double G = 0.5 * (1.0 - Math.sqrt(C_7 / (C_7 + Math.pow(25, 7))));

        // 3. 调整 a'
        double a1Prime = a1 * (1.0 + G);
        double a2Prime = a2 * (1.0 + G);

        // 4. 重新计算 C', h'
        double C1Prime = Math.sqrt(a1Prime * a1Prime + b1 * b1);
        double C2Prime = Math.sqrt(a2Prime * a2Prime + b2 * b2);
        double CPrime_ = (C1Prime + C2Prime) / 2.0;

        double h1Prime = (a1Prime == 0 && b1 == 0) ? 0.0
                : Math.toDegrees(Math.atan2(b1, a1Prime));
        if (h1Prime < 0) h1Prime += 360.0;
        double h2Prime = (a2Prime == 0 && b2 == 0) ? 0.0
                : Math.toDegrees(Math.atan2(b2, a2Prime));
        if (h2Prime < 0) h2Prime += 360.0;

        // 5. 计算 ΔL', ΔC', Δh'
        double dLPrime = L2 - L1;
        double dCPrime = C2Prime - C1Prime;

        double dhPrime;
        if (C1Prime == 0.0 || C2Prime == 0.0) {
            dhPrime = 0.0;
        } else {
            double diff = h2Prime - h1Prime;
            if (Math.abs(diff) <= 180.0) {
                dhPrime = diff;
            } else if (diff > 180.0) {
                dhPrime = diff - 360.0;
            } else {
                dhPrime = diff + 360.0;
            }
        }
        double dHPrime = 2.0 * Math.sqrt(C1Prime * C2Prime)
                * Math.sin(Math.toRadians(dhPrime / 2.0));

        // 6. 计算权重 SL, SC, SH
        double LPrime_ = (L1 + L2) / 2.0;
        double hPrime_;
        if (C1Prime == 0.0 || C2Prime == 0.0) {
            hPrime_ = h1Prime + h2Prime;
        } else {
            double diff = Math.abs(h1Prime - h2Prime);
            if (diff <= 180.0) {
                hPrime_ = (h1Prime + h2Prime) / 2.0;
            } else if (h1Prime + h2Prime < 360.0) {
                hPrime_ = (h1Prime + h2Prime + 360.0) / 2.0;
            } else {
                hPrime_ = (h1Prime + h2Prime - 360.0) / 2.0;
            }
        }

        double T = 1.0
                - 0.17 * Math.cos(Math.toRadians(hPrime_ - 30.0))
                + 0.24 * Math.cos(Math.toRadians(2.0 * hPrime_))
                + 0.32 * Math.cos(Math.toRadians(3.0 * hPrime_ + 6.0))
                - 0.20 * Math.cos(Math.toRadians(4.0 * hPrime_ - 63.0));

        double deltaTheta = 30.0 * Math.exp(-Math.pow((hPrime_ - 275.0) / 25.0, 2));
        double RC = 2.0 * Math.sqrt(Math.pow(CPrime_, 7) / (Math.pow(CPrime_, 7) + Math.pow(25, 7)));
        double RT = -RC * Math.sin(Math.toRadians(2.0 * deltaTheta));

        double SL = 1.0 + (0.015 * Math.pow(LPrime_ - 50.0, 2))
                / Math.sqrt(20.0 + Math.pow(LPrime_ - 50.0, 2));
        double SC = 1.0 + 0.045 * CPrime_;
        double SH = 1.0 + 0.015 * CPrime_ * T;

        // 7. 计算最终 ΔE2000
        double dLKlSl = dLPrime / (KL * SL);
        double dCKcSc = dCPrime / (KC * SC);
        double dHKhSh = dHPrime / (KH * SH);

        return Math.sqrt(dLKlSl * dLKlSl + dCKcSc * dCKcSc + dHKhSh * dHKhSh
                + RT * dCKcSc * dHKhSh);
    }

    // ── WCAG 相对亮度 ─────────────────────────────────────
    /**
     * 计算 sRGB 颜色的相对亮度 (WCAG 2.1)。
     * @param rgb sRGB 颜色 [r, g, b]，各分量 0..1
     * @return 相对亮度
     */
    public static double relativeLuminance(double[] rgb) {
        double r = linearize(rgb[0]);
        double g = linearize(rgb[1]);
        double b = linearize(rgb[2]);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double component) {
        if (component <= 0.03928) {
            return component / 12.92;
        } else {
            return Math.pow((component + 0.055) / 1.055, 2.4);
        }
    }

    /**
     * 计算两个 sRGB 颜色之间的 WCAG 对比度。
     * @param rgb1 第一个颜色 [r, g, b]，各分量 0..1
     * @param rgb2 第二个颜色 [r, g, b]
     * @return 对比度值（通常 >= 1）
     */
    public static double contrastRatio(double[] rgb1, double[] rgb2) {
        double l1 = relativeLuminance(rgb1);
        double l2 = relativeLuminance(rgb2);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }
}