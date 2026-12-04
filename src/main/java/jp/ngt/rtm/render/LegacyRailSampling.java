package jp.ngt.rtm.render;

/** Shared reference rules: float length*2, logical s… */
public final class LegacyRailSampling {
    private LegacyRailSampling() {}
    public static int split(double length,int minimum) {
        if (length <= 1.0e-6) return 0;
        return Math.max(Math.max(1, (int) Math.ceil(length * 2.0D)), minimum);
    }
    public static int lastIndex(int split,int endOffset) { return Math.max(0,split-endOffset); }
    public static boolean crossSection(String group,int index,int count,boolean start,boolean end) {
        return !group.startsWith("side") || (index==0 && start) || (index==count-1 && end);
    }
}
