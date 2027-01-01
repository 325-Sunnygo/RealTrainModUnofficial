package jp.ngt.rtm.render;

import jp.ngt.rtm.rail.util.RailMap;

/** レールの点の位置と向きを計算する */
public final class RailRenderGeometryFactory {
    private RailRenderGeometryFactory() {
    }

    public static RailRenderGeometry createRailRenderGeometry(RailMap railMap, double originX, double originZ, int minimumSplit, int endOffset) {
        RailRenderSamplePlan plan = RailRenderSampling.createRailRenderSamplePlan(railMap, minimumSplit);
        double[] start = railMap.getRailPos(plan.split(), 0);
        double startHeight = railMap.getStartRP().posY;
        float moveX = (float) (start[1] - originX);
        float moveZ = (float) (start[0] - originZ);
        int end = plan.isSectioned() ? plan.endIndexExclusive() : Math.max(0, plan.split() - endOffset) + 1;
        int count = Math.max(0, end - plan.startIndex());
        int[] indices = new int[count];
        float[][] positions = new float[count][];
        for (int i = 0; i < count; i++) {
            int index = plan.startIndex() + i;
            double[] point = plan.getRailPos(index);
            indices[i] = plan.isSectioned() ? index : i;
            positions[i] = new float[]{
                moveX + (float) (point[1] - start[1]),
                (float) (plan.getRailHeight(index) - startHeight),
                moveZ + (float) (point[0] - start[0]),
                plan.getRailYaw(index),
                -plan.getRailPitch(index),
                plan.getRailRoll(index)
            };
        }
        return new RailRenderGeometry(positions, plan.isSectioned() ? plan.getLogicalSampleCount() : count, indices, plan.isSectioned() && count == 0);
    }

    public static boolean isRailRenderGeometryValid(RailRenderGeometry geometry, int minimumSplit) {
        return geometry != null && (geometry.positions().length > 0 || geometry.allowsEmpty())
            && (geometry.positions().length != 1 || minimumSplit > 0);
    }
}
