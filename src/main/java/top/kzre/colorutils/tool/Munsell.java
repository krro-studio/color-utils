package top.kzre.colorutils.tool;

import top.kzre.colorutils.color.OKLCh;

/**
 * 基于 OKLCh 的简化 Munsell 颜色名称查找。
 * 利用感知均匀的色相角映射到 Munsell 40 色相环，
 * 并根据明度和彩度生成描述性名称。
 */
public final class Munsell {

    private Munsell() {}

    // Munsell 40 色相环名称（标准顺序）
    private static final String[] MUNSELL_HUES = {
            "10RP", "5R", "10R", "5YR", "10YR", "5Y", "10Y", "5GY", "10GY",
            "5G", "10G", "5BG", "10BG", "5B", "10B", "5PB", "10PB", "5P", "10P", "5RP",
            // 重复前半部分以覆盖完整 360 度（共 40 项）
            "10RP", "5R", "10R", "5YR", "10YR", "5Y", "10Y", "5GY", "10GY",
            "5G", "10G", "5BG", "10BG", "5B", "10B", "5PB", "10PB", "5P", "10P", "5RP"
    };

    /** 色相偏移量 (360.0/80.0) */
    private static final double HUE_OFFSET = 360.0 / 80.0;
    /** 色相步长 (360.0/40.0) */
    private static final double HUE_STEP = 360.0 / 40.0;

    /**
     * 根据 sRGB 颜色返回最接近的 Munsell 色相和近似描述（基于 OKLCh）。
     * @param rgb sRGB 颜色数组 [r,g,b]，分量 0..1
     * @return Munsell 风格的描述字符串
     */
    public static String rgbToMunsellName(double[] rgb) {
        double[] oklch = OKLCh.fromRgb(rgb);
        double L = oklch[0];
        double C = oklch[1];
        double h = oklch[2];

        // 彩度极低 → 中性色
        if (C < 0.03) {
            if (L < 0.25) {
                return "Neutral Black";
            } else if (L < 0.5) {
                return "Neutral Dark Gray";
            } else if (L < 0.75) {
                return "Neutral Light Gray";
            } else {
                return "Neutral White";
            }
        }

        // 有彩色部分：计算色相索引
        int hueIdx = Math.floorMod((int) Math.floor((h + HUE_OFFSET) / HUE_STEP), 40);
        String hueName = MUNSELL_HUES[hueIdx];

        // 明度描述
        String valueDesc;
        if (L < 0.25) {
            valueDesc = "Dark";
        } else if (L < 0.5) {
            valueDesc = "Medium";
        } else if (L < 0.75) {
            valueDesc = "Light";
        } else {
            valueDesc = "Pale";
        }

        // 彩度描述
        String chromaDesc;
        if (C < 0.1) {
            chromaDesc = "Greyish";
        } else if (C < 0.2) {
            chromaDesc = "Moderate";
        } else if (C < 0.3) {
            chromaDesc = "Strong";
        } else {
            chromaDesc = "Vivid";
        }

        return valueDesc + " " + chromaDesc + " " + hueName;
    }
}