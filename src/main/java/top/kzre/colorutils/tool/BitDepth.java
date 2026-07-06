package top.kzre.colorutils.tool;



import top.kzre.colorutils.MathUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * 颜色深度与位深转换工具。
 * 支持 8/16/32/64 位整数、半浮点（float16）、单精度浮点与双精度浮点之间的相互转换，
 * 并提供与 {@link ByteBuffer} 交互的批量打包/解包方法。
 */
public final class BitDepth {

    private BitDepth() {}

    /** 像素编码格式枚举 */
    public enum PixelFormat {
        UINT8,
        UINT16,
        UINT32,
        FLOAT32,
        FLOAT16,
        FLOAT64;

        /**
         * 从字符串名称获取格式，不区分大小写。
         * @throws IllegalArgumentException 如果名称无效
         */
        public static PixelFormat fromString(String name) {
            try {
                return valueOf(name.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Unsupported pixel format: " + name, e);
            }
        }
    }

    // ── 单位转换：浮点 ↔ 8位整数 ──────────────────────────

    public static int floatToUint8(double f) {
        return (int) Math.round(255.0 * MathUtils.clamp01(f));
    }

    public static double uint8ToFloat(int i) {
        return (i & 0xFF) / 255.0;
    }

    // ── 单位转换：浮点 ↔ 16位整数 ─────────────────────────

    public static int floatToUint16(double f) {
        return (int) Math.round(65535.0 * MathUtils.clamp01(f));
    }

    public static double uint16ToFloat(int i) {
        return (i & 0xFFFF) / 65535.0;
    }

    // ── 单位转换：浮点 ↔ 32位整数（无符号，但Java无原生无符号，使用long） ──

    public static long floatToUint32(double f) {
        return Math.round(4294967295.0 * MathUtils.clamp01(f));
    }

    public static double uint32ToFloat(long i) {
        return (i & 0xFFFFFFFFL) / 4294967295.0;
    }

    // ── 直接传递：浮点 ↔ float（32位单精度）────────────────

    public static float doubleToFloat(double d) {
        return (float) d;
    }

    public static double floatToDouble(float f) {
        return f;
    }

    // ── 直接传递：双精度 ──────────────────────────────────

    public static double doubleToDouble(double d) {
        return d;
    }

    // ── 半浮点（float16）支持 ─────────────────────────────

    /**
     * 将单精度浮点转为 IEEE 754 half-precision 16-bit 整数（int 低16位有效）。
     */
    public static int floatToHalf(float f) {
        int bits = Float.floatToIntBits(f);
        int sign = (bits >>> 16) & 0x8000;
        int exponent = (bits >>> 23) & 0xFF;
        int mantissa = bits & 0x007FFFFF;

        if (exponent == 0xFF) {       // Inf 或 NaN
            return sign | 0x7C00;     // 保留 Inf，舍弃 NaN 尾数
        }
        if (exponent > 142) {         // 超出半精度范围，钳制到 Inf
            return sign | 0x7C00;
        }
        if (exponent < 113) {         // 下溢为 0（带符号）
            return sign;
        }

        int newExp = exponent - 112;
        int newMant = mantissa >>> 13;
        return sign | (newExp << 10) | newMant;
    }

    /**
     * 将半精度浮点（int 低16位）转为单精度浮点。
     */
    public static float halfToFloat(int h) {
        int s = (h >>> 15) & 1;
        int e = (h >>> 10) & 0x1F;
        int m = h & 0x3FF;

        if (e == 0) {
            if (m == 0) {
                return s == 0 ? 0.0f : -0.0f;
            }
            // 非规格化数
            float fm = m / 1024.0f;
            return (s == 0 ? 1.0f : -1.0f) * fm * (1.0f / 16384.0f);
        }
        if (e == 31) {
            if (m == 0) {
                return s == 0 ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
            }
            return Float.NaN;
        }

        int bits = (s << 31) | ((e + 112) << 23) | (m << 13);
        return Float.intBitsToFloat(bits);
    }

    // ── 批量转换：数组形式 ─────────────────────────────────

    public static byte[] floatsToUint8(double[] src) {
        byte[] dst = new byte[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = (byte) floatToUint8(src[i]);
        }
        return dst;
    }

    public static double[] uint8ToFloats(byte[] src) {
        double[] dst = new double[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = uint8ToFloat(src[i] & 0xFF);
        }
        return dst;
    }

    public static short[] floatsToUint16(double[] src) {
        short[] dst = new short[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = (short) floatToUint16(src[i]);
        }
        return dst;
    }

    public static double[] uint16ToFloats(short[] src) {
        double[] dst = new double[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = uint16ToFloat(src[i] & 0xFFFF);
        }
        return dst;
    }

    public static int[] floatsToUint32(double[] src) {
        int[] dst = new int[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = (int) floatToUint32(src[i]);
        }
        return dst;
    }

    public static double[] uint32ToFloats(int[] src) {
        double[] dst = new double[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = uint32ToFloat(src[i] & 0xFFFFFFFFL);
        }
        return dst;
    }

    public static float[] doublesToFloats(double[] src) {
        float[] dst = new float[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = doubleToFloat(src[i]);
        }
        return dst;
    }

    public static double[] floatsToDoubles(float[] src) {
        double[] dst = new double[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = floatToDouble(src[i]);
        }
        return dst;
    }

    // ── ByteBuffer 批量打包 / 解包 ────────────────────────

    /**
     * 将 double RGBA 数组（[r,g,b,a] 反复）编码为指定格式并写入 ByteBuffer。
     * @param buf       目标 ByteBuffer，应已准备好足够空间
     * @param pixels    源数组，长度应为4的倍数
     * @param format    像素格式（使用 {@link PixelFormat} 枚举）
     * @param order     字节序，为 null 则使用现有顺序
     */
    public static void packToBuffer(ByteBuffer buf, double[] pixels, PixelFormat format, ByteOrder order) {
        if (order != null) {
            buf.order(order);
        }
        int n = pixels.length;
        switch (format) {
            case UINT8:
                for (int i = 0; i < n; i++) {
                    buf.put((byte) floatToUint8(pixels[i]));
                }
                break;
            case UINT16:
                for (int i = 0; i < n; i++) {
                    buf.putShort((short) floatToUint16(pixels[i]));
                }
                break;
            case UINT32:
                for (int i = 0; i < n; i++) {
                    buf.putInt((int) floatToUint32(pixels[i]));
                }
                break;
            case FLOAT32:
                for (int i = 0; i < n; i++) {
                    buf.putFloat((float) pixels[i]);
                }
                break;
            case FLOAT16:
                for (int i = 0; i < n; i++) {
                    buf.putShort((short) floatToHalf((float) pixels[i]));
                }
                break;
            case FLOAT64:
                for (int i = 0; i < n; i++) {
                    buf.putDouble(pixels[i]);
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported pixel format: " + format);
        }
    }

    /**
     * 从 ByteBuffer 中读取像素数据并转换为 double 数组（[r,g,b,a] 反复）。
     * @param buf       源 ByteBuffer
     * @param pixelCount 像素数量（即要读取的采样数，通常为宽*高*通道数）
     * @param format    像素格式（使用 {@link PixelFormat} 枚举）
     * @param order     字节序
     * @return 转换后的 double 数组
     */
    public static double[] unpackFromBuffer(ByteBuffer buf, int pixelCount, PixelFormat format, ByteOrder order) {
        if (order != null) {
            buf.order(order);
        }
        double[] out = new double[pixelCount];
        switch (format) {
            case UINT8:
                for (int i = 0; i < pixelCount; i++) {
                    out[i] = uint8ToFloat(buf.get() & 0xFF);
                }
                break;
            case UINT16:
                for (int i = 0; i < pixelCount; i++) {
                    out[i] = uint16ToFloat(buf.getShort() & 0xFFFF);
                }
                break;
            case UINT32:
                for (int i = 0; i < pixelCount; i++) {
                    out[i] = uint32ToFloat(buf.getInt() & 0xFFFFFFFFL);
                }
                break;
            case FLOAT32:
                for (int i = 0; i < pixelCount; i++) {
                    out[i] = buf.getFloat();
                }
                break;
            case FLOAT16:
                for (int i = 0; i < pixelCount; i++) {
                    out[i] = halfToFloat(buf.getShort());
                }
                break;
            case FLOAT64:
                for (int i = 0; i < pixelCount; i++) {
                    out[i] = buf.getDouble();
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported pixel format: " + format);
        }
        return out;
    }
}