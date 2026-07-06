package top.kzre.colorutils.tool;

import java.util.Arrays;
import java.util.Random;

/**
 * 从图像像素中提取主色调（K-Means 聚类简化版，float 精度）。
 * 所有像素为 float[3] 数组，分量 0..1。
 */
public final class Palette {

    private Palette() {}

    /**
     * 简单的 K-Means 聚类，返回 k 个主色调。
     *
     * @param pixels    像素列表，每个为 [r,g,b] (float)
     * @param k         聚类数量
     * @param maxIters  最大迭代次数
     * @return k 个中心颜色 (float[3][])
     */
    public static float[][] extract(float[][] pixels, int k, int maxIters) {
        if (pixels.length == 0 || k <= 0) {
            return new float[0][];
        }
        if (k >= pixels.length) {
            return uniquePixels(pixels);
        }

        // 随机初始化质心
        float[][] centroids = new float[k][3];
        Random rand = new Random();
        for (int i = 0; i < k; i++) {
            centroids[i] = pixels[rand.nextInt(pixels.length)].clone();
        }

        int[] assignments = new int[pixels.length];
        for (int iter = 0; iter < maxIters; iter++) {
            boolean changed = false;
            for (int i = 0; i < pixels.length; i++) {
                int nearest = nearestCentroid(pixels[i], centroids);
                if (assignments[i] != nearest) {
                    assignments[i] = nearest;
                    changed = true;
                }
            }
            if (!changed) break;

            int[] counts = new int[k];
            float[][] sums = new float[k][3];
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
                    centroids[i] = pixels[rand.nextInt(pixels.length)].clone();
                }
            }
        }
        return centroids;
    }

    private static int nearestCentroid(float[] pixel, float[][] centroids) {
        int best = 0;
        float minDist = Float.MAX_VALUE;
        for (int i = 0; i < centroids.length; i++) {
            float d = squaredDistance(pixel, centroids[i]);
            if (d < minDist) {
                minDist = d;
                best = i;
            }
        }
        return best;
    }

    private static float squaredDistance(float[] a, float[] b) {
        float dr = a[0] - b[0];
        float dg = a[1] - b[1];
        float db = a[2] - b[2];
        return dr*dr + dg*dg + db*db;
    }

    private static float[][] uniquePixels(float[][] pixels) {
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        float[][] result = new float[pixels.length][];
        int idx = 0;
        for (float[] p : pixels) {
            String key = Arrays.toString(p);
            if (!set.contains(key)) {
                set.add(key);
                result[idx++] = p;
            }
        }
        return Arrays.copyOf(result, idx);
    }
}