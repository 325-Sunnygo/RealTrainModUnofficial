package jp.ngt.rtm;

import jp.ngt.mccompat.MaterialCompat;

/** 本家の Material */
public final class RTMMaterial {
    public static final MaterialCompat rail = new MaterialCompat("rail");
    public static final MaterialCompat fireproof = new MaterialCompat("fireproof");
    public static final MaterialCompat melted = new MaterialCompat("melted");

    public static final MaterialCompat RAIL_BASE = rail;

    private RTMMaterial() {
    }
}
