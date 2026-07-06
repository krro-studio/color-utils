package top.kzre.colorutils.blend;

import top.kzre.colorutils.MathUtils;

/**
 * 各混合模式的纯函数实现，操作 double[3] 无 alpha。
 * 所有方法均为静态，返回新数组。
 */
public final class BlendModes {

    private BlendModes() {}

    // ── 逐通道工具 ──────────────────────────────────────────
    @FunctionalInterface
    private interface ChannelBinaryOp {
        double apply(double b, double s);
    }

    private static double[] channelOp(ChannelBinaryOp op, double[] b, double[] s) {
        return new double[]{ op.apply(b[0], s[0]), op.apply(b[1], s[1]), op.apply(b[2], s[2]) };
    }

    private static double[] channelOpClamped(ChannelBinaryOp op, double[] b, double[] s) {
        double[] res = new double[3];
        for (int i = 0; i < 3; i++) {
            res[i] = MathUtils.clamp01(op.apply(b[i], s[i]));
        }
        return res;
    }

    // ── 基本模式 ───────────────────────────────────────────
    public static double[] normal(double[] backdrop, double[] source) {
        return new double[]{ source[0], source[1], source[2] };
    }

    public static double[] multiply(double[] b, double[] s) {
        return channelOp((bVal, sVal) -> bVal * sVal, b, s);
    }

    public static double[] screen(double[] b, double[] s) {
        return channelOp((bVal, sVal) -> 1.0 - (1.0 - bVal) * (1.0 - sVal), b, s);
    }

    public static double[] darken(double[] b, double[] s) {
        return channelOp(Math::min, b, s);
    }

    public static double[] lighten(double[] b, double[] s) {
        return channelOp(Math::max, b, s);
    }

    public static double[] difference(double[] b, double[] s) {
        return channelOp((bVal, sVal) -> Math.abs(bVal - sVal), b, s);
    }

    public static double[] exclusion(double[] b, double[] s) {
        return channelOp((bVal, sVal) -> bVal + sVal - 2.0 * bVal * sVal, b, s);
    }

    // ── 叠加组 ─────────────────────────────────────────────
    public static double[] overlay(double[] b, double[] s) {
        double[] res = new double[3];
        for (int i = 0; i < 3; i++) {
            double bv = b[i], sv = s[i];
            if (bv <= 0.5) {
                res[i] = 2.0 * bv * sv;
            } else {
                res[i] = 1.0 - 2.0 * (1.0 - bv) * (1.0 - sv);
            }
        }
        return res;
    }

    public static double[] hardLight(double[] b, double[] s) {
        return overlay(s, b);
    }

    public static double[] softLight(double[] b, double[] s) {
        double[] res = new double[3];
        for (int i = 0; i < 3; i++) {
            double bv = b[i], sv = s[i];
            if (sv <= 0.5) {
                res[i] = bv - bv * (1.0 - 2.0 * sv) * (1.0 - bv);
            } else {
                double d = (bv <= 0.25)
                        ? ((16.0 * bv - 4.0) / (4.0 - bv))
                        : Math.sqrt(bv);
                res[i] = bv + (d - bv) * (2.0 * sv - 1.0);
            }
        }
        return res;
    }

    // ── 减淡/加深组 ─────────────────────────────────────────
    public static double[] colorDodge(double[] b, double[] s) {
        return channelOpClamped((bVal, sVal) -> sVal >= 1.0 ? 1.0 : bVal / (1.0 - sVal), b, s);
    }

    public static double[] colorBurn(double[] b, double[] s) {
        return channelOpClamped((bVal, sVal) -> sVal <= 0.0 ? bVal : 1.0 - (1.0 - bVal) / sVal, b, s);
    }

    public static double[] linearLight(double[] b, double[] s) {
        return channelOpClamped((bVal, sVal) ->
                sVal <= 0.5 ? bVal + 2.0 * sVal - 1.0 : bVal + 2.0 * (sVal - 0.5), b, s);
    }

    public static double[] vividLight(double[] b, double[] s) {
        return channelOpClamped((bVal, sVal) -> {
            if (sVal <= 0.5) {
                double s2 = 2.0 * sVal;
                if (s2 <= 0.0) return bVal;
                return 1.0 - (1.0 - bVal) / s2;
            } else {
                double s2 = 2.0 * (sVal - 0.5);
                if (s2 >= 1.0) return 1.0;
                return bVal / (1.0 - s2);
            }
        }, b, s);
    }

    public static double[] pinLight(double[] b, double[] s) {
        return channelOp((bVal, sVal) ->
                sVal <= 0.5 ? Math.min(bVal, 2.0 * sVal) : Math.max(bVal, 2.0 * (sVal - 0.5)), b, s);
    }

    public static double[] hardMix(double[] b, double[] s) {
        return channelOp((bVal, sVal) -> (bVal + sVal <= 1.0) ? 0.0 : 1.0, b, s);
    }

    // ── 运算组 ─────────────────────────────────────────────
    public static double[] subtract(double[] b, double[] s) {
        return channelOpClamped((bVal, sVal) -> bVal - sVal, b, s);
    }

    public static double[] divide(double[] b, double[] s) {
        return channelOpClamped((bVal, sVal) -> sVal == 0.0 ? 1.0 : bVal / sVal, b, s);
    }

    public static double[] linearBurn(double[] b, double[] s) {
        return channelOpClamped((bVal, sVal) -> bVal + sVal - 1.0, b, s);
    }

    public static double[] linearDodge(double[] b, double[] s) {
        return channelOpClamped(Double::sum, b, s);
    }
}