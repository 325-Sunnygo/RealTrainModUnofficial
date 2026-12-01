package com.portofino.realtrainmodunofficial.client;

import net.minecraft.core.BlockPos;

/** client range (neo mcte) */
public final class ClientSelection {

    private static BlockPos pos1;
    private static BlockPos pos2;

    /** front to (neo mcte add) */
    private static final java.util.ArrayDeque<BlockPos[]> HISTORY = new java.util.ArrayDeque<>();
    private static final int MAX_HISTORY = 16;

    private ClientSelection() {
    }

    public static BlockPos pos1() {
        return pos1;
    }

    public static BlockPos pos2() {
        return pos2;
    }

    public static boolean hasStart() {
        return pos1 != null;
    }

    public static boolean hasEnd() {
        return pos1 != null && pos2 != null;
    }

    /** 1 2 return ( MCTE / MCTEU same) */
    public static void setStart(BlockPos pos) {
        pos1 = pos;
        pos2 = null;
    }

    /** (2 ) */
    public static void setStartKeepEnd(BlockPos pos) {
        pos1 = pos;
    }

    public static void setEnd(BlockPos pos) {
        // 1 front range
        if (pos1 != null && pos2 != null && !pos2.equals(pos)) {
            HISTORY.push(new BlockPos[]{pos1, pos2});
            while (HISTORY.size() > MAX_HISTORY) {
                HISTORY.removeLast();
            }
        }
        pos2 = pos;
    }

    /** 1 front range return true */
    public static boolean back() {
        BlockPos[] prev = HISTORY.poll();
        if (prev == null) {
            return false;
        }
        pos1 = prev[0];
        pos2 = prev[1];
        return true;
    }

    public static int historyDepth() {
        return HISTORY.size();
    }

    public static void clear() {
        pos1 = null;
        pos2 = null;
        HISTORY.clear();
    }

    /** range ( include) 1 1 block null */
    public static net.minecraft.world.phys.AABB box() {
        if (pos1 == null) {
            return null;
        }
        BlockPos b = pos2 != null ? pos2 : pos1;
        return new net.minecraft.world.phys.AABB(
            Math.min(pos1.getX(), b.getX()), Math.min(pos1.getY(), b.getY()), Math.min(pos1.getZ(), b.getZ()),
            Math.max(pos1.getX(), b.getX()) + 1.0D,
            Math.max(pos1.getY(), b.getY()) + 1.0D,
            Math.max(pos1.getZ(), b.getZ()) + 1.0D);
    }
}
