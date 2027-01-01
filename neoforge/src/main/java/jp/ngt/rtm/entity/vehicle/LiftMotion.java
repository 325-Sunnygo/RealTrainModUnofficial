package jp.ngt.rtm.entity.vehicle;

import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.block.tileentity.TileEntityMechanism;

/** 滑車から決まるリフトの位置 (1.12.2) */
public final class LiftMotion {
    public final Vec3 pos;
    public final float yaw;
    public final float pitch;
    /** 滑車の接点からの道のり */
    public final float move;
    /** 今いる滑車 */
    public final TileEntityMechanism mecha;

    public LiftMotion(Vec3 pos, float yaw, float pitch, float move, TileEntityMechanism mecha) {
        this.pos = pos;
        this.yaw = yaw;
        this.pitch = pitch;
        this.move = move;
        this.mecha = mecha;
    }
}
