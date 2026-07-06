package top.kzre.colorutils.color;

public final class Gray {
    private Gray() {}

    public static double[] gray(double y) {
        return new double[]{y};
    }

    /**
     * RGB -> 灰度值 (ITU‑R BT.709 亮度)
     */
    public static double fromRgb(double[] rgb) {
        return RGB.luminance(rgb);
    }

    /**
     * 灰度值 -> RGB
     */
    public static double[] toRgb(double[] g) {
        double y = g[0];
        return new double[]{y, y, y};
    }
}