package top.kzre.colorutils;

/**
 * 颜色距离与对比度计算（float 精度）。
 * 包括 CIE76、CIE94、CIEDE2000 色差以及 WCAG 相对亮度和对比度。
 */
public final class Distance {

    private Distance() {
        // 工具类，禁止实例化
    }

    // ── 常量 ────────────────────────────────────────────────
    private static final float KL = 1.0f;
    private static final float KC = 1.0f;
    private static final float KH = 1.0f;
    private static final float K1 = 0.045f;
    private static final float K2 = 0.015f;

    // ── ΔE76 ────────────────────────────────────────────────
    public static float deltaE76(float[] lab1, float[] lab2) {
        float dL = lab1[0] - lab2[0];
        float da = lab1[1] - lab2[1];
        float db = lab1[2] - lab2[2];
        return (float) Math.sqrt(dL * dL + da * da + db * db);
    }

    // ── ΔE94 ────────────────────────────────────────────────
    public static float deltaE94(float[] lab1, float[] lab2) {
        float L1 = lab1[0], a1 = lab1[1], b1 = lab1[2];
        float L2 = lab2[0], a2 = lab2[1], b2 = lab2[2];

        float dL = L1 - L2;
        float C1 = (float) Math.sqrt(a1 * a1 + b1 * b1);
        float C2 = (float) Math.sqrt(a2 * a2 + b2 * b2);
        float dC = C1 - C2;

        float da = a1 - a2;
        float db = b1 - b2;
        float dH2 = da * da + db * db - dC * dC;
        float dH = (dH2 >= 0.0f) ? (float) Math.sqrt(dH2) : 0.0f;

        float SL = 1.0f;
        float SC = 1.0f + K1 * C1;
        float SH = 1.0f + K2 * C1;

        float dLSl = dL / (KL * SL);
        float dCSc = dC / (KC * SC);
        float dHSh = dH / (KH * SH);

        return (float) Math.sqrt(dLSl * dLSl + dCSc * dCSc + dHSh * dHSh);
    }

    // ── ΔE2000 ──────────────────────────────────────────────
    public static float deltaE2000(float[] lab1, float[] lab2) {
        float L1 = lab1[0], a1 = lab1[1], b1 = lab1[2];
        float L2 = lab2[0], a2 = lab2[1], b2 = lab2[2];

        // 1. C1, C2
        float C1 = (float) Math.sqrt(a1 * a1 + b1 * b1);
        float C2 = (float) Math.sqrt(a2 * a2 + b2 * b2);
        float C_ = (C1 + C2) / 2.0f;

        // 2. G
        float C_7 = (float) Math.pow(C_, 7);
        float G = 0.5f * (1.0f - (float) Math.sqrt(C_7 / (C_7 + (float) Math.pow(25, 7))));

        // 3. a'
        float a1Prime = a1 * (1.0f + G);
        float a2Prime = a2 * (1.0f + G);

        // 4. C', h'
        float C1Prime = (float) Math.sqrt(a1Prime * a1Prime + b1 * b1);
        float C2Prime = (float) Math.sqrt(a2Prime * a2Prime + b2 * b2);
        float CPrime_ = (C1Prime + C2Prime) / 2.0f;

        float h1Prime;
        if (a1Prime == 0.0f && b1 == 0.0f) {
            h1Prime = 0.0f;
        } else {
            h1Prime = (float) Math.toDegrees(Math.atan2(b1, a1Prime));
            if (h1Prime < 0.0f) h1Prime += 360.0f;
        }

        float h2Prime;
        if (a2Prime == 0.0f && b2 == 0.0f) {
            h2Prime = 0.0f;
        } else {
            h2Prime = (float) Math.toDegrees(Math.atan2(b2, a2Prime));
            if (h2Prime < 0.0f) h2Prime += 360.0f;
        }

        // 5. ΔL', ΔC', Δh'
        float dLPrime = L2 - L1;
        float dCPrime = C2Prime - C1Prime;

        float dhPrime;
        if (C1Prime == 0.0f || C2Prime == 0.0f) {
            dhPrime = 0.0f;
        } else {
            float diff = h2Prime - h1Prime;
            if (Math.abs(diff) <= 180.0f) {
                dhPrime = diff;
            } else if (diff > 180.0f) {
                dhPrime = diff - 360.0f;
            } else {
                dhPrime = diff + 360.0f;
            }
        }
        float dHPrime = 2.0f * (float) Math.sqrt(C1Prime * C2Prime)
                * (float) Math.sin(Math.toRadians(dhPrime / 2.0f));

        // 6. SL, SC, SH
        float LPrime_ = (L1 + L2) / 2.0f;
        float hPrime_;
        if (C1Prime == 0.0f || C2Prime == 0.0f) {
            hPrime_ = h1Prime + h2Prime;
        } else {
            float diff = Math.abs(h1Prime - h2Prime);
            if (diff <= 180.0f) {
                hPrime_ = (h1Prime + h2Prime) / 2.0f;
            } else if (h1Prime + h2Prime < 360.0f) {
                hPrime_ = (h1Prime + h2Prime + 360.0f) / 2.0f;
            } else {
                hPrime_ = (h1Prime + h2Prime - 360.0f) / 2.0f;
            }
        }

        float T = 1.0f
                - 0.17f * (float) Math.cos(Math.toRadians(hPrime_ - 30.0f))
                + 0.24f * (float) Math.cos(Math.toRadians(2.0f * hPrime_))
                + 0.32f * (float) Math.cos(Math.toRadians(3.0f * hPrime_ + 6.0f))
                - 0.20f * (float) Math.cos(Math.toRadians(4.0f * hPrime_ - 63.0f));

        float deltaTheta = 30.0f * (float) Math.exp(-Math.pow((hPrime_ - 275.0f) / 25.0f, 2));
        float RC = 2.0f * (float) Math.sqrt((float) Math.pow(CPrime_, 7) / ((float) Math.pow(CPrime_, 7) + (float) Math.pow(25, 7)));
        float RT = -RC * (float) Math.sin(Math.toRadians(2.0f * deltaTheta));

        float SL = 1.0f + (0.015f * (float) Math.pow(LPrime_ - 50.0f, 2))
                / (float) Math.sqrt(20.0f + (float) Math.pow(LPrime_ - 50.0f, 2));
        float SC = 1.0f + 0.045f * CPrime_;
        float SH = 1.0f + 0.015f * CPrime_ * T;

        // 7. ΔE2000
        float dLKlSl = dLPrime / (KL * SL);
        float dCKcSc = dCPrime / (KC * SC);
        float dHKhSh = dHPrime / (KH * SH);

        return (float) Math.sqrt(dLKlSl * dLKlSl + dCKcSc * dCKcSc + dHKhSh * dHKhSh
                + RT * dCKcSc * dHKhSh);
    }

    // ── WCAG 相对亮度 ─────────────────────────────────────
    public static float relativeLuminance(float[] rgb) {
        float r = linearize(rgb[0]);
        float g = linearize(rgb[1]);
        float b = linearize(rgb[2]);
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }

    private static float linearize(float component) {
        if (component <= 0.03928f) {
            return component / 12.92f;
        } else {
            return (float) Math.pow((component + 0.055f) / 1.055f, 2.4);
        }
    }

    /**
     * 计算两个 sRGB 颜色之间的 WCAG 对比度（float 版本）。
     */
    public static float contrastRatio(float[] rgb1, float[] rgb2) {
        float l1 = relativeLuminance(rgb1);
        float l2 = relativeLuminance(rgb2);
        float lighter = (l1 > l2) ? l1 : l2;
        float darker = (l1 < l2) ? l1 : l2;
        return (lighter + 0.05f) / (darker + 0.05f);
    }
}