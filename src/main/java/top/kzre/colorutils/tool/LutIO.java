package top.kzre.colorutils.tool;

import top.kzre.colorutils.tool.Lut3D.Lut;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * 3D LUT 文件加载与保存工具（float 精度）。
 * 支持 .cube、.3dl、.blut 三种常见格式。
 */
public final class LutIO {

    private LutIO() {}

    // ── .cube 格式 ─────────────────────────────────────────
    public static Lut loadCube(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        int size = -1;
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
        float[] data = new float[size * size * size * 3];
        int idx = 0;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] vals = trimmed.split("\\s+");
            if (vals.length >= 3) {
                data[idx++] = Float.parseFloat(vals[0]);
                data[idx++] = Float.parseFloat(vals[1]);
                data[idx++] = Float.parseFloat(vals[2]);
            }
        }
        int expected = size * size * size * 3;
        if (idx != expected) {
            throw new IOException("Inconsistent data length in .cube stream. Expected " + expected + " floats, got " + idx);
        }
        return new Lut(size, data);
    }

    public static void saveCube(Lut lut, OutputStream out) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.write("# Created by krro-color");
        writer.newLine();
        writer.write("LUT_3D_SIZE " + lut.size);
        writer.newLine();
        float[] data = lut.data;
        for (int i = 0; i < data.length; i += 3) {
            writer.write(String.format("%.6f %.6f %.6f", data[i], data[i + 1], data[i + 2]));
            writer.newLine();
        }
        writer.flush();
    }

    // ── .3dl 格式 ─────────────────────────────────────────
    public static Lut load3dl(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        int size = -1;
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
        float[] data = new float[size * size * size * 3];
        int idx = 0;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] vals = trimmed.split("\\s+");
            if (vals.length >= 3) {
                data[idx++] = Float.parseFloat(vals[0]);
                data[idx++] = Float.parseFloat(vals[1]);
                data[idx++] = Float.parseFloat(vals[2]);
            }
        }
        int expected = size * size * size * 3;
        if (idx != expected) {
            throw new IOException("Inconsistent data length in .3dl stream. Expected " + expected + " floats, got " + idx);
        }
        return new Lut(size, data);
    }

    public static void save3dl(Lut lut, OutputStream out) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.write(lut.size + " " + lut.size + " " + lut.size);
        writer.newLine();
        float[] data = lut.data;
        for (int i = 0; i < data.length; i += 3) {
            writer.write(String.format("%.6f %.6f %.6f", data[i], data[i + 1], data[i + 2]));
            writer.newLine();
        }
        writer.flush();
    }

    // ── .blut 格式（二进制） ───────────────────────────────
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
        int headerSize = 32;
        if (buf.remaining() < (headerSize - 4)) {
            throw new IOException("Incomplete .blut header");
        }
        buf.position(headerSize);
        int expectedFloats = size * size * size * 3;
        if (buf.remaining() < expectedFloats * 4) {
            throw new IOException("Not enough data in .blut for LUT size " + size);
        }
        float[] data = new float[expectedFloats];
        for (int i = 0; i < expectedFloats; i++) {
            data[i] = buf.getFloat();
        }
        return new Lut(size, data);
    }

    public static void saveBlut(Lut lut, OutputStream out) throws IOException {
        int floatCount = lut.size * lut.size * lut.size * 3;
        ByteBuffer buf = ByteBuffer.allocate(32 + floatCount * 4);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(lut.size);
        buf.position(32); // 填充至32字节
        for (int i = 0; i < floatCount; i++) {
            buf.putFloat(lut.data[i]);
        }
        out.write(buf.array());
    }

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