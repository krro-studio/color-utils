package top.kzre.colorutils.space;

import top.kzre.colorutils.MathUtils;

/**
 * 色彩空间抽象类，定义了原色矩阵、白点、伽马变换以及
 * 与 CIE XYZ 的双向转换协议。
 * <p>
 * 所有颜色值均使用 {@code double[3]} 向量表示，分量顺序遵循各自空间约定。
 * 具体空间通过继承此抽象类并实现必要方法来完成注册。
 * </p>
 *
 * @see WhitePoints
 */
public abstract class ColorSpace {

    /**
     * 返回色彩空间唯一标识名称，如 "srgb"、"adobe-rgb"。
     */
    public abstract String name();

    /**
     * 返回 3×3 原色矩阵（行优先）。
     * 矩阵的列依次为红、绿、蓝三原色在 CIE XYZ 空间中的坐标。
     * <pre>
     *     [ Rx  Gx  Bx ]
     *     [ Ry  Gy  By ]
     *     [ Rz  Gz  Bz ]
     * </pre>
     */
    public abstract double[][] primaries();

    /**
     * 返回该空间的参考白点，CIE XYZ 坐标。
     */
    public abstract double[] whitePoint();

    /**
     * 伽马解码：将编码分量值转换为线性光强度。
     *
     * @param encoded 编码分量值（通常在 [0,1] 范围）
     * @return 线性光强度
     */
    public abstract double gammaDecode(double encoded);

    /**
     * 伽马编码：将线性光强度转换为编码分量值。
     *
     * @param linear 线性光强度（通常 ≥0）
     * @return 编码分量值（通常在 [0,1] 范围）
     */
    public abstract double gammaEncode(double linear);

    /**
     * 将本色彩空间的编码 RGB 向量转换为 CIE XYZ 向量。
     * 默认实现：先逐通道伽马解码，再应用原色矩阵。
     *
     * @param rgb 本空间编码 RGB 向量，分量通常在 [0,1]
     * @return CIE XYZ 向量
     */
    public double[] toXyz(double[] rgb) {
        double[] linear = new double[3];
        for (int i = 0; i < 3; i++) {
            linear[i] = gammaDecode(rgb[i]);
        }
        return MathUtils.matrixMultiply(primaries(), linear);
    }

    /**
     * 将 CIE XYZ 向量转换为本色彩空间的编码 RGB 向量。
     * 默认实现：先应用原色矩阵的逆，再逐通道伽马编码，并钳制到 [0,1]。
     *
     * @param xyz CIE XYZ 向量
     * @return 本空间编码 RGB 向量，分量在 [0,1] 范围
     */
    public double[] fromXyz(double[] xyz) {
        double[][] inv = MathUtils.invertMatrix(primaries());
        double[] linear = MathUtils.matrixMultiply(inv, xyz);
        double[] rgb = new double[3];
        for (int i = 0; i < 3; i++) {
            // 钳制微小的负值
            rgb[i] = gammaEncode(Math.max(0.0, linear[i]));
        }
        // 二次钳制确保最终值在 [0,1]
        for (int i = 0; i < 3; i++) {
            if (rgb[i] > 1.0) rgb[i] = 1.0;
            else if (rgb[i] < 0.0) rgb[i] = 0.0;
        }
        return rgb;
    }
}