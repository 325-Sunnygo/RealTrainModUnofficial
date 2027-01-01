package jp.apple.appleextended.ats;

import jp.ngt.rtm.entity.train.EntityTrainBase;

/** ATS の計算 */
public final class AtsAeUtil {
    private AtsAeUtil() {
    }

    /** 常用最大の減速度 (m/s²) */
    public static double getMaxDeceleration(EntityTrainBase train) {
        float[] values = train.getConfig().deccelerations;
        return values == null || values.length == 0 ? 0.0D : Math.abs(values[Math.max(0, values.length - 2)]) * 400.0D;
    }
}
