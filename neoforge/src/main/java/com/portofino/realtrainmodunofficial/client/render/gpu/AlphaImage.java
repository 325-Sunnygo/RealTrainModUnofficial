package com.portofino.realtrainmodunofficial.client.render.gpu;

/** 画像の α の分類 */
final class AlphaImage {
    private static final int TILE = 3;
    private final int width, height, tilesX;
    private final byte[] texels, tiles;
    final int all;

    AlphaImage(int width, int height, int[] pixels) {
        this.width = width;
        this.height = height;
        tilesX = (width + 7) >> TILE;
        texels = new byte[width * height];
        tiles = new byte[tilesX * ((height + 7) >> TILE)];
        int combined = 0;
        for (int y = 0; y < height; y++) {
            int row = y * width, tileRow = (y >> TILE) * tilesX;
            for (int x = 0; x < width; x++) {
                int alpha = pixels[row + x] >>> 24;
                byte kind = (byte) (alpha == 255 ? AlphaTest.FULL : alpha > 25 ? AlphaTest.MIDDLE : AlphaTest.LOW);
                texels[row + x] = kind;
                tiles[tileRow + (x >> TILE)] |= kind;
                combined |= kind;
            }
        }
        all = combined;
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
                if (rows && tx << TILE >= x0 && (tx << TILE) + 7 <= x1) {
                    found |= tile;
                } else {
                    int endY = Math.min(y1, (ty << TILE) + 7), endX = Math.min(x1, (tx << TILE) + 7);
                    for (int y = Math.max(y0, ty << TILE); y <= endY; y++)
                        for (int x = Math.max(x0, tx << TILE); x <= endX; x++) found |= texels[y * width + x];
                }
                if (found == all) return found;
            }
        }
        return found;
    }
}
