package top.kzre.colorutils.tool;

import top.kzre.colorutils.MathUtils;
import top.kzre.krro.util.math.KMath;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * 颜色深度与位深转换工具（float 精度）。
 * 支持 8/16/32 位整数、半浮点（float16）、单精度浮点之间的转换。
 * 提供与 {@link ByteBuffer} 交互的批量打包/解包方法。
 */
public final class BitDepth {

    private BitDepth() {}

    public enum PixelFormat {
        UINT8, UINT16, UINT32, FLOAT32, FLOAT16;

        public static PixelFormat fromString(String name) {
            try {
                return valueOf(name.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Unsupported pixel format: " + name, e);
            }
        }
    }

    // ── 单位转换：浮点 ↔ 8位整数 ──────────────────────────
    public static int floatToUint8(float f) {
        return Math.round(255.0f * KMath.clamp01(f));
    }

    public static float uint8ToFloat(int i) {
        return (i & 0xFF) / 255.0f;
    }

    // ── 单位转换：浮点 ↔ 16位整数 ─────────────────────────
    public static int floatToUint16(float f) {
        return Math.round(65535.0f * KMath.clamp01(f));
    }

    public static float uint16ToFloat(int i) {
        return (i & 0xFFFF) / 65535.0f;
    }

    // ── 单位转换：浮点 ↔ 32位整数 ─────────────────────────
    public static long floatToUint32(float f) {
        return Math.round(4294967295.0 * KMath.clamp01(f));
    }

    public static float uint32ToFloat(long i) {
        return (i & 0xFFFFFFFFL) / 4294967295.0f;
    }

    // ── 半浮点（float16）支持 ─────────────────────────────
    public static int floatToHalf(float f) {
        int bits = Float.floatToIntBits(f);
        int sign = (bits >>> 16) & 0x8000;
        int exponent = (bits >>> 23) & 0xFF;
        int mantissa = bits & 0x007FFFFF;

        if (exponent == 0xFF) {
            return sign | 0x7C00;
        }
        if (exponent > 142) {
            return sign | 0x7C00;
        }
        if (exponent < 113) {
            return sign;
        }

        int newExp = exponent - 112;
        int newMant = mantissa >>> 13;
        return sign | (newExp << 10) | newMant;
    }

    public static float halfToFloat(int h) {
        int s = (h >>> 15) & 1;
        int e = (h >>> 10) & 0x1F;
        int m = h & 0x3FF;

        if (e == 0) {
            if (m == 0) return s == 0 ? 0.0f : -0.0f;
            float fm = m / 1024.0f;
            return (s == 0 ? 1.0f : -1.0f) * fm * (1.0f / 16384.0f);
        }
        if (e == 31) {
            if (m == 0) return s == 0 ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
            return Float.NaN;
        }

        int bits = (s << 31) | ((e + 112) << 23) | (m << 13);
        return Float.intBitsToFloat(bits);
    }

    // ── 批量转换：数组形式 ─────────────────────────────────
    public static byte[] floatsToUint8(float[] src) {
        byte[] dst = new byte[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = (byte) floatToUint8(src[i]);
        }
        return dst;
    }

    public static float[] uint8ToFloats(byte[] src) {
        float[] dst = new float[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = uint8ToFloat(src[i] & 0xFF);
        }
        return dst;
    }

    public static short[] floatsToUint16(float[] src) {
        short[] dst = new short[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = (short) floatToUint16(src[i]);
        }
        return dst;
    }

    public static float[] uint16ToFloats(short[] src) {
        float[] dst = new float[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = uint16ToFloat(src[i] & 0xFFFF);
        }
        return dst;
    }

    public static int[] floatsToUint32(float[] src) {
        int[] dst = new int[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = (int) floatToUint32(src[i]);
        }
        return dst;
    }

    public static float[] uint32ToFloats(int[] src) {
        float[] dst = new float[src.length];
        for (int i = 0; i < src.length; i++) {
            dst[i] = uint32ToFloat(src[i] & 0xFFFFFFFFL);
        }
        return dst;
    }

    // ── ByteBuffer 批量打包 / 解包 ────────────────────────
    public static void packToBuffer(ByteBuffer buf, float[] pixels, PixelFormat format, ByteOrder order) {
        if (order != null) {
            buf.order(order);
        }
        int n = pixels.length;
        switch (format) {
            case UINT8:
                for (int i = 0; i < n; i++) buf.put((byte) floatToUint8(pixels[i]));
                break;
            case UINT16:
                for (int i = 0; i < n; i++) buf.putShort((short) floatToUint16(pixels[i]));
                break;
            case UINT32:
                for (int i = 0; i < n; i++) buf.putInt((int) floatToUint32(pixels[i]));
                break;
            case FLOAT32:
                for (int i = 0; i < n; i++) buf.putFloat(pixels[i]);
                break;
            case FLOAT16:
                for (int i = 0; i < n; i++) buf.putShort((short) floatToHalf(pixels[i]));
                break;
            default:
                throw new IllegalArgumentException("Unsupported pixel format: " + format);
        }
    }

    public static float[] unpackFromBuffer(ByteBuffer buf, int pixelCount, PixelFormat format, ByteOrder order) {
        if (order != null) {
            buf.order(order);
        }
        float[] out = new float[pixelCount];
        switch (format) {
            case UINT8:
                for (int i = 0; i < pixelCount; i++) out[i] = uint8ToFloat(buf.get() & 0xFF);
                break;
            case UINT16:
                for (int i = 0; i < pixelCount; i++) out[i] = uint16ToFloat(buf.getShort() & 0xFFFF);
                break;
            case UINT32:
                for (int i = 0; i < pixelCount; i++) out[i] = uint32ToFloat(buf.getInt() & 0xFFFFFFFFL);
                break;
            case FLOAT32:
                for (int i = 0; i < pixelCount; i++) out[i] = buf.getFloat();
                break;
            case FLOAT16:
                for (int i = 0; i < pixelCount; i++) out[i] = halfToFloat(buf.getShort());
                break;
            default:
                throw new IllegalArgumentException("Unsupported pixel format: " + format);
        }
        return out;
    }
}