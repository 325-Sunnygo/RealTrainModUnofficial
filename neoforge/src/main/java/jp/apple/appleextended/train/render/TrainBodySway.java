package jp.apple.appleextended.train.render;

import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

/** 車体の揺れ。ばねとダンパーで傾きを追わせる */
public final class TrainBodySway {
    /** 傾きの中心の高さ */
    public static final float ROLL_CENTER = 0.6F;
    private static final float ROLL_FREQ = 1.0F, PITCH_FREQ = 1.3F, DAMPING = 0.25F;
    private static final float ROLL_PER_LAT = 0.15F, ROLL_SIGN = -1.0F, PITCH_PER_LON = 0.05F, LON_FILTER = 0.5F;
    private static final float MAX_ACCEL = 6.0F, MAX_ROLL = 2.5F, MAX_PITCH = 1.2F;
    private static final float NOISE_ROLL = 0.4F, NOISE_PITCH = 0.15F, JOINT_ROLL = 1.5F, JOINT_PITCH = 1.5F;
    /** 基準の速さ m/s */
    private static final float SPEED_REF = 32.5F;
    private static final float DT = 0.05F;
    private static final int MAX_CATCHUP_TICKS = 10;

    private static final Map<EntityVehicleBase<?>, State> STATES = new WeakHashMap<>();
    private static final Random RAND = new Random();

    private static final class State {
        private long tick = Long.MIN_VALUE;
        private float roll, rollV, pitch, pitchV, prevRoll, prevPitch;
        private float lastSpeed, lastYaw, aLon, pendRoll, pendPitch;
    }

    private TrainBodySway() {
    }

    /** 継ぎ目を通った */
    public static void onJoint(EntityBogie bogie) {
        EntityTrainBase train = bogie.getTrain();
        State s = train == null ? null : STATES.get(train);
        if (s != null) {
            float k = Math.max(1.0F - s.lastSpeed / SPEED_REF, 0.0F);
            s.pendRoll += (RAND.nextBoolean() ? 1.0F : -1.0F) * JOINT_ROLL * k;
            s.pendPitch += (bogie.getBogieId() == 0 ? -1.0F : 1.0F) * JOINT_PITCH * k;
        }
    }

    /** 1 tick に 1 回だけ進む */
    public static void update(EntityVehicleBase<?> v) {
        State s = STATES.computeIfAbsent(v, key -> new State());
        long now = v.level().getGameTime();
        if (s.tick == now) {
            return;
        }
        long gap = s.tick == Long.MIN_VALUE ? Long.MAX_VALUE : now - s.tick;
        s.tick = now;
        float speed = Math.abs(v.getSpeed()) * 20.0F;
        float yawDelta = Mth.wrapDegrees(v.getYRot() - s.lastYaw);
        float lastSpeed = s.lastSpeed;
        s.lastSpeed = speed;
        s.lastYaw = v.getYRot();
        if (gap < 0 || gap > MAX_CATCHUP_TICKS) {
            s.roll = s.rollV = s.pitch = s.pitchV = s.prevRoll = s.prevPitch = s.aLon = s.pendRoll = s.pendPitch = 0.0F;
            return;
        }

        int steps = (int) gap;
        float aLat = clamp(speed * yawDelta * Mth.DEG_TO_RAD * 20.0F / steps, MAX_ACCEL);
        float aLonIn = clamp((speed - lastSpeed) * 20.0F / steps, MAX_ACCEL);
        float k = Math.min(speed / SPEED_REF, 1.0F);
        float wr = Mth.TWO_PI * ROLL_FREQ, wp = Mth.TWO_PI * PITCH_FREQ;
        for (int i = 0; i < steps; ++i) {
            s.aLon += (aLonIn - s.aLon) * LON_FILTER;
            float rollTarget = clamp(ROLL_SIGN * ROLL_PER_LAT * aLat, MAX_ROLL);
            float pitchTarget = clamp(PITCH_PER_LON * s.aLon, MAX_PITCH);
            s.prevRoll = s.roll;
            s.prevPitch = s.pitch;
            s.rollV += (-wr * wr * (s.roll - rollTarget) - 2.0F * DAMPING * wr * s.rollV) * DT;
            s.roll += s.rollV * DT;
            s.pitchV += (-wp * wp * (s.pitch - pitchTarget) - 2.0F * DAMPING * wp * s.pitchV) * DT;
            s.pitch += s.pitchV * DT;
            s.rollV += (float) RAND.nextGaussian() * NOISE_ROLL * k + s.pendRoll;
            s.pitchV += (float) RAND.nextGaussian() * NOISE_PITCH * k + s.pendPitch;
            s.pendRoll = s.pendPitch = 0.0F;
            s.roll = clamp(s.roll, MAX_ROLL);
            s.pitch = clamp(s.pitch, MAX_PITCH);
        }
    }

    /** 足すロール [度] */
    public static float getRoll(EntityVehicleBase<?> v, float partialTick) {
        State s = STATES.get(v);
        return s == null ? 0.0F : Mth.lerp(partialTick, s.prevRoll, s.roll);
    }

    /** 足すピッチ [度] */
    public static float getPitch(EntityVehicleBase<?> v, float partialTick) {
        State s = STATES.get(v);
        return s == null ? 0.0F : Mth.lerp(partialTick, s.prevPitch, s.pitch);
    }

    /** カントと揺れの合計 [度] */
    public static float getTotalRoll(EntityVehicleBase<?> v, float partialTick) {
        return Mth.lerp(partialTick, v.prevRotationRoll, v.rotationRoll) + getRoll(v, partialTick);
    }

    private static float clamp(float v, float max) {
        return Mth.clamp(v, -max, max);
    }
}
