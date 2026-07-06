package top.kzre.colorutils.tool;

import top.kzre.colorutils.MathUtils;
import top.kzre.colorutils.color.HSL;



/**
 * 颜色字符串解析与格式化工具。
 * 支持 HEX、CSS rgb/rgba/hsl 解析，以及格式化为 HEX 和 CSS rgba 字符串。
 */
public final class ColorFormatter {

    private ColorFormatter() {}

    // ── 解析：HEX ──────────────────────────────────────────

    private static int[] hexToInts(String s) {
        String clean = s.replace("#", "");
        int len = clean.length();
        int r, g, b, a = 255;
        switch (len) {
            case 3:
                r = Integer.parseInt(clean.substring(0,1), 16) * 17;
                g = Integer.parseInt(clean.substring(1,2), 16) * 17;
                b = Integer.parseInt(clean.substring(2,3), 16) * 17;
                break;
            case 6:
                r = Integer.parseInt(clean.substring(0,2), 16);
                g = Integer.parseInt(clean.substring(2,4), 16);
                b = Integer.parseInt(clean.substring(4,6), 16);
                break;
            case 8:
                r = Integer.parseInt(clean.substring(0,2), 16);
                g = Integer.parseInt(clean.substring(2,4), 16);
                b = Integer.parseInt(clean.substring(4,6), 16);
                a = Integer.parseInt(clean.substring(6,8), 16);
                break;
            default:
                throw new IllegalArgumentException("Invalid hex color: " + s);
        }
        return new int[]{r, g, b, a};
    }

    /**
     * 解析 HEX 字符串返回 [r, g, b, a] 0-255 整数。
     */
    public static int[] hexToRgbInts(String s) {
        return hexToInts(s);
    }

    /**
     * 解析 HEX 字符串返回 RGBA 向量 0..1。
     */
    public static double[] hexToRgba(String s) {
        int[] ints = hexToInts(s);
        return new double[]{ints[0]/255.0, ints[1]/255.0, ints[2]/255.0, ints[3]/255.0};
    }

    // ── 解析：CSS rgb/rgba ─────────────────────────────────

    private static double[] parseRgbComponents(String s) {
        String inner = s.replaceAll("(?i)(rgb|rgba)\\(|\\)|%", "").replace(" ", "");
        String[] parts = inner.split(",");
        double r = Double.parseDouble(parts[0]) / 255.0;
        double g = Double.parseDouble(parts[1]) / 255.0;
        double b = Double.parseDouble(parts[2]) / 255.0;
        double a = (parts.length == 4) ? Double.parseDouble(parts[3]) : 1.0;
        return new double[]{r, g, b, a};
    }

    // ── 解析：CSS hsl ──────────────────────────────────────

    private static double[] parseHslComponents(String s) {
        String inner = s.replaceAll("(?i)hsl\\(|\\)|%", "").replace(" ", "");
        String[] parts = inner.split(",");
        double h = Double.parseDouble(parts[0]);
        double sat = Double.parseDouble(parts[1]) / 100.0;
        double light = Double.parseDouble(parts[2]) / 100.0;
        double a = (parts.length == 4) ? Double.parseDouble(parts[3]) : 1.0;
        double[] rgb = HSL.toRgb(new double[]{h, sat, light});
        return new double[]{rgb[0], rgb[1], rgb[2], a};
    }

    /**
     * 解析 CSS 颜色字符串（rgb/rgba/hsl），返回 RGBA 向量 0..1。
     */
    public static double[] parseCss(String s) {
        String lower = s.toLowerCase();
        if (lower.startsWith("rgb(") || lower.startsWith("rgba(")) {
            return parseRgbComponents(s);
        } else if (lower.startsWith("hsl(")) {
            return parseHslComponents(s);
        } else {
            throw new IllegalArgumentException("Unsupported CSS color format: " + s);
        }
    }

    // ── 统一解析入口 ─────────────────────────────────────

    /**
     * 解析任意颜色字符串（HEX 或 CSS rgb/rgba/hsl），返回 RGBA 向量 0..1。
     */
    public static double[] parse(String s) {
        if (s.startsWith("#")) {
            return hexToRgba(s);
        } else {
            return parseCss(s);
        }
    }

    // ── 格式化输出 ────────────────────────────────────────

    private static int toByte(double c) {
        return (int) Math.round(255.0 * MathUtils.clamp01(c));
    }

    /**
     * 输出 HEX 字符串，如 "#ff0066"。
     * @param rgb    RGB 或 RGBA 数组
     * @param includeAlpha 是否包含 alpha 通道
     * @return HEX 字符串
     */
    public static String toHex(double[] rgb, boolean includeAlpha) {
        int r = toByte(rgb[0]);
        int g = toByte(rgb[1]);
        int b = toByte(rgb[2]);
        int a = includeAlpha ? toByte(rgb.length > 3 ? rgb[3] : 1.0) : 255;
        if (includeAlpha) {
            return String.format("#%02x%02x%02x%02x", r, g, b, a);
        } else {
            return String.format("#%02x%02x%02x", r, g, b);
        }
    }

    /**
     * 输出 HEX 字符串（不带 alpha）。
     */
    public static String toHex(double[] rgb) {
        return toHex(rgb, false);
    }

    /**
     * 输出 CSS rgba() 格式字符串。
     */
    public static String toRgbaString(double[] rgba) {
        int r = toByte(rgba[0]);
        int g = toByte(rgba[1]);
        int b = toByte(rgba[2]);
        double a = rgba.length > 3 ? rgba[3] : 1.0;
        return String.format("rgba(%d,%d,%d,%.2f)", r, g, b, a);
    }
}