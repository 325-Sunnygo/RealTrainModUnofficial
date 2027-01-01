package jp.apple.appleextended.ats;

import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore;
import jp.ngt.rtm.rail.util.Point;
import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * 進む先のレールで、信号の値を持つ最初の物
 *
 * @param distance 列車の中心から [m]
 */
record NextSignal(BlockPos rail, int level, double distance) {
    private static final int MAX_RAILS = 256;
    /** 端の隣を見る距離 */
    private static final double STEP = 0.5D;
    private static final double TOLERANCE = 0.1D;

    /** dx, dz は進む向き。無ければ null */
    static NextSignal find(EntityTrainBase train, double dx, double dz, double range) {
        Level level = train.level();
        double half = train.getConfig().trainDistance;
        EntityBogie bogie = leading(train, dx, dz);
        TileEntityLargeRailBase rail = bogie == null ? null : railAt(level, bogie.getX(), bogie.getY(), bogie.getZ());
        TileEntityLargeRailCore core = rail == null ? null : rail.getRailCore();
        RailMap map = core == null ? null : rail.getRailMap(bogie);
        if (map == null) {
            return null;
        }
        int split = split(map);
        int index = map.getNearlestPoint(split, bogie.getX(), bogie.getZ());
        double yaw = map.getRailYaw(split, index) * Mth.DEG_TO_RAD;
        boolean toEnd = Math.sin(yaw) * dx + Math.cos(yaw) * dz >= 0.0D;
        double distance = half + map.getLength() * (toEnd ? split - index : index) / split;
        TileEntityLargeRailCore start = core;
        for (int i = 0; i < MAX_RAILS && distance < range; i++) {
            int end = toEnd ? split : 0;
            double[] at = map.getRailPos(split, end);
            double out = (map.getRailYaw(split, end) + (toEnd ? 0.0F : 180.0F)) * Mth.DEG_TO_RAD;
            rail = railAt(level, at[1] + Math.sin(out) * STEP, map.getRailHeight(split, end), at[0] + Math.cos(out) * STEP);
            TileEntityLargeRailCore next = rail == null ? null : rail.getRailCore();
            if (next == null || next == core) {
                return null;
            }
            if (next.getSignal() > 0 && !next.isSameLogicalRail(start)) {
                return new NextSignal(next.getBlockPos(), next.getSignal(), distance);
            }
            core = next;
            map = route(level, core, at[1], at[0]);
            if (map == null) {
                return null;
            }
            split = split(map);
            toEnd = touches(map, split, 0, at[1], at[0]);
            distance += map.getLength();
        }
        return null;
    }

    private static int split(RailMap map) {
        return Math.max(1, (int) (map.getLength() * 4.0D));
    }

    private static EntityBogie leading(EntityTrainBase train, double dx, double dz) {
        EntityBogie a = train.getBogie(0), b = train.getBogie(1);
        return a == null || b == null ? null : (a.getX() - b.getX()) * dx + (a.getZ() - b.getZ()) * dz >= 0.0D ? a : b;
    }

    /** 読み込まれていない所は見ない */
    private static TileEntityLargeRailBase railAt(Level level, double x, double y, double z) {
        return level.hasChunkAt(Mth.floor(x), Mth.floor(z)) ? TileEntityLargeRailBase.getRailFromCoordinates(level, x, y + 1.0D, z) : null;
    }

    /** この端から入った時に通る線。分岐は今の向き */
    private static RailMap route(Level level, TileEntityLargeRailCore core, double x, double z) {
        if (core instanceof TileEntityLargeRailSwitchCore turnout && turnout.getSwitch() != null) {
            for (Point point : turnout.getSwitch().getPoints()) {
                if (Math.hypot(point.rpRoot.posX - x, point.rpRoot.posZ - z) < TOLERANCE) {
                    return point.getActiveRailMap(level);
                }
            }
        }
        RailMap[] maps = core.getAllRailMaps();
        for (RailMap map : maps == null ? new RailMap[0] : maps) {
            int split = split(map);
            if (touches(map, split, 0, x, z) || touches(map, split, split, x, z)) {
                return map;
            }
        }
        return null;
    }

    private static boolean touches(RailMap map, int split, int index, double x, double z) {
        double[] at = map.getRailPos(split, index);
        return Math.hypot(at[1] - x, at[0] - z) < TOLERANCE;
    }
}
