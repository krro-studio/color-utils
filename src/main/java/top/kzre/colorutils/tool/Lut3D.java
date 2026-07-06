package top.kzre.colorutils.tool;

import top.kzre.colorutils.MathUtils;

/**
 * 3D LUT 数据结构与核心操作。
 * 数据存储为展开的 double 数组，索引公式： idx = r + size * (g + size * b) 。
 * 提供三线性插值、四面体插值、生成、合并、缩放、应用至颜色/图像等功能。
 */
public final class Lut3D {

    private Lut3D() {}

    /**
     * LUT 数据载体。size 为单维度大小，data 为展平的 RGB 三元组序列。
     */
    public static class Lut {
        public final int size;
        public final double[] data; // 长度 = size * size * size * 3

        public Lut(int size, double[] data) {
            if (size < 2) throw new IllegalArgumentException("LUT size must be at least 2");
            if (data.length != size * size * size * 3)
                throw new IllegalArgumentException("Data length does not match size");
            this.size = size;
            this.data = data;
        }
    }

    // ── 索引计算 ─────────────────────────────────────────────
    private static int idx(int size, int r, int g, int b) {
        return (r + size * (g + size * b)) * 3;
    }

    private static void getColor(Lut lut, int r, int g, int b, double[] out) {
        int base = idx(lut.size, r, g, b);
        out[0] = lut.data[base];
        out[1] = lut.data[base + 1];
        out[2] = lut.data[base + 2];
    }

    // ── 三线性插值 ──────────────────────────────────────────
    /**
     * 对单个颜色 [r,g,b] (0..1) 应用三线性插值。
     * @param lut LUT 对象
     * @param color 输入 RGB 数组，分量 0..1
     * @return 插值结果 [r,g,b]
     */
    public static double[] trilinearInterpolate(Lut lut, double[] color) {
        double r = MathUtils.clamp01(color[0]) * (lut.size - 1);
        double g = MathUtils.clamp01(color[1]) * (lut.size - 1);
        double b = MathUtils.clamp01(color[2]) * (lut.size - 1);
        int r0 = (int) Math.floor(r), r1 = Math.min(r0 + 1, lut.size - 1);
        int g0 = (int) Math.floor(g), g1 = Math.min(g0 + 1, lut.size - 1);
        int b0 = (int) Math.floor(b), b1 = Math.min(b0 + 1, lut.size - 1);
        double dr = r - r0, dg = g - g0, db = b - b0;

        double[] c000 = new double[3], c001 = new double[3], c010 = new double[3], c011 = new double[3];
        double[] c100 = new double[3], c101 = new double[3], c110 = new double[3], c111 = new double[3];
        getColor(lut, r0, g0, b0, c000); getColor(lut, r0, g0, b1, c001);
        getColor(lut, r0, g1, b0, c010); getColor(lut, r0, g1, b1, c011);
        getColor(lut, r1, g0, b0, c100); getColor(lut, r1, g0, b1, c101);
        getColor(lut, r1, g1, b0, c110); getColor(lut, r1, g1, b1, c111);

        // 在 r 方向插值
        double[] c00 = lerp3(c000, c100, dr);
        double[] c01 = lerp3(c001, c101, dr);
        double[] c10 = lerp3(c010, c110, dr);
        double[] c11 = lerp3(c011, c111, dr);
        // 在 g 方向插值
        double[] c0 = lerp3(c00, c10, dg);
        double[] c1 = lerp3(c01, c11, dg);
        // 在 b 方向插值
        double[] result = lerp3(c0, c1, db);
        // 钳制（虽然在值域内，但保险起见）
        return new double[]{
                MathUtils.clamp01(result[0]),
                MathUtils.clamp01(result[1]),
                MathUtils.clamp01(result[2])
        };
    }

    private static double[] lerp3(double[] a, double[] b, double t) {
        return new double[]{
                MathUtils.lerp(a[0], b[0], t),
                MathUtils.lerp(a[1], b[1], t),
                MathUtils.lerp(a[2], b[2], t)
        };
    }

    // ── 四面体插值 ──────────────────────────────────────────
    /**
     * 对单个颜色应用四面体插值（精度高于三线性）。
     */
    public static double[] tetrahedralInterpolate(Lut lut, double[] color) {
        double r = MathUtils.clamp01(color[0]) * (lut.size - 1);
        double g = MathUtils.clamp01(color[1]) * (lut.size - 1);
        double b = MathUtils.clamp01(color[2]) * (lut.size - 1);
        int r0 = (int) Math.floor(r), r1 = Math.min(r0 + 1, lut.size - 1);
        int g0 = (int) Math.floor(g), g1 = Math.min(g0 + 1, lut.size - 1);
        int b0 = (int) Math.floor(b), b1 = Math.min(b0 + 1, lut.size - 1);
        double dr = r - r0, dg = g - g0, db = b - b0;

        // 选择四面体并进行插值
        if (dr >= dg && dg >= db) {
            // T1: 000 -> 100 -> 110 -> 111
            double[] c000 = new double[3], c100 = new double[3], c110 = new double[3], c111 = new double[3];
            getColor(lut, r0, g0, b0, c000);
            getColor(lut, r1, g0, b0, c100);
            getColor(lut, r1, g1, b0, c110);
            getColor(lut, r1, g1, b1, c111);
            return clampResult(new double[]{
                    c000[0] + dr * (c100[0] - c000[0]) + dg * (c110[0] - c100[0]) + db * (c111[0] - c110[0]),
                    c000[1] + dr * (c100[1] - c000[1]) + dg * (c110[1] - c100[1]) + db * (c111[1] - c110[1]),
                    c000[2] + dr * (c100[2] - c000[2]) + dg * (c110[2] - c100[2]) + db * (c111[2] - c110[2])
            });
        } else if (dr >= db && db > dg) {
            // T2: 000 -> 100 -> 101 -> 111
            double[] c000 = new double[3], c100 = new double[3], c101 = new double[3], c111 = new double[3];
            getColor(lut, r0, g0, b0, c000);
            getColor(lut, r1, g0, b0, c100);
            getColor(lut, r1, g0, b1, c101);
            getColor(lut, r1, g1, b1, c111);
            return clampResult(new double[]{
                    c000[0] + dr * (c100[0] - c000[0]) + db * (c101[0] - c100[0]) + dg * (c111[0] - c101[0]),
                    c000[1] + dr * (c100[1] - c000[1]) + db * (c101[1] - c100[1]) + dg * (c111[1] - c101[1]),
                    c000[2] + dr * (c100[2] - c000[2]) + db * (c101[2] - c100[2]) + dg * (c111[2] - c101[2])
            });
        } else if (db >= dr && dr > dg) {
            // T3: 000 -> 001 -> 101 -> 111
            double[] c000 = new double[3], c001 = new double[3], c101 = new double[3], c111 = new double[3];
            getColor(lut, r0, g0, b0, c000);
            getColor(lut, r0, g0, b1, c001);
            getColor(lut, r1, g0, b1, c101);
            getColor(lut, r1, g1, b1, c111);
            return clampResult(new double[]{
                    c000[0] + db * (c001[0] - c000[0]) + dr * (c101[0] - c001[0]) + dg * (c111[0] - c101[0]),
                    c000[1] + db * (c001[1] - c000[1]) + dr * (c101[1] - c001[1]) + dg * (c111[1] - c101[1]),
                    c000[2] + db * (c001[2] - c000[2]) + dr * (c101[2] - c001[2]) + dg * (c111[2] - c101[2])
            });
        } else if (db >= dg && dg >= dr) {
            // T4: 000 -> 001 -> 011 -> 111
            double[] c000 = new double[3], c001 = new double[3], c011 = new double[3], c111 = new double[3];
            getColor(lut, r0, g0, b0, c000);
            getColor(lut, r0, g0, b1, c001);
            getColor(lut, r0, g1, b1, c011);
            getColor(lut, r1, g1, b1, c111);
            return clampResult(new double[]{
                    c000[0] + db * (c001[0] - c000[0]) + dg * (c011[0] - c001[0]) + dr * (c111[0] - c011[0]),
                    c000[1] + db * (c001[1] - c000[1]) + dg * (c011[1] - c001[1]) + dr * (c111[1] - c011[1]),
                    c000[2] + db * (c001[2] - c000[2]) + dg * (c011[2] - c001[2]) + dr * (c111[2] - c011[2])
            });
        } else if (dg >= dr && dr >= db) {
            // T5: 000 -> 010 -> 110 -> 111
            double[] c000 = new double[3], c010 = new double[3], c110 = new double[3], c111 = new double[3];
            getColor(lut, r0, g0, b0, c000);
            getColor(lut, r0, g1, b0, c010);
            getColor(lut, r1, g1, b0, c110);
            getColor(lut, r1, g1, b1, c111);
            return clampResult(new double[]{
                    c000[0] + dg * (c010[0] - c000[0]) + dr * (c110[0] - c010[0]) + db * (c111[0] - c110[0]),
                    c000[1] + dg * (c010[1] - c000[1]) + dr * (c110[1] - c010[1]) + db * (c111[1] - c110[1]),
                    c000[2] + dg * (c010[2] - c000[2]) + dr * (c110[2] - c010[2]) + db * (c111[2] - c110[2])
            });
        } else { // dg >= db >= dr
            // T6: 000 -> 010 -> 011 -> 111
            double[] c000 = new double[3], c010 = new double[3], c011 = new double[3], c111 = new double[3];
            getColor(lut, r0, g0, b0, c000);
            getColor(lut, r0, g1, b0, c010);
            getColor(lut, r0, g1, b1, c011);
            getColor(lut, r1, g1, b1, c111);
            return clampResult(new double[]{
                    c000[0] + dg * (c010[0] - c000[0]) + db * (c011[0] - c010[0]) + dr * (c111[0] - c011[0]),
                    c000[1] + dg * (c010[1] - c000[1]) + db * (c011[1] - c010[1]) + dr * (c111[1] - c011[1]),
                    c000[2] + dg * (c010[2] - c000[2]) + db * (c011[2] - c010[2]) + dr * (c111[2] - c011[2])
            });
        }
    }

    private static double[] clampResult(double[] raw) {
        for (int i = 0; i < 3; i++) {
            raw[i] = MathUtils.clamp01(raw[i]);
        }
        return raw;
    }

    // ── 从变换函数生成 LUT ─────────────────────────────────
    /**
     * 根据颜色变换函数 f (fn [r,g,b] -> [r',g',b']) 生成大小为 size 的 3D LUT。
     */
    public static Lut generate(int size, ColorTransform transform) {
        double[] data = new double[size * size * size * 3];
        int index = 0;
        double maxVal = size - 1;
        for (int b = 0; b < size; b++) {
            double bIn = b / maxVal;
            for (int g = 0; g < size; g++) {
                double gIn = g / maxVal;
                for (int r = 0; r < size; r++) {
                    double rIn = r / maxVal;
                    double[] out = transform.apply(rIn, gIn, bIn);
                    data[index++] = out[0];
                    data[index++] = out[1];
                    data[index++] = out[2];
                }
            }
        }
        return new Lut(size, data);
    }

    /**
     * 颜色变换函数式接口。
     */
    @FunctionalInterface
    public interface ColorTransform {
        double[] apply(double r, double g, double b);
    }

    // ── 合并两个 LUT ─────────────────────────────────────
    /**
     * 合并两个 LUT 为一个新的 LUT，效果相当于先应用 lut1 再应用 lut2。
     * 新 LUT 的尺寸取两者中的较大值。
     */
    public static Lut merge(Lut lut1, Lut lut2) {
        int newSize = Math.max(lut1.size, lut2.size);
        return generate(newSize, (r, g, b) -> {
            double[] c1 = trilinearInterpolate(lut1, new double[]{r, g, b});
            return trilinearInterpolate(lut2, c1);
        });
    }

    // ── 缩放 LUT ──────────────────────────────────────────
    /**
     * 将 LUT 缩放到新的尺寸。
     */
    public static Lut scaleTo(Lut lut, int newSize) {
        return generate(newSize, (r, g, b) ->
                trilinearInterpolate(lut, new double[]{r, g, b})
        );
    }

    // ── 应用 LUT 到单个颜色 ──────────────────────────────
    /**
     * 应用 LUT 到颜色，默认使用三线性插值。
     */
    public static double[] apply(Lut lut, double[] color) {
        return trilinearInterpolate(lut, color);
    }

    /**
     * 应用 LUT 到颜色，可指定插值模式： "trilinear" 或 "tetrahedral"。
     */
    public static double[] apply(Lut lut, double[] color, String mode) {
        switch (mode) {
            case "trilinear":
                return trilinearInterpolate(lut, color);
            case "tetrahedral":
                return tetrahedralInterpolate(lut, color);
            default:
                throw new IllegalArgumentException("Unknown interpolation mode: " + mode);
        }
    }

    // ── 应用 LUT 到 BufferedImage ────────────────────────
    /**
     * 将 LUT 应用到 BufferedImage 上（原地创建新图像）。
     * 只支持 TYPE_INT_RGB 或类似的 8-bit/通道类型。
     */
    public static java.awt.image.BufferedImage applyToImage(Lut lut, java.awt.image.BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        java.awt.image.BufferedImage dst = new java.awt.image.BufferedImage(w, h, src.getType());
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                double r = ((argb >> 16) & 0xFF) / 255.0;
                double g = ((argb >> 8) & 0xFF) / 255.0;
                double b = (argb & 0xFF) / 255.0;
                double[] out = trilinearInterpolate(lut, new double[]{r, g, b});
                int ri = (int) Math.round(out[0] * 255.0);
                int gi = (int) Math.round(out[1] * 255.0);
                int bi = (int) Math.round(out[2] * 255.0);
                ri = Math.min(255, Math.max(0, ri));
                gi = Math.min(255, Math.max(0, gi));
                bi = Math.min(255, Math.max(0, bi));
                int outRgb = (ri << 16) | (gi << 8) | bi;
                dst.setRGB(x, y, outRgb);
            }
        }
        return dst;
    }
}