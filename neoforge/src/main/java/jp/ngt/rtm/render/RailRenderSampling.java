package jp.ngt.rtm.render;

import jp.kaiz.kaizpatch.rtm.rail.util.RailMapSection;
import jp.ngt.rtm.rail.util.RailMap;

/** 1m に 2 点で区切る */
public final class RailRenderSampling {
    private static final float SAMPLES_PER_METER = 2.0F;

    private RailRenderSampling() {
    }

    public static RailRenderSamplePlan createRailRenderSamplePlan(RailMap railMap, int minimumSplit) {
        RailMapSection section = railMap instanceof RailMapSection part ? part : null;
        RailMap source = section == null ? railMap : section.getSource();
        int split = Math.max(railRenderSplit(source.getLength()), minimumSplit);
        if (section == null) {
            return new RailRenderSamplePlan(source, split, 0, split + 1, false);
        }
        int end = section.getEndRatio() >= 1.0D ? split + 1 : firstIndexAtOrAfter(section.getEndRatio(), split);
        return new RailRenderSamplePlan(source, split, firstIndexAtOrAfter(section.getStartRatio(), split), end, true);
    }

    public static int railRenderSplit(double length) {
        return Math.max(0, (int) ((float) length * SAMPLES_PER_METER));
    }

    private static int firstIndexAtOrAfter(double ratio, int split) {
        return Math.clamp((int) Math.ceil(Math.clamp(ratio, 0.0D, 1.0D) * split), 0, split);
    }
}
