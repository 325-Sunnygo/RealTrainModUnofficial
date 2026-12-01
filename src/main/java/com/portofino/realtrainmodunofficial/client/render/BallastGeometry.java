package com.portofino.realtrainmodunofficial.client.render;

import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** (rail down ) 1.7.10 same 4 height */
public final class BallastGeometry {

    /** height (1/16 block) same */
    public static final float DEFAULT_HEIGHT = 0.0625F;

    /** chunk pass (NeoForge) ★ */
    public static final net.neoforged.neoforge.client.model.data.ModelProperty<Shape> SHAPE =
        new net.neoforged.neoforge.client.model.data.ModelProperty<>();

    private BallastGeometry() {
    }

    /** block 4 height block */
    public record Shape(float[] heights, BlockState source, boolean[] sides, boolean bottom) {

        /** sameheight ( ) */
        public boolean isFlat() {
            return heights[0] == heights[1] && heights[1] == heights[2] && heights[2] == heights[3];
        }
    }

    /** 1 vertex 4 RenderBlockLargeRail */
    public record Face(Direction dir, float[] xs, float[] ys, float[] zs, float[] us, float[] vs) {
    }

    /** Shape#sides support */
    private static final Direction[] SIDE_ORDER = {
        Direction.SOUTH, Direction.EAST, Direction.NORTH, Direction.WEST
    };

    /** same 6 ( ) shadow */
    public static java.util.List<Face> faces(Shape shape) {
        float[] h = shape.heights();
        float y0 = h[0];  // (x0, z1)
        float y1 = h[1];  // (x1, z1)
        float y2 = h[2];  // (x1, z0)
        float y3 = h[3];  // (x0, z0)

        java.util.List<Face> out = new java.util.ArrayList<>(6);

        // --- v height (original getV) ---
        if (shape.sides()[0]) {   // SOUTH (z+1)
            out.add(new Face(Direction.SOUTH,
                new float[]{0, 0, 1, 1}, new float[]{y0, 0, 0, y1}, new float[]{1, 1, 1, 1},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y0), 1, 1, 1 - v(y1)}));
        }
        if (shape.sides()[1]) {   // EAST (x+1)
            out.add(new Face(Direction.EAST,
                new float[]{1, 1, 1, 1}, new float[]{y1, 0, 0, y2}, new float[]{1, 1, 0, 0},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y1), 1, 1, 1 - v(y2)}));
        }
        if (shape.sides()[2]) {   // NORTH (z-1)
            out.add(new Face(Direction.NORTH,
                new float[]{1, 1, 0, 0}, new float[]{y2, 0, 0, y3}, new float[]{0, 0, 0, 0},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y2), 1, 1, 1 - v(y3)}));
        }
        if (shape.sides()[3]) {   // WEST (x-1)
            out.add(new Face(Direction.WEST,
                new float[]{0, 0, 0, 0}, new float[]{y3, 0, 0, y0}, new float[]{0, 0, 1, 1},
                new float[]{0, 0, 1, 1}, new float[]{1 - v(y3), 1, 1, 1 - v(y0)}));
        }

        // --- up ---
        out.add(new Face(Direction.UP,
            new float[]{0, 1, 1, 0}, new float[]{y0, y1, y2, y3}, new float[]{1, 1, 0, 0},
            new float[]{0, 0, 1, 1}, new float[]{0, 1, 1, 0}));

        // --- ---
        if (shape.bottom()) {
            out.add(new Face(Direction.DOWN,
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 0, 0}, new float[]{0, 0, 1, 1},
                new float[]{0, 0, 1, 1}, new float[]{0, 1, 1, 0}));
        }
        return out;
    }

    /** texture rate ( getV) */
    private static float v(float height) {
        return height < 0.0F ? 0.0F : (height > 1.0F ? 1.0F : height);
    }

    /** position null */
    public static Shape shapeAt(BlockGetter level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        if (!(level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail)) {
            return null;
        }
        // Legacy behavior.
        jp.ngt.rtm.rail.TileEntityLargeRailCore core = rail.getRailCore();
        if (core == null) {
            return null;
        }
        RailProperty prop = core.getProperty();
        if (prop == null || prop.block == null || prop.block == Blocks.AIR) {
            return null;   // 本家: prop.block == Blocks.air なら道床無し
        }
        BlockState source = prop.blockState();

        // useCache=false original RenderBlockLargeRail same
        float[] heights = rail.getBlockHeights(pos.getX(), pos.getY(), pos.getZ(), prop.blockHeight, false);
        if (heights == null || heights.length < 4) {
            heights = new float[]{prop.blockHeight, prop.blockHeight, prop.blockHeight, prop.blockHeight};
        } else {
            heights = heights.clone();   // キャッシュ配列を書き換えない
        }
        // Legacy behavior.
        heights = finiteHeights(heights,prop.blockHeight);

        // Legacy behavior.
        boolean[] sides = new boolean[SIDE_ORDER.length];
        for (int i = 0; i < SIDE_ORDER.length; i++) {
            sides[i] = drawSide(level, pos.relative(SIDE_ORDER[i]));
        }
        // Legacy behavior.
        BlockPos below = pos.below();
        boolean bottom = !level.getBlockState(below).isSolidRender(level, below);
        return new Shape(heights, source, sides, bottom);
    }

    static float[] finiteHeights(float[] source,float fallback) {
        float[] result=source.clone();
        for(int i=0;i<result.length;i++) if(!Float.isFinite(result[i])) result[i]=fallback;
        return result;
    }

    /** !isOpaqueCube() && !(instanceof B */
    private static boolean drawSide(BlockGetter level, BlockPos neighbor) {
        BlockState state = level.getBlockState(neighbor);
        if (state.isSolidRender(level, neighbor)) {
            return false;
        }
        return !(state.getBlock() instanceof jp.ngt.rtm.rail.BlockLargeRailBase);
    }
}
