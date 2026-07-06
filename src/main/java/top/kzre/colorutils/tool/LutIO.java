package top.kzre.colorutils.tool;

import top.kzre.colorutils.tool.Lut3D.Lut;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * 3D LUT 文件加载与保存工具。
 * 支持 .cube、.3dl、.blut 三种常见格式。
 * 所有方法接受 {@link InputStream} / {@link OutputStream}，调用者负责流的生命周期。
 */
public final class LutIO {

    private LutIO() {}

    // ── .cube 格式 ─────────────────────────────────────────

    /**
     * 从输入流加载 .cube 格式的 3D LUT。
     * @param in 输入流（文本格式，UTF-8）
     * @return Lut 对象
     * @throws IOException 读取异常或格式错误
     */
    public static Lut loadCube(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        int size = -1;
        // 查找 LUT_3D_SIZE
        while ((line = reader.readLine()) != null) {
            if (line.trim().startsWith("LUT_3D_SIZE")) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 2) {
                    size = Integer.parseInt(parts[1]);
                    break;
                }
            }
        }
        if (size < 2) {
            throw new IOException("Missing or invalid LUT_3D_SIZE in .cube stream");
        }
        double[] data = new double[size * size * size * 3];
        int idx = 0;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] vals = trimmed.split("\\s+");
            if (vals.length >= 3) {
                data[idx++] = Double.parseDouble(vals[0]);
                data[idx++] = Double.parseDouble(vals[1]);
                data[idx++] = Double.parseDouble(vals[2]);
            }
        }
        int expected = size * size * size * 3;
        if (idx != expected) {
            throw new IOException("Inconsistent data length in .cube stream. Expected " + expected + " floats, got " + idx);
        }
        return new Lut(size, data);
    }

    /**
     * 将 LUT 保存为 .cube 格式到输出流。
     * @param lut LUT 对象
     * @param out 输出流（文本格式，UTF-8）
     * @throws IOException 写入异常
     */
    public static void saveCube(Lut lut, OutputStream out) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.write("# Created by krro-color");
        writer.newLine();
        writer.write("LUT_3D_SIZE " + lut.size);
        writer.newLine();
        double[] data = lut.data;
        for (int i = 0; i < data.length; i += 3) {
            writer.write(String.format("%.6f %.6f %.6f", data[i], data[i + 1], data[i + 2]));
            writer.newLine();
        }
        writer.flush();
    }

    // ── .3dl 格式 ─────────────────────────────────────────

    /**
     * 从输入流加载 .3dl 格式的 LUT。
     * @param in 输入流（文本格式，UTF-8）
     * @return Lut 对象
     * @throws IOException 读取异常或格式错误
     */
    public static Lut load3dl(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        int size = -1;
        // 第一非空行获取尺寸
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] parts = trimmed.split("\\s+");
            if (parts.length >= 1) {
                size = Integer.parseInt(parts[0]);
                break;
            }
        }
        if (size < 2) {
            throw new IOException("Invalid size in .3dl stream");
        }
        double[] data = new double[size * size * size * 3];
        int idx = 0;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] vals = trimmed.split("\\s+");
            if (vals.length >= 3) {
                data[idx++] = Double.parseDouble(vals[0]);
                data[idx++] = Double.parseDouble(vals[1]);
                data[idx++] = Double.parseDouble(vals[2]);
            }
        }
        int expected = size * size * size * 3;
        if (idx != expected) {
            throw new IOException("Inconsistent data length in .3dl stream. Expected " + expected + " floats, got " + idx);
        }
        return new Lut(size, data);
    }

    /**
     * 保存 LUT 为 .3dl 格式到输出流。
     * @param lut LUT 对象
     * @param out 输出流（文本格式，UTF-8）
     * @throws IOException 写入异常
     */
    public static void save3dl(Lut lut, OutputStream out) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.write(lut.size + " " + lut.size + " " + lut.size);
        writer.newLine();
        double[] data = lut.data;
        for (int i = 0; i < data.length; i += 3) {
            writer.write(String.format("%.6f %.6f %.6f", data[i], data[i + 1], data[i + 2]));
            writer.newLine();
        }
        writer.flush();
    }

    // ── .blut 格式（二进制） ───────────────────────────────

    /**
     * 从输入流加载 .blut 二进制 LUT。
     * 假设头部 32 字节，偏移 0 为 int 尺寸（小端字节序），随后为 float RGB 三元组。
     * @param in 输入流（二进制）
     * @return Lut 对象
     * @throws IOException 读取异常或格式错误
     */
    public static Lut loadBlut(InputStream in) throws IOException {
        byte[] allBytes = readAllBytes(in);
        ByteBuffer buf = ByteBuffer.wrap(allBytes);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        if (buf.remaining() < 4) {
            throw new IOException("File too small for .blut");
        }
        int size = buf.getInt();
        if (size < 2) {
            throw new IOException("Invalid LUT size in .blut: " + size);
        }
        // 跳过头部填充至 32 字节
        int headerSize = 32;
        if (buf.remaining() < (headerSize - 4)) {
            throw new IOException("Incomplete .blut header");
        }
        buf.position(headerSize);
        int expectedFloats = size * size * size * 3;
        if (buf.remaining() < expectedFloats * 4) {
            throw new IOException("Not enough data in .blut for LUT size " + size);
        }
        double[] data = new double[expectedFloats];
        for (int i = 0; i < expectedFloats; i++) {
            data[i] = buf.getFloat();
        }
        return new Lut(size, data);
    }

    /**
     * 将 LUT 保存为 .blut 二进制格式到输出流。
     * 头部 32 字节：偏移 0 写入尺寸（int，小端），后面填充零，随后写入 float RGB 三元组。
     * @param lut LUT 对象
     * @param out 输出流（二进制）
     * @throws IOException 写入异常
     */
    public static void saveBlut(Lut lut, OutputStream out) throws IOException {
        int floatCount = lut.size * lut.size * lut.size * 3;
        ByteBuffer buf = ByteBuffer.allocate(32 + floatCount * 4);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(lut.size);
        buf.position(32); // 填充至32字节
        for (int i = 0; i < floatCount; i++) {
            buf.putFloat((float) lut.data[i]);
        }
        out.write(buf.array());
    }

    // 辅助：读取输入流的所有字节
    private static byte[] readAllBytes(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] tmp = new byte[8192];
        int n;
        while ((n = in.read(tmp)) != -1) {
            buffer.write(tmp, 0, n);
        }
        return buffer.toByteArray();
    }
}