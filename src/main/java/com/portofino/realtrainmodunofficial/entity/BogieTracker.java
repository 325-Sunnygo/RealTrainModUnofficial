package com.portofino.realtrainmodunofficial.entity;

import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** 1bogie rail state coordinates angle calculate */
public final class BogieTracker {

    public static final int SPLIT_PER_METER = 32;

    private static final double MAX_ENDPOINT_DIST_SQ = 0.49;  // 0.7m^2
    private static final float MAX_ENDPOINT_YAW_DIFF = 35.0F;
    private static final int MAX_WALK_GUARDS = 24;

    // --- bogiestate : TrainEntity coupling directly ---
    public jp.ngt.rtm.rail.TileEntityLargeRailCore core;
    public RailMap map;
    public int split;
    /** countindex [0, split] use */
    public double index;
    /** +1: index trainforwarddirection -1: index trainforwarddirection */
    public int direction = 1;
    public double worldX, worldY, worldZ;
    /** Minecraft yaw =-90° */
    public float yaw;
    public float pitch;
    public float roll;

    /** railup enabled position */
    public boolean isValid() {
        return map != null && split > 0;
    }

    /** frontbogie meters forward rail */
    public void advance(double meters, Level level) {
        if (!isValid()) return;
        walkInPlace(meters, level);
        sampleState();
    }

    /** source bogie position from offset rail */
    public void walkFrom(BogieTracker source, double offset, Level level) {
        if (!source.isValid()) return;
        this.core = source.core;
        this.map = source.map;
        this.split = source.split;
        this.index = source.index;
        this.direction = source.direction;
        walkInPlace(offset, level);
        sampleState();
        alignYawTo(source.yaw);
    }

    /** worldcoordinates rail position initialize */
    public boolean initAt(double x, double y, double z, float initYaw, Level level) {
        jp.ngt.rtm.rail.TileEntityLargeRailCore c = findCore(level, x, y, z);
        if (c == null) c = this.core;
        if (c == null) return false;
        this.core = c;
        RailMap m = bestMap(c, x, z);
        if (m == null) m = this.map;
        if (m == null) return false;
        this.map = m;
        this.split = splitForMap(m);
        this.index = Mth.clamp(m.getNearlestPoint(this.split, x, z), 0, this.split);
        // direction initYaw from
        float rawYaw = -m.getRailYaw(this.split, (int) this.index);
        float diff = Mth.wrapDegrees(initYaw - rawYaw);
        this.direction = (Math.abs(diff) <= 90.0F) ? 1 : -1;
        sampleState();
        return true;
    }

    /** reset rail from for */
    public void reset() {
        core = null;
        map = null;
        split = 0;
        index = 0.0;
        direction = 1;
        worldX = 0;
        worldY = 0;
        worldZ = 0;
        yaw = 0;
        pitch = 0;
        roll = 0;
    }

    // -------------------------------------------------…

    /** meters current map/index forward */
    private void walkInPlace(double meters, Level level) {
        int dir = meters >= 0 ? this.direction : -this.direction;
        double remaining = Math.abs(meters);

        for (int guard = 0; guard < MAX_WALK_GUARDS && remaining > 1.0e-7; guard++) {
            if (map == null || split <= 0) break;
            double len = map.getLength();
            if (len <= 0.0) break;
            double step = len / split;   // meters per index unit

            double indexToBoundary = dir > 0 ? (split - index) : index;
            double metersToBoundary = indexToBoundary * step;

            if (remaining <= metersToBoundary + 1.0e-9) {
                index = Mth.clamp(index + dir * (remaining / step), 0.0, (double) split);
                remaining = 0.0;
                break;
            }

            // Comment translated.
            remaining -= metersToBoundary;
            int endpointIdx = dir > 0 ? split : 0;
            index = endpointIdx;

            // yaw
            float epTangent = -map.getRailYaw(split, endpointIdx);
            float outgoingYaw = dir > 0 ? epTangent : Mth.wrapDegrees(epTangent + 180.0F);

            RailTransition next = findConnectedRail(level, map, split, endpointIdx, outgoingYaw);
            if (next == null) break;   // 接続なし → 端点で停止

            this.core = next.core;
            this.map = next.map;
            this.split = next.split;
            this.index = next.startIndex;
            // forwarddirection update
            dir = next.entryDir;
            this.direction = dir;
        }
    }

    /** count index worldX/Y/Z yaw/pitch/roll update */
    private void sampleState() {
        if (map == null || split <= 0) return;
        double clamped = Mth.clamp(index, 0.0, (double) split);
        int low = Math.max(0, (int) Math.floor(clamped));
        int high = Math.min(split, low + 1);
        double t = clamped - low;

        double[] posLow = map.getRailPos(split, low);
        double[] posHigh = (high <= split) ? map.getRailPos(split, high) : posLow;
        double yLow = map.getRailHeight(split, low);
        double yHigh = (high <= split) ? map.getRailHeight(split, high) : yLow;

        this.worldX = lerp(t, posLow[1], posHigh[1]);
        this.worldZ = lerp(t, posLow[0], posHigh[0]);
        this.worldY = lerp(t, yLow, yHigh);

        float rawYawLow = -map.getRailYaw(split, low);
        float rawYaw;
        if (t > 1.0e-6 && high < split) {
            rawYaw = lerpYaw((float) t, rawYawLow, -map.getRailYaw(split, high));
        } else {
            rawYaw = rawYawLow;
        }

        this.yaw = (direction > 0) ? rawYaw : Mth.wrapDegrees(rawYaw + 180.0F);
        this.pitch = snapPitch(map.getRailPitch(split, low), rawYaw, this.yaw);
        this.roll = map.getCant(split, low);
    }

    /** rearbogie for: source yaw reference yaw direction */
    private void alignYawTo(float referenceYaw) {
        if (map == null || split <= 0) return;
        int idx = Math.max(0, Math.min(split, (int) Math.round(this.index)));
        float rawYaw = -map.getRailYaw(split, idx);
        // rearbogie: referenceYaw frontbogie yaw direction
        float oppositeRef = Mth.wrapDegrees(referenceYaw + 180.0F);
        this.yaw = snapYaw(oppositeRef, rawYaw);
        this.pitch = snapPitch(map.getRailPitch(split, idx), rawYaw, this.yaw);
    }

    // -------------------------------------------------…

    private record RailTransition(jp.ngt.rtm.rail.TileEntityLargeRailCore core, RailMap map, int split,
                                   double startIndex, int entryDir) {}

    private static RailTransition findConnectedRail(Level level, RailMap currentMap,
                                                     int currentSplit, int endpointIdx,
                                                     float outgoingYaw) {
        double[] epPos = currentMap.getRailPos(currentSplit, endpointIdx);
        double epX = epPos[1];
        double epZ = epPos[0];
        double epY = currentMap.getRailHeight(currentSplit, endpointIdx);

        int px = (int) Math.floor(epX);
        int py = (int) Math.floor(epY);
        int pz = (int) Math.floor(epZ);

        RailTransition best = null;
        double bestScore = Double.MAX_VALUE;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -2; dy <= 2; dy++) {
                    BlockPos bp = new BlockPos(px + dx, py + dy, pz + dz);
                    jp.ngt.rtm.rail.TileEntityLargeRailCore cand = findCoreDirect(level, bp);
                    if (cand == null) continue;
                    for (RailMap m : cand.getAllRailMaps()) {
                        if (m == null || m == currentMap) continue;
                        int sp = splitForMap(m);
                        for (int ep : new int[]{0, sp}) {
                            double[] candPos = m.getRailPos(sp, ep);
                            double ddx = candPos[1] - epX;
                            double ddz = candPos[0] - epZ;
                            double distSq = ddx * ddx + ddz * ddz;
                            if (distSq > MAX_ENDPOINT_DIST_SQ) continue;

                            float railTangent = -m.getRailYaw(sp, ep);
                            int entryDir = (ep == 0) ? 1 : -1;
                            float incomingYaw = (ep == 0)
                                    ? railTangent
                                    : Mth.wrapDegrees(railTangent + 180.0F);
                            float yawDiff = Math.abs(Mth.wrapDegrees(outgoingYaw - incomingYaw));
                            if (yawDiff > MAX_ENDPOINT_YAW_DIFF) continue;

                            if (distSq < bestScore) {
                                bestScore = distSq;
                                best = new RailTransition(cand, m, sp, (double) ep, entryDir);
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    // -------------------------------------------------…

    /** map count calculate RTM */
    public static int splitForMap(RailMap map) {
        if (map == null) return 0;
        return Math.max(2, (int) (map.getHorizontalPathLength() * SPLIT_PER_METER));
    }

    /** blockposition rail fromoriginal (jp.ngt.rtm.rail.TileEntityLarge… */
    public static jp.ngt.rtm.rail.TileEntityLargeRailCore findCoreDirect(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof jp.ngt.rtm.rail.TileEntityLargeRailCore core && core.isLoaded()) {
            return core;
        }
        if (level.getBlockEntity(pos) instanceof jp.ngt.rtm.rail.TileEntityLargeRailBase base) {
            jp.ngt.rtm.rail.TileEntityLargeRailCore core = base.getRailCore();
            if (core != null && core.isLoaded()) {
                return core;
            }
        }
        return null;
    }

    /** worldcoordinates rail up~down search from XZ ±1 … */
    public static jp.ngt.rtm.rail.TileEntityLargeRailCore findCore(Level level, double x, double y, double z) {
        int px = (int) Math.floor(x);
        int py = (int) Math.floor(y);
        int pz = (int) Math.floor(z);
        // search
        for (int dy = 2; dy >= -2; dy--) {
            jp.ngt.rtm.rail.TileEntityLargeRailCore c = findCoreDirect(level, new BlockPos(px, py + dy, pz));
            if (c != null) return c;
        }
        // XZ search
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                for (int dy = 2; dy >= -2; dy--) {
                    jp.ngt.rtm.rail.TileEntityLargeRailCore c = findCoreDirect(level, new BlockPos(px + dx, py + dy, pz + dz));
                    if (c != null) return c;
                }
            }
        }
        return null;
    }

    /** map (x, z) return */
    public static RailMap bestMap(jp.ngt.rtm.rail.TileEntityLargeRailCore core, double x, double z) {
        if (core == null) return null;
        RailMap best = null;
        double bestDist = Double.MAX_VALUE;
        for (RailMap m : core.getAllRailMaps()) {
            if (m == null) continue;
            int sp = splitForMap(m);
            int nearest = Mth.clamp(m.getNearlestPoint(sp, x, z), 0, sp);
            double[] p = m.getRailPos(sp, nearest);
            double dx = p[1] - x, dz = p[0] - z;
            double dist = dx * dx + dz * dz;
            if (dist < bestDist) {
                bestDist = dist;
                best = m;
            }
        }
        return best;
    }

    /** movementdirection forwardYaw direction railYaw return */
    public static float snapYaw(float forwardYaw, float railYaw) {
        float diff = Mth.wrapDegrees(forwardYaw - railYaw);
        if (diff > 90.0F) return Mth.wrapDegrees(railYaw + 180.0F);
        if (diff < -90.0F) return Mth.wrapDegrees(railYaw - 180.0F);
        return railYaw;
    }

    /** rail bogie fix */
    public static float snapPitch(float railPitch, float railYaw, float bogieYaw) {
        float diff = Math.abs(Mth.wrapDegrees(bogieYaw - railYaw));
        return diff > 45.0F ? -railPitch : railPitch;
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private static float lerpYaw(float t, float a, float b) {
        float diff = Mth.wrapDegrees(b - a);
        return Mth.wrapDegrees(a + t * diff);
    }
}
