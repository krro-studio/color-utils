package top.kzre.colorutils;

/**
 * 数学工具类，提供颜色处理所需的标量、向量和矩阵运算。
 * 所有方法均为静态，类不可实例化。
 */
public final class MathUtils {

    private MathUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ── 数值范围与插值 ──────────────────────────────────────

    /**
     * 将 x 限制在 [lo, hi] 区间内。
     */
    public static double clamp(double lo, double hi, double x) {
        return Math.max(lo, Math.min(hi, x));
    }

    /**
     * 将 x 限制在 [0.0, 1.0] 内。
     */
    public static double clamp01(double x) {
        return clamp(0.0, 1.0, x);
    }

    /**
     * 标量线性插值：返回 a + t * (b - a)。
     */
    public static double lerp(double a, double b, double t) {
        return a + t * (b - a);
    }

    /**
     * 向量线性插值，对两个同维向量逐元素应用 lerp。
     * 两个向量长度必须相同。
     */
    public static double[] lerpVec(double[] v1, double[] v2, double t) {
        if (v1.length != v2.length) {
            throw new IllegalArgumentException("Vectors must have the same length");
        }
        double[] result = new double[v1.length];
        for (int i = 0; i < v1.length; i++) {
            result[i] = lerp(v1[i], v2[i], t);
        }
        return result;
    }

    // ── 角度换算 ────────────────────────────────────────────

    /**
     * 角度转弧度。
     */
    public static double degToRad(double degrees) {
        return degrees * (Math.PI / 180.0);
    }

    /**
     * 弧度转角度。
     */
    public static double radToDeg(double radians) {
        return radians * (180.0 / Math.PI);
    }

    // ── 特殊函数 ────────────────────────────────────────────

    /**
     * 标准 Logistic 函数，将任意实数映射到 (0,1)。
     */
    public static double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    /**
     * 安全的立方根，正确处理负数。
     */
    public static double cubicRoot(double t) {
        if (t < 0.0) {
            return -Math.cbrt(-t);
        } else {
            return Math.cbrt(t);
        }
    }

    // ── 3×3 矩阵运算 ────────────────────────────────────────

    /**
     * 3×3 矩阵 m 乘 3 元素列向量 v，返回 3 元素向量。
     * m 表示为包含三个行向量的二维数组 [3][3]。
     */
    public static double[] matrixMultiply(double[][] m, double[] v) {
        if (m.length != 3 || m[0].length != 3 || v.length != 3) {
            throw new IllegalArgumentException("Matrix must be 3x3, vector length 3");
        }
        double[] result = new double[3];
        for (int i = 0; i < 3; i++) {
            result[i] = m[i][0] * v[0] + m[i][1] * v[1] + m[i][2] * v[2];
        }
        return result;
    }

    /**
     * 计算 3×3 矩阵的逆矩阵。
     * 输入为 double[3][3]，返回同样结构的逆矩阵。
     * 若矩阵奇异（行列式为 0）则抛出 IllegalArgumentException。
     */
    public static double[][] invertMatrix(double[][] m) {
        if (m.length != 3 || m[0].length != 3) {
            throw new IllegalArgumentException("Matrix must be 3x3");
        }
        double a = m[0][0], b = m[0][1], c = m[0][2];
        double d = m[1][0], e = m[1][1], f = m[1][2];
        double g = m[2][0], h = m[2][1], i = m[2][2];

        double det = a * (e * i - f * h)
                - b * (d * i - f * g)
                + c * (d * h - e * g);

        if (Math.abs(det) < 1e-15) {
            throw new IllegalArgumentException("Matrix is singular, cannot invert.");
        }

        double invDet = 1.0 / det;
        double[][] inv = new double[3][3];

        inv[0][0] = (e * i - f * h) * invDet;
        inv[0][1] = (c * h - b * i) * invDet;
        inv[0][2] = (b * f - c * e) * invDet;

        inv[1][0] = (f * g - d * i) * invDet;
        inv[1][1] = (a * i - c * g) * invDet;
        inv[1][2] = (c * d - a * f) * invDet;

        inv[2][0] = (d * h - e * g) * invDet;
        inv[2][1] = (b * g - a * h) * invDet;
        inv[2][2] = (a * e - b * d) * invDet;

        return inv;
    }
}