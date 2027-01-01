package jp.ngt.rtm.render;

import jp.ngt.ngtlib.math.Axis;
import jp.ngt.rtm.block.tileentity.TileEntityMechanism;

/** 歯車などの描画 (1.12.2) */
public class MechanismPartsRenderer extends TileEntityPartsRenderer {
    public MechanismPartsRenderer(String... args) {
        super(args);
    }

    /** axis: 置いた面から見た向き */
    public float getRotation(TileEntityMechanism entity, Axis axis) {
        if (entity == null) {
            return 0.0F;
        }
        float offset = 0.0F;
        if ((entity.getX() % 2 == 0) ^ (entity.getY() % 2 == 0) ^ (entity.getZ() % 2 == 0)) {
            // 隣の歯車と半歯ずらす
            int teeth = entity.getMechanismConfig().teethCount;
            offset = teeth > 0 ? 180.0F / teeth : 0.0F;
        }
        return entity.rotations[axis.faceIndex()] + offset;
    }

    public boolean isPowered(TileEntityMechanism entity) {
        return entity != null && entity.isPowered;
    }
}
