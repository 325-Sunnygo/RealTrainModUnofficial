package jp.ngt.ngtlib.math;

import net.minecraft.core.Direction;

/** 軸 */
public enum Axis {
    POSITIVE_X(Direction.EAST),
    NEGATIVE_X(Direction.WEST),
    POSITIVE_Y(Direction.UP),
    NEGATIVE_Y(Direction.DOWN),
    POSITIVE_Z(Direction.SOUTH),
    NEGATIVE_Z(Direction.NORTH);

    public final Direction face;

    Axis(Direction face) {
        this.face = face;
    }

    public int faceIndex() {
        return this.face.get3DDataValue();
    }
}
