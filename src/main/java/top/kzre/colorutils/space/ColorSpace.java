package top.kzre.colorutils.space;

import top.kzre.colorutils.MathUtils;

/**
 * 色彩空间抽象类，精度 float。
 * 定义了原色矩阵、白点、伽马变换以及与 CIE XYZ 的双向转换协议。
 */
public abstract class ColorSpace {

    public abstract String name();

    /**
     * 返回 3×3 原色矩阵（行优先，float 精度）。
     */
    public abstract float[][] primaries();

    /**
     * 返回该空间的参考白点，CIE XYZ 坐标 (float[3])。
     */
    public abstract float[] whitePoint();

    /**
     * 伽马解码：编码值 -> 线性强度。
     */
    public abstract float gammaDecode(float encoded);

    /**
     * 伽马编码：线性强度 -> 编码值。
     */
    public abstract float gammaEncode(float linear);

    /**
     * 编码 RGB → CIE XYZ。
     */
    public float[] toXyz(float[] rgb) {
        float[] linear = new float[3];
        for (int i = 0; i < 3; i++) {
            linear[i] = gammaDecode(rgb[i]);
        }
        return MathUtils.matrixMultiply(primaries(), linear);
    }

    /**
     * CIE XYZ → 编码 RGB，钳制到 [0,1]。
     */
    public float[] fromXyz(float[] xyz) {
        float[][] inv = MathUtils.invertMatrix(primaries());
        float[] linear = MathUtils.matrixMultiply(inv, xyz);
        float[] rgb = new float[3];
        for (int i = 0; i < 3; i++) {
            float val = gammaEncode(linear[i] > 0.0f ? linear[i] : 0.0f);
            rgb[i] = (val > 1.0f) ? 1.0f : ((val < 0.0f) ? 0.0f : val);
        }
        return rgb;
    }
}