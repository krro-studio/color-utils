package top.kzre.colorutils;

import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class TiledCanvasPool {
    private static final ConcurrentLinkedQueue<TiledCanvas> pool = new ConcurrentLinkedQueue<>();

    private TiledCanvasPool() {}

    public static void preCreate(int count, int width, int height, int tileSize) {
        for (int i = 0; i < count; i++) {
            TiledCanvas canvas = new TiledCanvas();
            canvas.set(width, height, tileSize, new HashMap<>());
            pool.offer(canvas);
        }
    }

    public static TiledCanvas borrowCanvas(int width, int height, int tileSize) {
        TiledCanvas canvas = pool.poll();
        if (canvas == null) {
            canvas = new TiledCanvas();
        }
        // 直接使用 set 方法重新配置，内部会自动替换 tiles 引用（旧引用被丢弃）
        canvas.set(width, height, tileSize, new HashMap<>());
        return canvas;
    }

    public static void returnCanvas(TiledCanvas canvas) {
        if (canvas != null) {
            canvas.set(0, 0, 0, new HashMap<>());
            pool.offer(canvas);
        }
    }

    public static int poolSize() {
        return pool.size();
    }
}