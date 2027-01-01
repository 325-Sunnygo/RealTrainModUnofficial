package jp.ngt.mccompat.forge;

import net.minecraft.core.Direction;

/** 旧 ForgeDirection */
public enum ForgeDirection {
    DOWN(0, -1, 0), UP(0, 1, 0), NORTH(0, 0, -1), SOUTH(0, 0, 1), WEST(-1, 0, 0), EAST(1, 0, 0), UNKNOWN(0, 0, 0);

    public static final ForgeDirection[] VALID_DIRECTIONS = {DOWN, UP, NORTH, SOUTH, WEST, EAST};
    public static final int[] OPPOSITES = {1, 0, 3, 2, 5, 4, 6};
    public static final int[][] ROTATION_MATRIX = {
        {0, 1, 4, 5, 3, 2, 6}, {0, 1, 5, 4, 2, 3, 6}, {5, 4, 2, 3, 0, 1, 6}, {4, 5, 2, 3, 1, 0, 6},
        {2, 3, 1, 0, 4, 5, 6}, {3, 2, 0, 1, 4, 5, 6}, {0, 1, 2, 3, 4, 5, 6}};

    public final int offsetX, offsetY, offsetZ, flag;

    ForgeDirection(int x, int y, int z) {
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
        this.flag = 1 << this.ordinal();
    }

    public static ForgeDirection getOrientation(int id) {
        return id >= 0 && id < VALID_DIRECTIONS.length ? VALID_DIRECTIONS[id] : UNKNOWN;
    }

    public ForgeDirection getOpposite() {
        return values()[OPPOSITES[this.ordinal()]];
    }

    public ForgeDirection getRotation(ForgeDirection axis) {
        return values()[ROTATION_MATRIX[axis.ordinal()][this.ordinal()]];
    }

    /** UNKNOWN や知らない物は null */
    public static Direction unwrap(Object side) {
        return switch (side) {
            case Direction direction -> direction;
            case ForgeDirection direction when direction != UNKNOWN -> Direction.from3DDataValue(direction.ordinal());
            case Number id when id.intValue() >= 0 && id.intValue() < 6 -> Direction.from3DDataValue(id.intValue());
            case null, default -> null;
        };
    }
}
