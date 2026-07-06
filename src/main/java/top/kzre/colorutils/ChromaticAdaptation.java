package top.kzre.colorutils;

/**
 * 色适应变换：在不同参考白点之间转换 XYZ 颜色。
 * 使用 Bradford 变换矩阵。精度 float。
 */
public final class ChromaticAdaptation {

    private ChromaticAdaptation() {
        // 工具类，禁止实例化
    }

    // Bradford 变换矩阵 (XYZ -> cone response)
    private static final float[][] BRADFORD_MATRIX = {
            { 0.8951f,  0.2664f, -0.1614f},
            {-0.7502f,  1.7135f,  0.0367f},
            { 0.0389f, -0.0685f,  1.0296f}
    };

    // Bradford 逆矩阵 (cone response -> XYZ)
    private static final float[][] BRADFORD_INV = {
            { 0.9869929f, -0.1470543f,  0.1599627f},
            { 0.4323053f,  0.5183603f,  0.0492912f},
            {-0.0085287f,  0.0400428f,  0.9684867f}
    };

    /**
     * 将 XYZ 颜色从源白点适应到目标白点。
     *
     * @param xyz          输入 CIE XYZ 颜色向量 (float[3])
     * @param sourceWhite  源参考白点 CIE XYZ (float[3])
     * @param targetWhite  目标参考白点 CIE XYZ (float[3])
     * @return 适应后的 CIE XYZ 向量 (float[3])
     */
    public static float[] adapt(float[] xyz, float[] sourceWhite, float[] targetWhite) {
        // 计算源和目标白点的锥体响应
        float[] srcCone = MathUtils.matrixMultiply(BRADFORD_MATRIX, sourceWhite);
        float[] tgtCone = MathUtils.matrixMultiply(BRADFORD_MATRIX, targetWhite);

        // 计算缩放因子
        float[] scale = new float[3];
        for (int i = 0; i < 3; i++) {
            scale[i] = tgtCone[i] / srcCone[i];
        }

        // 将输入 XYZ 转换为锥体响应
        float[] xyzCone = MathUtils.matrixMultiply(BRADFORD_MATRIX, xyz);

        // 应用缩放
        float[] adaptedCone = new float[3];
        for (int i = 0; i < 3; i++) {
            adaptedCone[i] = scale[i] * xyzCone[i];
        }

        // 转换回 XYZ
        return MathUtils.matrixMultiply(BRADFORD_INV, adaptedCone);
    }
}