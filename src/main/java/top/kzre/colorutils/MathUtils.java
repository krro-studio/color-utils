package top.kzre.colorutils;

/**
 * 数学工具类，提供颜色处理所需的标量、向量和矩阵运算。
 * 精度 float，所有方法均为静态，类不可实例化。
 */
public final class MathUtils {

    private MathUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ── 数值范围与插值 ──────────────────────────────────────

    public static float clamp(float lo, float hi, float x) {
        return Math.max(lo, Math.min(hi, x));
    }

    public static float clamp01(float x) {
        return clamp(0.0f, 1.0f, x);
    }

    public static float lerp(float a, float b, float t) {
        return a + t * (b - a);
    }

    public static float[] lerpVec(float[] v1, float[] v2, float t) {
        if (v1.length != v2.length) {
            throw new IllegalArgumentException("Vectors must have the same length");
        }
        float[] result = new float[v1.length];
        for (int i = 0; i < v1.length; i++) {
            result[i] = lerp(v1[i], v2[i], t);
        }
        return result;
    }

    // ── 角度换算 ────────────────────────────────────────────

    public static float degToRad(float degrees) {
        return degrees * ((float) Math.PI / 180.0f);
    }

    public static float radToDeg(float radians) {
        return radians * (180.0f / (float) Math.PI);
    }

    // ── 特殊函数 ────────────────────────────────────────────

    public static float sigmoid(float x) {
        return 1.0f / (1.0f + (float) Math.exp(-x));
    }

    /**
     * 安全的立方根，正确处理负数。
     */
    public static float cubicRoot(float t) {
        if (t < 0.0f) {
            return -(float) Math.cbrt(-t);
        } else {
            return (float) Math.cbrt(t);
        }
    }

    // ── 3×3 矩阵运算 ────────────────────────────────────────

    /**
     * 3×3 矩阵 m 乘 3 元素列向量 v，返回 3 元素向量。
     * m 表示为包含三个行向量的二维数组 [3][3]。
     */
    public static float[] matrixMultiply(float[][] m, float[] v) {
        if (m.length != 3 || m[0].length != 3 || v.length != 3) {
            throw new IllegalArgumentException("Matrix must be 3x3, vector length 3");
        }
        float[] result = new float[3];
        for (int i = 0; i < 3; i++) {
            result[i] = m[i][0] * v[0] + m[i][1] * v[1] + m[i][2] * v[2];
        }
        return result;
    }

    /**
     * 计算 3×3 矩阵的逆矩阵（float 版本）。
     * 输入为 float[3][3]，返回同样结构的逆矩阵。
     * 若矩阵奇异（行列式绝对值 < 1e-12）则抛出 IllegalArgumentException。
     */
    public static float[][] invertMatrix(float[][] m) {
        if (m.length != 3 || m[0].length != 3) {
            throw new IllegalArgumentException("Matrix must be 3x3");
        }
        float a = m[0][0], b = m[0][1], c = m[0][2];
        float d = m[1][0], e = m[1][1], f = m[1][2];
        float g = m[2][0], h = m[2][1], i = m[2][2];

        float det = a * (e * i - f * h)
                - b * (d * i - f * g)
                + c * (d * h - e * g);

        if (Math.abs(det) < 1e-12f) {
            throw new IllegalArgumentException("Matrix is singular, cannot invert.");
        }

        float invDet = 1.0f / det;
        float[][] inv = new float[3][3];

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