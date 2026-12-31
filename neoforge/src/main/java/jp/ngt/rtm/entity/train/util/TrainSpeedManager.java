package jp.ngt.rtm.entity.train.util;

import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;

/** 加速・減速 */
public final class TrainSpeedManager {
    private TrainSpeedManager() {
    }

    public static float nextSpeed(EntityTrainBase train, int notch, float speed) {
        TrainConfig config = train.getConfig();
        float acceleration = getAcceleration(train, notch, Math.abs(speed), config);
        TrainState direction = train.getTrainState(TrainState.TrainStateType.State_Direction.id);
        if ((direction == TrainState.Direction_Back && speed > 0) || (direction == TrainState.Direction_Front && speed < 0)) {
            acceleration = Math.abs(acceleration);
        }
        speed += direction == TrainState.Direction_Back ? -acceleration : acceleration;
        if (notch < 0) return speed;

        float pitch = train.getXRot();
        if (pitch == 0.0F) {
            return speed + Math.signum(speed) * config.deccelerations[0];
        }
        float gravity = train.getTrainDirection() == 0 ? 0.0125F : -0.0125F;
        return speed - NGTMath.sin(pitch) * gravity;
    }

    public static float getAcceleration(EntityTrainBase train, int notch, float prevSpeed, TrainConfig cfg) {
        if (notch == 0) {
            return 0.0F;
        } else if (notch > 0) {
            --notch;
            if (prevSpeed >= cfg.maxSpeed[Math.min(cfg.maxSpeed.length - 1, notch)]) {
                return 0.0F;
            } else {
                if (cfg.useVariableAcceleration) {
                    Object obj = jp.ngt.ngtlib.io.ScriptUtil.doScriptIgnoreError(
                            train.getModelSet().serverSE,
                            "getAcceleration",
                            train,
                            prevSpeed);
                    return obj != null ? Float.parseFloat(obj.toString()) : 0.0F;
                }
                return cfg.accelerateions[Math.min(cfg.accelerateions.length - 1, notch)];
            }
        } else {
            float deceleration;
            if (cfg.useVariableDeceleration) {
                Object obj = jp.ngt.ngtlib.io.ScriptUtil.doScriptIgnoreError(
                        train.getModelSet().serverSE,
                        "getDeceleration",
                        train,
                        prevSpeed);
                deceleration = obj != null ? Float.parseFloat(obj.toString()) : 0.0F;
            } else {
                deceleration = cfg.deccelerations[Math.min(cfg.deccelerations.length - 1, -notch)];
            }
            if (prevSpeed + deceleration < 0.0F) {
                return -prevSpeed;
            }
            return deceleration;
        }
    }

    public static float getMaxSpeed(TrainConfig cfg) {
        return cfg.maxSpeed[cfg.maxSpeed.length - 1];
    }
}
