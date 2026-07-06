package top.kzre.colorutils.tool;

import java.util.Arrays;
import java.util.Random;

/**
 * 从图像像素中提取主色调（K-Means 聚类简化版）。
 * 所有像素为 double[3] 数组，分量 0..1。
 */
public final class Palette {

    private Palette() {}

    /**
     * 简单的 K-Means 聚类，返回 k 个主色调。
     *
     * @param pixels    像素列表，每个为 [r,g,b]
     * @param k         聚类数量
     * @param maxIters  最大迭代次数
     * @return k 个中心颜色
     */
    public static double[][] extract(double[][] pixels, int k, int maxIters) {
        if (pixels.length == 0 || k <= 0) {
            return new double[0][];
        }
        if (k >= pixels.length) {
            // 如果 k 不小于像素数，直接返回去重后的像素
            return uniquePixels(pixels);
        }

        // 随机初始化质心
        double[][] centroids = new double[k][3];
        Random rand = new Random();
        for (int i = 0; i < k; i++) {
            centroids[i] = pixels[rand.nextInt(pixels.length)].clone();
        }

        int[] assignments = new int[pixels.length];
        for (int iter = 0; iter < maxIters; iter++) {
            // 分配像素到最近的质心
            boolean changed = false;
            for (int i = 0; i < pixels.length; i++) {
                int nearest = nearestCentroid(pixels[i], centroids);
                if (assignments[i] != nearest) {
                    assignments[i] = nearest;
                    changed = true;
                }
            }
            if (!changed) break;

            // 更新质心
            int[] counts = new int[k];
            double[][] sums = new double[k][3];
            for (int i = 0; i < pixels.length; i++) {
                int cluster = assignments[i];
                counts[cluster]++;
                for (int j = 0; j < 3; j++) {
                    sums[cluster][j] += pixels[i][j];
                }
            }
            for (int i = 0; i < k; i++) {
                if (counts[i] > 0) {
                    for (int j = 0; j < 3; j++) {
                        centroids[i][j] = sums[i][j] / counts[i];
                    }
                } else {
                    // 如果某质心无像素，重新随机初始化
                    centroids[i] = pixels[rand.nextInt(pixels.length)].clone();
                }
            }
        }
        return centroids;
    }

    private static int nearestCentroid(double[] pixel, double[][] centroids) {
        int best = 0;
        double minDist = Double.MAX_VALUE;
        for (int i = 0; i < centroids.length; i++) {
            double d = squaredDistance(pixel, centroids[i]);
            if (d < minDist) {
                minDist = d;
                best = i;
            }
        }
        return best;
    }

    private static double squaredDistance(double[] a, double[] b) {
        double dr = a[0] - b[0];
        double dg = a[1] - b[1];
        double db = a[2] - b[2];
        return dr*dr + dg*dg + db*db;
    }

    private static double[][] uniquePixels(double[][] pixels) {
        // 简单去重（保留顺序）
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        double[][] result = new double[pixels.length][];
        int idx = 0;
        for (double[] p : pixels) {
            String key = Arrays.toString(p);
            if (!set.contains(key)) {
                set.add(key);
                result[idx++] = p;
            }
        }
        return Arrays.copyOf(result, idx);
    }
}