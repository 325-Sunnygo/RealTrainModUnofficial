package jp.ngt.rtm.entity;

import net.minecraft.util.Mth;

/** 地上子の向きの計算 */
public final class EntityTransponderKt {
    private EntityTransponderKt() {
    }

    public static boolean isTrainFacingTransponderDirection(float transponderYaw, float trainYaw, int trainDirection) {
        float heading = trainYaw + (trainDirection == 1 ? 180.0F : 0.0F);
        return Math.abs(Mth.wrapDegrees(heading - (transponderYaw + 180.0F))) < 90.0F;
    }
}
