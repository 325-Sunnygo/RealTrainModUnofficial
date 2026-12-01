package jp.ngt.rtm.electric;

/** jp.ngt.rtm.electric.TileEntityInsulator */
public interface TileEntityInsulator {

    /** (block center from coordinates) outer null */
    jp.ngt.ngtlib.math.Vec3 getWirePos();

    /** model ( : "baru_insulator_bx_1") */
    String getModelName();
}
