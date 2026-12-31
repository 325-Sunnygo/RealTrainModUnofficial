package jp.ngt.rtm.entity.train.util;

import jp.kaiz.kaizpatch.rtm.rail.util.RailMapSection;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailMapBasic;
import jp.ngt.rtm.rail.util.RailMapSwitch;

/** 台車の位置探し。結果は本家の総当たりと同じ */
public final class LegacyBogieSearch {
    /** 1 目盛りの上限 (平均の倍率) */
    private static final double STEP_MARGIN = 4.0D;
    private static final int COARSE = 32;

    private LegacyBogieSearch() {}

    /** 間隔の分からない線形は総当たり */
    private static boolean evenlySpaced(RailMap map) {
        RailMap base = map instanceof RailMapSection section ? section.source : map;
        return base.getClass() == RailMapBasic.class || base.getClass() == RailMapSwitch.class;
    }

    private static void point(RailMap map, boolean fast, int split, int index, double[] out) {
        if (!fast) {
            double[] point = map.getRailPos(split, index);
            out[0] = point[0];
            out[1] = point[1];
        } else if (map instanceof RailMapSection section) {
            section.source.getRailPos(section.sourceRatio(split <= 0 ? 0.0D : (double) index / split), out);
        } else {
            ((RailMapBasic) map).getRailPos(split == 0 ? 0.0D : (double) index / (double) split, out);
        }
    }

    /** 前の台車から length 離れた点 */
    public static int trailingIndex(RailMap map, int split, int min, int max, double y, double[] front, double length) {
        double dy = y - front[1];
        return search(map, split, min, max, front[0], front[2], dy * dy, length * length, min);
    }

    /** (x, z) に近い点 */
    public static int nearestIndex(RailMap map, int split, int min, int max, int fallback, double x, double z) {
        return search(map, split, min, max, x, z, 0.0D, 0.0D, fallback);
    }

    private static int search(RailMap map, int split, int min, int max, double x, double z, double dy2, double len2, int fallback) {
        boolean fast = split > 0 && max - min > COARSE && evenlySpaced(map);
        double step = fast ? map.getLength() / split * STEP_MARGIN : 0.0D;
        double[] point = new double[2];
        int best = fallback;
        double error = Double.POSITIVE_INFINITY;
        if (fast) {
            // 粗く探して半分ずつ詰める
            int width = Math.max(1, (max - min) / 8);
            for (int i = min; i <= max; i += width) {
                double e = error(map, split, i, x, z, dy2, len2, point);
                if (e < error) {
                    error = e;
                    best = i;
                }
            }
            for (width /= 2; width > 0; width /= 2) {
                int center = best;
                for (int i = center - width; i <= center + width; i += 2 * width) {
                    if (i >= min && i <= max) {
                        double e = error(map, split, i, x, z, dy2, len2, point);
                        if (e < error) {
                            error = e;
                            best = i;
                        }
                    }
                }
            }
        }
        for (int i = min; i <= max; ) {
            point(map, fast, split, i, point);
            double dx = point[1] - x, dz = point[0] - z;
            double candidate = Math.abs(dx * dx + dy2 + dz * dz - len2);
            if (candidate < error || candidate == error && i < best) {
                error = candidate;
                best = i;
            }
            int skip = 1;
            if (fast) {
                // 届かない点は飛ばす
                double distance = Math.sqrt(dx * dx + dz * dz);
                double far = Math.sqrt(Math.max(0.0D, len2 - dy2 + error));
                double near = Math.sqrt(Math.max(0.0D, len2 - dy2 - error));
                skip = Math.max(1, (int) (Math.max(distance - far, near - distance) / step));
            }
            i += skip;
        }
        return best;
    }

    private static double error(RailMap map, int split, int i, double x, double z, double dy2, double len2, double[] point) {
        point(map, true, split, i, point);
        double dx = point[1] - x, dz = point[0] - z;
        return Math.abs(dx * dx + dy2 + dz * dz - len2);
    }
}
