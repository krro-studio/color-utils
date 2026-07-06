package top.kzre.colorutils.space;

/**
 * CIE 标准照明体（白点）常量，所有值均为 CIE XYZ 坐标。
 */
public final class WhitePoints {

    private WhitePoints() {
        throw new UnsupportedOperationException("Utility class");
    }

    /** CIE 标准照明体 D65，模拟平均日光。 */
    public static final double[] D65 = {0.95047, 1.0, 1.08883};

    /** CIE 标准照明体 D50，模拟地平线日光，常用于印刷标准。 */
    public static final double[] D50 = {0.96422, 1.0, 0.82521};

    /** CIE 标准照明体 D55，模拟中午日光。 */
    public static final double[] D55 = {0.95682, 1.0, 0.92149};

    /** CIE 标准照明体 D75，模拟北方天空光。 */
    public static final double[] D75 = {0.94972, 1.0, 1.22638};

    /** CIE 标准照明体 A，代表钨丝灯。 */
    public static final double[] A = {1.09850, 1.0, 0.35585};

    /** CIE 标准照明体 C，模拟平均日光（已废弃）。 */
    public static final double[] C = {0.98074, 1.0, 1.18232};

    /** CIE 荧光灯 F2 (冷白)。 */
    public static final double[] F2 = {0.99186, 1.0, 0.67393};

    /** CIE 荧光灯 F7 (日光)。 */
    public static final double[] F7 = {0.95041, 1.0, 1.08747};

    /** CIE 荧光灯 F11 (TL84 三基色)。 */
    public static final double[] F11 = {1.00962, 1.0, 0.64350};
}