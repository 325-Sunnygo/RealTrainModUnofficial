package com.portofino.realtrainmodunofficial.util;

import static com.portofino.realtrainmodunofficial.util.RealTrainModUnofficialConstants.TICK_PER_SECOND;

// / convertmethod
public final class UnitConverter {
    private UnitConverter() {
    }

    // / speed block tick convert
    public static float kph2bpt(float kilometrePerHour) {
        return kilometrePerHour / 3.6f / TICK_PER_SECOND;
    }

    // / distance convert
    public static float cm2m(float centimetre) {
        return centimetre / 100;
    }

    // / time seconds tick convert
    public static float s2t(float second) {
        return second * TICK_PER_SECOND;
    }

    // / speed seconds seconds block tick tick convert
    public static float mpss2bpts(float meterPerSecondSquared) {
        return meterPerSecondSquared / (TICK_PER_SECOND * TICK_PER_SECOND);
    }

}