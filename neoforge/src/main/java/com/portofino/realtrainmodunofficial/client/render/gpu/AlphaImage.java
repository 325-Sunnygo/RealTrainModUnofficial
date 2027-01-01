package com.portofino.realtrainmodunofficial.client.render.gpu;

/** 画像の α の分類 */
final class AlphaImage {
    private static final int TILE = 3, SIDE = 1 << TILE, AREA = SIDE * SIDE;
    private final int width, height, tilesX;
    /** タイルにある種類 */
    private final byte[] tiles;
    /** 種類が混ざるタイルの画素。1 種類のタイルは持たない */
    private final byte[] texels;
    /** タイル → texels の位置。混ざらなければ -1 */
    private final int[] mixed;
    final int all;

    AlphaImage(int width, int height, int[] pixels) {
        this.width = width;
        this.height = height;
        tilesX = (width + SIDE - 1) >> TILE;
        tiles = new byte[tilesX * ((height + SIDE - 1) >> TILE)];
        int combined = 0;
        for (int y = 0; y < height; y++) {
            int row = y * width, tileRow = (y >> TILE) * tilesX;
            for (int x = 0; x < width; x++) {
                byte kind = kind(pixels[row + x]);
                tiles[tileRow + (x >> TILE)] |= kind;
                combined |= kind;
            }
        }
        all = combined;
        mixed = new int[tiles.length];
        int count = 0;
        for (int tile = 0; tile < tiles.length; tile++) mixed[tile] = Integer.bitCount(tiles[tile]) > 1 ? count++ * AREA : -1;
        texels = new byte[count * AREA];
        for (int tile = 0; tile < tiles.length; tile++) {
            if (mixed[tile] < 0) continue;
            int left = tile % tilesX << TILE, top = tile / tilesX << TILE;
            for (int y = top; y < Math.min(top + SIDE, height); y++)
                for (int x = left; x < Math.min(left + SIDE, width); x++)
                    texels[mixed[tile] + (y - top << TILE) + x - left] = kind(pixels[y * width + x]);
        }
    }

    private static byte kind(int pixel) {
        int alpha = pixel >>> 24;
        return (byte) (alpha == 255 ? AlphaTest.FULL : alpha > 25 ? AlphaTest.MIDDLE : AlphaTest.LOW);
    }

    /** 範囲の中にある α の種類 */
    int under(float minU, float minV, float maxU, float maxV) {
        if (Integer.bitCount(all) == 1) return all;
        if (!(maxU - minU < 1024 && maxV - minV < 1024 && Math.abs(minU) < 4096 && Math.abs(minV) < 4096)) return all;
        // 辺に触れるだけの画素は数えない
        int x0 = (int) Math.floor(minU * (double) width + .01), x1 = (int) Math.ceil(maxU * (double) width - .01) - 1;
        int y0 = (int) Math.floor(minV * (double) height + .01), y1 = (int) Math.ceil(maxV * (double) height - .01) - 1;
        x1 = Math.max(x0, x1);
        y1 = Math.max(y0, y1);
        if (x1 - x0 + 1 >= width) { x0 = 0; x1 = width - 1; }
        if (y1 - y0 + 1 >= height) { y0 = 0; y1 = height - 1; }
        int shiftX = Math.floorMod(x0, width) - x0, shiftY = Math.floorMod(y0, height) - y0;
        x0 += shiftX; x1 += shiftX; y0 += shiftY; y1 += shiftY;
        int found = box(x0, y0, Math.min(x1, width - 1), Math.min(y1, height - 1));
        if (x1 >= width) found |= box(0, y0, x1 - width, Math.min(y1, height - 1));
        if (y1 >= height) found |= box(x0, 0, Math.min(x1, width - 1), y1 - height);
        if (x1 >= width && y1 >= height) found |= box(0, 0, x1 - width, y1 - height);
        return found;
    }

    private int box(int x0, int y0, int x1, int y1) {
        int found = 0;
        for (int ty = y0 >> TILE; ty <= y1 >> TILE; ty++) {
            boolean rows = ty << TILE >= y0 && (ty << TILE) + 7 <= y1;
            for (int tx = x0 >> TILE; tx <= x1 >> TILE; tx++) {
                int tile = tiles[ty * tilesX + tx];
                if ((found | tile) == found) continue;
                int block = mixed[ty * tilesX + tx];
                if (block < 0 || rows && tx << TILE >= x0 && (tx << TILE) + 7 <= x1) {
                    found |= tile;
                } else {
                    int top = ty << TILE, left = tx << TILE, endY = Math.min(y1, top + 7), endX = Math.min(x1, left + 7);
                    for (int y = Math.max(y0, top); y <= endY; y++)
                        for (int x = Math.max(x0, left); x <= endX; x++) found |= texels[block + (y - top << TILE) + x - left];
                }
                if (found == all) return found;
            }
        }
        return found;
    }
}
