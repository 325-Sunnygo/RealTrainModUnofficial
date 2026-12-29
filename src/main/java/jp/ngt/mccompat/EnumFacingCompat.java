package jp.ngt.mccompat;

import net.minecraft.core.Direction;

/**
 * 1.12.2 net.minecraft.util.EnumFacing 互換クラス。
 */
public enum EnumFacingCompat {
    DOWN(0, -1, 0, -1, 0, Direction.DOWN),
    UP(1, -1, 0, 1, 0, Direction.UP),
    NORTH(2, 2, 0, 0, -1, Direction.NORTH),
    SOUTH(3, 0, 0, 0, 1, Direction.SOUTH),
    WEST(4, 1, -1, 0, 0, Direction.WEST),
    EAST(5, 3, 1, 0, 0, Direction.EAST);

    private final int index;
    private final int horizontalIndex;
    private final int dx, dy, dz;
    private final Direction mcDirection;

    EnumFacingCompat(int index, int horizontalIndex, int dx, int dy, int dz, Direction mcDirection) {
        this.index = index;
        this.horizontalIndex = horizontalIndex;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
        this.mcDirection = mcDirection;
    }

    public int getIndex() { return this.index; }
    public int func_176745_a() { return this.index; }
    public int getHorizontalIndex() { return this.horizontalIndex; }
    public int getFrontOffsetX() { return this.dx; }
    public int getFrontOffsetY() { return this.dy; }
    public int getFrontOffsetZ() { return this.dz; }
    public Direction toDirection() { return this.mcDirection; }

    public EnumFacingCompat getOpposite() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }

    public static EnumFacingCompat byIndex(int index) {
        EnumFacingCompat[] vals = values();
        return vals[Math.floorMod(index, vals.length)];
    }

    public static EnumFacingCompat getFront(int index) {
        return byIndex(index);
    }
}
