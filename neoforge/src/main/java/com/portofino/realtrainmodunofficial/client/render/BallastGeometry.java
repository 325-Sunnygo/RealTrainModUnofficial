package com.portofino.realtrainmodunofficial.client.render;

import jp.ngt.rtm.rail.BlockLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** 道床の形 */
public final class BallastGeometry {

    public static final net.neoforged.neoforge.client.model.data.ModelProperty<Shape> SHAPE =
        new net.neoforged.neoforge.client.model.data.ModelProperty<>();

    private BallastGeometry() {
    }

    /** 四隅の高さと元のブロック。null なら道床なし */
    public record Shape(float[] heights, BlockState source) {
    }

    public record Face(Direction dir, float[] xs, float[] ys, float[] zs, float[] us, float[] vs) {
    }

    /** @param open 隠れない面 (Direction の番号のビット) */
    public static java.util.List<Face> faces(Shape shape, int open) {
        float[] h = shape.heights();
        float y0 = h[0];
        float y1 = h[1];
        float y2 = h[2];
        float y3 = h[3];

        java.util.List<Face> out = new java.util.ArrayList<>(6);

        if (isOpen(open, Direction.SOUTH)) {
            out.add(new Face(Direction.SOUTH,
                new float[]{0, 0, 1, 1}, new float[]{y0, 0, 0, y1}, new float[]{1, 1, 1, 1},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y0), 1, 1, 1 - v(y1)}));
        }
        if (isOpen(open, Direction.EAST)) {
            out.add(new Face(Direction.EAST,
                new float[]{1, 1, 1, 1}, new float[]{y1, 0, 0, y2}, new float[]{1, 1, 0, 0},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y1), 1, 1, 1 - v(y2)}));
        }
        if (isOpen(open, Direction.NORTH)) {
            out.add(new Face(Direction.NORTH,
                new float[]{1, 1, 0, 0}, new float[]{y2, 0, 0, y3}, new float[]{0, 0, 0, 0},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y2), 1, 1, 1 - v(y3)}));
        }
        if (isOpen(open, Direction.WEST)) {
            out.add(new Face(Direction.WEST,
                new float[]{0, 0, 0, 0}, new float[]{y3, 0, 0, y0}, new float[]{0, 0, 1, 1},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y3), 1, 1, 1 - v(y0)}));
        }

        out.add(new Face(Direction.UP,
            new float[]{0, 1, 1, 0}, new float[]{y0, y1, y2, y3}, new float[]{1, 1, 0, 0},
            new float[]{0, 0, 1, 1}, new float[]{0, 1, 1, 0}));

        if (isOpen(open, Direction.DOWN)) {
            out.add(new Face(Direction.DOWN,
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 0, 0}, new float[]{0, 0, 1, 1},
                new float[]{0, 0, 1, 1}, new float[]{0, 1, 1, 0}));
        }
        return out;
    }

    private static float v(float height) {
        return height < 0.0F ? 0.0F : (height > 1.0F ? 1.0F : height);
    }

    public static Shape shapeAt(BlockGetter level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        if (!(level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail)) {
            return null;
        }
        jp.ngt.rtm.rail.TileEntityLargeRailCore core = rail.getRailCore();
        if (core == null) {
            return null;
        }
        RailProperty prop = core.getProperty();
        if (prop.blockState().isAir()) {
            return null; // 道床なし
        }
        float[] heights = rail.getBlockHeights(pos.getX(), pos.getY(), pos.getZ(), prop.blockHeight, false);
        return new Shape(finiteHeights(heights, prop.blockHeight), prop.blockState());
    }

    static float[] finiteHeights(float[] source,float fallback) {
        float[] result=source.clone();
        for(int i=0;i<result.length;i++) if(!Float.isFinite(result[i])) result[i]=fallback;
        return result;
    }

    private static boolean isOpen(int open, Direction side) {
        return (open >> side.ordinal() & 1) != 0;
    }

    /** 隠れない面。隣が変わるたびチャンクと一緒に見直す */
    static int openSides(BlockGetter level, BlockPos pos) {
        int open = 0;
        BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
        for (Direction side : Direction.values()) {
            BlockState state = level.getBlockState(neighbor.setWithOffset(pos, side));
            if (!state.isSolidRender(level, neighbor) && (side == Direction.DOWN || !(state.getBlock() instanceof BlockLargeRailBase))) {
                open |= 1 << side.ordinal();
            }
        }
        return open;
    }
}
