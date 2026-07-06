package top.kzre.colorutils;

/**
 * 色适应变换：在不同参考白点之间转换 XYZ 颜色。
 * 使用 Bradford 变换矩阵。
 */
public final class ChromaticAdaptation {

    private ChromaticAdaptation() {
        // 工具类，禁止实例化
    }

    // Bradford 变换矩阵 (XYZ -> cone response)
    private static final double[][] BRADFORD_MATRIX = {
            { 0.8951,  0.2664, -0.1614},
            {-0.7502,  1.7135,  0.0367},
            { 0.0389, -0.0685,  1.0296}
    };

    // Bradford 逆矩阵 (cone response -> XYZ)
    private static final double[][] BRADFORD_INV = {
            { 0.9869929, -0.1470543,  0.1599627},
            { 0.4323053,  0.5183603,  0.0492912},
            {-0.0085287,  0.0400428,  0.9684867}
    };

    /**
     * 将 XYZ 颜色从源白点适应到目标白点。
     *
     * @param xyz          输入 CIE XYZ 颜色向量
     * @param sourceWhite  源参考白点 CIE XYZ
     * @param targetWhite  目标参考白点 CIE XYZ
     * @return 适应后的 CIE XYZ 向量
     */
    public static double[] adapt(double[] xyz, double[] sourceWhite, double[] targetWhite) {
        // 计算源和目标白点的锥体响应
        double[] srcCone = MathUtils.matrixMultiply(BRADFORD_MATRIX, sourceWhite);
        double[] tgtCone = MathUtils.matrixMultiply(BRADFORD_MATRIX, targetWhite);

        // 计算缩放因子
        double[] scale = new double[3];
        for (int i = 0; i < 3; i++) {
            scale[i] = tgtCone[i] / srcCone[i];
        }

        // 将输入 XYZ 转换为锥体响应
        double[] xyzCone = MathUtils.matrixMultiply(BRADFORD_MATRIX, xyz);

        // 应用缩放
        double[] adaptedCone = new double[3];
        for (int i = 0; i < 3; i++) {
            adaptedCone[i] = scale[i] * xyzCone[i];
        }

        // 转换回 XYZ
        return MathUtils.matrixMultiply(BRADFORD_INV, adaptedCone);
    }
}