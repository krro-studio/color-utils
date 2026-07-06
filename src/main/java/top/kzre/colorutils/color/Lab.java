package top.kzre.colorutils.color;

import top.kzre.colorutils.MathUtils;
import top.kzre.colorutils.space.WhitePoints;

/**
 * CIELAB 颜色空间工具类。
 * 默认使用 sRGB 参考白点 D65（定义在 {@link WhitePoints#D65}）。
 * 支持通过重载方法指定自定义白点。
 *
 * <p>所有颜色数组均为 double[3] 格式，分量定义如下：
 * <ul>
 *   <li>Lab:  L ∈ [0,100], a/b 无固定范围（通常 -128..128）</li>
 *   <li>XYZ:  X,Y,Z ∈ [0..1] 左右（CIE 标准值）</li>
 *   <li>sRGB: R,G,B ∈ [0..1]</li>
 * </ul>
 */
public final class Lab {

    // 防止实例化
    private Lab() {
    }

    /** 创建 Lab 颜色向量 */
    public static double[] lab(double l, double a, double b) {
        return new double[]{l, a, b};
    }

    // ── XYZ ↔ Lab ──────────────────────────────────────────────

    /**
     * 将 CIE XYZ 转换为 CIELAB（使用 D65 白点）。
     */
    public static double[] fromXyz(double[] xyz) {
        return fromXyz(xyz, WhitePoints.D65);
    }

    /**
     * 将 CIE XYZ 转换为 CIELAB（指定白点）。
     */
    public static double[] fromXyz(double[] xyz, double[] whitePoint) {
        double x = xyz[0] / whitePoint[0];
        double y = xyz[1] / whitePoint[1];
        double z = xyz[2] / whitePoint[2];

        double fx = f(x);
        double fy = f(y);
        double fz = f(z);

        double L = 116.0 * fy - 16.0;
        double a = 500.0 * (fx - fy);
        double b = 200.0 * (fy - fz);
        return new double[]{L, a, b};
    }

    /**
     * 将 CIELAB 转换为 CIE XYZ（使用 D65 白点）。
     */
    public static double[] toXyz(double[] lab) {
        return toXyz(lab, WhitePoints.D65);
    }

    /**
     * 将 CIELAB 转换为 CIE XYZ（指定白点）。
     */
    public static double[] toXyz(double[] lab, double[] whitePoint) {
        double L = lab[0], a = lab[1], b = lab[2];
        double fy = (L + 16.0) / 116.0;
        double fx = fy + a / 500.0;
        double fz = fy - b / 200.0;

        double x = invF(fx) * whitePoint[0];
        double y = invF(fy) * whitePoint[1];
        double z = invF(fz) * whitePoint[2];
        return new double[]{x, y, z};
    }

    // ── sRGB ↔ Lab 便捷方法 ────────────────────────────────────

    /**
     * 将 sRGB 颜色（分量 0..1）转换为 CIELAB。
     */
    public static double[] fromRgb(double[] rgb) {
        double[] xyz = sRgbToXyz(rgb);
        return fromXyz(xyz);
    }

    /**
     * 将 CIELAB 颜色转换为 sRGB（分量 0..1）。
     */
    public static double[] toRgb(double[] lab) {
        double[] xyz = toXyz(lab);
        return xyzToSRgb(xyz);
    }

    // ── sRGB ↔ XYZ 转换（内部实现） ─────────────────────────────

    /** sRGB 原色矩阵（行优先，列依次为红、绿、蓝的 CIE XYZ 坐标） */
    private static final double[][] SRGB_TO_XYZ_MAT = {
            {0.4124564, 0.3575761, 0.1804375},
            {0.2126729, 0.7151522, 0.0721750},
            {0.0193339, 0.1191920, 0.9503041}
    };

    /** sRGB 伽马解码：编码值 -> 线性值 */
    private static double sRgbToLinear(double c) {
        if (c <= 0.04045)
            return c / 12.92;
        else
            return Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** sRGB 伽马编码：线性值 -> 编码值 */
    private static double linearToSRgb(double c) {
        if (c <= 0.0031308)
            return 12.92 * c;
        else
            return 1.055 * Math.pow(c, 1.0 / 2.4) - 0.055;
    }

    /** 将 sRGB 转换为 CIE XYZ（D65） */
    public static double[] sRgbToXyz(double[] rgb) {
        double[] linear = {
                sRgbToLinear(rgb[0]),
                sRgbToLinear(rgb[1]),
                sRgbToLinear(rgb[2])
        };
        return MathUtils.matrixMultiply(SRGB_TO_XYZ_MAT, linear);
    }

    /** 将 CIE XYZ（D65）转换为 sRGB（钳制到 [0,1]） */
    public static double[] xyzToSRgb(double[] xyz) {
        double[][] inv = MathUtils.invertMatrix(SRGB_TO_XYZ_MAT);
        double[] linear = MathUtils.matrixMultiply(inv, xyz);
        return new double[]{
                Math.max(0.0, linearToSRgb(linear[0])),
                Math.max(0.0, linearToSRgb(linear[1])),
                Math.max(0.0, linearToSRgb(linear[2]))
        };
    }

    // ── CIE 标准函数 ──────────────────────────────────────────

    /**
     * CIE 定义的非线性映射函数 f(t)，用于 XYZ -> Lab。
     */
    private static double f(double t) {
        if (t > 0.008856)
            return Math.cbrt(t);
        else
            return (7.787 * t) + (16.0 / 116.0);
    }

    /**
     * f(t) 的逆函数，用于 Lab -> XYZ。
     */
    private static double invF(double t) {
        if (t > 0.206893)
            return t * t * t;
        else
            return (t - 16.0 / 116.0) / 7.787;
    }
}