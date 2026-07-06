package top.kzre.colorutils.space;

/**
 * CIE 标准照明体（白点）常量，所有值均为 CIE XYZ 坐标。
 * 精度 float。
 */
public final class WhitePoints {

    private WhitePoints() {
        throw new UnsupportedOperationException("Utility class");
    }

    /** CIE 标准照明体 D65，模拟平均日光。 */
    public static final float[] D65 = {0.95047f, 1.0f, 1.08883f};

    /** CIE 标准照明体 D50，模拟地平线日光，常用于印刷标准。 */
    public static final float[] D50 = {0.96422f, 1.0f, 0.82521f};

    /** CIE 标准照明体 D55，模拟中午日光。 */
    public static final float[] D55 = {0.95682f, 1.0f, 0.92149f};

    /** CIE 标准照明体 D75，模拟北方天空光。 */
    public static final float[] D75 = {0.94972f, 1.0f, 1.22638f};

    /** CIE 标准照明体 A，代表钨丝灯。 */
    public static final float[] A = {1.09850f, 1.0f, 0.35585f};

    /** CIE 标准照明体 C，模拟平均日光（已废弃）。 */
    public static final float[] C = {0.98074f, 1.0f, 1.18232f};

    /** CIE 荧光灯 F2 (冷白)。 */
    public static final float[] F2 = {0.99186f, 1.0f, 0.67393f};

    /** CIE 荧光灯 F7 (日光)。 */
    public static final float[] F7 = {0.95041f, 1.0f, 1.08747f};

    /** CIE 荧光灯 F11 (TL84 三基色)。 */
    public static final float[] F11 = {1.00962f, 1.0f, 0.64350f};
}