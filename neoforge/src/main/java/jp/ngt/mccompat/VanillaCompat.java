package jp.ngt.mccompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 今は無いメソッドの代わり */
public final class VanillaCompat {

    private VanillaCompat() {
    }

    /** offset */
    public static BlockPos func_177967_a(Object pos, Object facing, int n) {
        BlockPos p = asPos(pos);
        Direction d = asDirection(facing);
        if (p == null) {
            return null;
        }
        return d == null ? p : p.relative(d, n);
    }

    /** getIndex */
    public static int func_176745_a(Object facing) {
        Direction d = asDirection(facing);
        return d == null ? 0 : d.get3DDataValue();
    }

    /** func_173_d */
    public static Block func_179223_d(Object item) {
        if (item instanceof BlockItem bi) {
            return bi.getBlock();
        }
        if (item instanceof Block b) {
            return b;
        }
        return null;
    }

    /** setPos */
    public static void func_174878_a(Object tile, Object pos) {
        if (!(tile instanceof BlockEntity be)) {
            return;
        }
        BlockPos p = asPos(pos);
        if (p == null || p.equals(be.getBlockPos())) {
            return;
        }
    }

    private static BlockPos asPos(Object o) {
        if (o instanceof BlockPos p) {
            return p;
        }
        return null;
    }

    private static Direction asDirection(Object o) {
        if (o instanceof Direction d) {
            return d;
        }
        if (o instanceof Number n) {
            return Direction.from3DDataValue(n.intValue());
        }
        return null;
    }
}
