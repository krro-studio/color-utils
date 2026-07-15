package top.kzre.colorutils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public final class TiledCanvas {
    private int width;
    private int height;
    private int tileSize;
    private Map<String, float[]> tiles;



    // ── 功能性方法 ───────────────────────────────────────
    public static String tileKey(int tx, int ty) {
        return tx + "," + ty;
    }

    public float[] getTile(int tx, int ty) {
        return tiles.get(tileKey(tx, ty));
    }

    public float[] ensureTile(int tx, int ty) {
        String key = tileKey(tx, ty);
        return tiles.computeIfAbsent(key, k -> new float[tileSize * tileSize * 4]);
    }

    public int getTilesX() {
        return (width + tileSize - 1) / tileSize;
    }

    public int getTilesY() {
        return (height + tileSize - 1) / tileSize;
    }

    public void set(int width, int height, int tileSize, Map<String, float[]> tiles) {
        this.width = width;
        this.height = height;
        this.tileSize = tileSize;
        this.tiles = tiles;
    }

    // ── 四向扩容 ─────────────────────────────────────────
    private int maxTileX() {
        int max = -1;
        for (String key : tiles.keySet()) {
            int tx = Integer.parseInt(key.substring(0, key.indexOf(',')));
            if (tx > max) max = tx;
        }
        return max;
    }

    private int maxTileY() {
        int max = -1;
        for (String key : tiles.keySet()) {
            int ty = Integer.parseInt(key.substring(key.indexOf(',') + 1));
            if (ty > max) max = ty;
        }
        return max;
    }

    /** 底部增加一行 tile */
    public void expandDown() {
        height += tileSize;
        // tile 坐标无需变化，新行将在需要时按需创建
    }

    /** 顶部增加一行 tile，原有 tile 向下平移 */
    public void expandUp() {
        height += tileSize;
        Map<String, float[]> newTiles = new HashMap<>();
        for (Map.Entry<String, float[]> entry : tiles.entrySet()) {
            String[] parts = entry.getKey().split(",");
            int tx = Integer.parseInt(parts[0]);
            int ty = Integer.parseInt(parts[1]);
            newTiles.put(tileKey(tx, ty + 1), entry.getValue());
        }
        this.tiles = newTiles;
    }

    /** 右侧增加一列 tile */
    public void expandRight() {
        width += tileSize;
        // tile 坐标无需变化
    }

    /** 左侧增加一列 tile，原有 tile 向右平移 */
    public void expandLeft() {
        width += tileSize;
        Map<String, float[]> newTiles = new HashMap<>();
        for (Map.Entry<String, float[]> entry : tiles.entrySet()) {
            String[] parts = entry.getKey().split(",");
            int tx = Integer.parseInt(parts[0]);
            int ty = Integer.parseInt(parts[1]);
            newTiles.put(tileKey(tx + 1, ty), entry.getValue());
        }
        this.tiles = newTiles;
    }
}