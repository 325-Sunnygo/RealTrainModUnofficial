package jp.ngt.rtm.electric;

import java.util.Arrays;

/** jp.ngt.rtm.electric.SignalLevel */
public enum SignalLevel {
    /** fastproceed */
    HIGH_SPEED_PROCEED(6, 1.2F, 1.5F),
    /** proceed */
    PROCEED(5, 0.9F, 1.2F),
    /** */
    SLOW_DOWN(4, 0.6F, 0.9F),
    /** note */
    CAUTION(3, 0.3F, 0.6F),
    /** */
    VIGILANCE(2, 0.3F, 0.6F),
    /** stop */
    STOP(1, 0.0F, 0.0F);

    public final int level;
    /** = /72 */
    public final float speedLowerLimit, speedUpperLimit;

    SignalLevel(int par1, float par2, float par3) {
        this.level = par1;
        this.speedLowerLimit = par2;
        this.speedUpperLimit = par3;
    }

    public static SignalLevel getSignal(int par1) {
        return Arrays.stream(SignalLevel.values()).filter(signal -> signal.level == par1).findFirst().orElse(STOP);
    }

    public static float getSpeed(int par1, float par2) {
        SignalLevel signal = getSignal(par1);
        if (par2 > signal.speedUpperLimit) {
            return signal.speedUpperLimit;
        } else if (par2 < signal.speedLowerLimit) {
            return signal.speedLowerLimit;
        }
        return par2;
    }
}
