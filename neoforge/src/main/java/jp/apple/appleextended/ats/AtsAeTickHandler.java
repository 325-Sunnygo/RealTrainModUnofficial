package jp.apple.appleextended.ats;

import jp.apple.appleextended.AppleSound;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.modelpack.state.DataMap;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.WeakHashMap;

/** AE の ATS。レールの信号 (1: 停止 〜 6) を先読みして、間に合う速さまで落とす */
public class AtsAeTickHandler {
    /** 信号の手前に残す距離 [m] */
    private static final double STOP_MARGIN = 20.0D;
    /** これより近くで停止に変わったら間に合わない [m] */
    private static final double TOO_LATE_RANGE = 10.0D;
    private static final double TOO_LATE_MIN_SPEED = 5.0D;
    /** 読み直す間隔 [tick] */
    private static final int SEARCH_INTERVAL = 5;
    private static final double MIN_RANGE = 200.0D;
    private static final double MOVE_EPSILON_SQ = 0.01D;
    /** パターンに対する速さの比と、鳴らす回数 */
    private static final double[] STAGES = {0.60D, 0.70D, 1.00D};
    private static final double STAGE_HYSTERESIS = 0.03D;
    private static final int CHIME_INTERVAL = 5;
    private static final int OVERSPEED_CHIMES = 3;
    /** 制限をこれだけ超えたら警報と制動 [km/h] */
    private static final double OVERSPEED_MARGIN = 15.0D;
    private static final double ACCEL_THRESHOLD = 0.1D;
    private static final double SPEED_TO_KMH = 72.0D;
    /** 停止・警戒・注意・減速・進行・高速進行 [km/h] */
    private static final double[] LIMITS = {0.0D, 25.0D, 45.0D, 75.0D, 130.0D, 160.0D};
    private static final double NONE = Double.MAX_VALUE;

    private static final Map<EntityTrainBase, State> STATES = new WeakHashMap<>();

    private static final class State {
        NextSignal next;
        int searchIn;
        BlockPos ignored;
        double limit = -1.0D;
        /** 次の信号の最後に見た進行系の制限 */
        double approach = -1.0D;
        double previousNext = -1.0D;
        double x, z, moveX, moveZ;
        double lastSpeed = NONE;
        int stage, chimes, chimeIn;
        boolean overspeed;
    }

    /** 既定では使わない */
    public static boolean isEnabled(EntityTrainBase train) {
        DataMap map = train.getResourceState().getDataMap();
        return map.contains("atsDisabled") && map.getInt("atsDisabled") == 0;
    }

    public static void setEnabled(EntityTrainBase train, boolean enabled) {
        train.getResourceState().getDataMap().setInt("atsDisabled", enabled ? 0 : 1, DataMap.SYNC_FLAG | DataMap.SAVE_FLAG);
    }

    /** サーバーの毎 tick */
    public void onAtsTick(EntityTrainBase train) {
        if (train == null) {
            return;
        }
        if (!isEnabled(train) || !train.isControlCar()) {
            if (!STATES.isEmpty() && STATES.remove(train) != null) {
                train.releaseAtsBrake();
                display(train, -1.0D, NONE);
            }
            return;
        }
        State state = STATES.computeIfAbsent(train, key -> create(train));
        double speed = Math.abs(train.getSpeed()) * SPEED_TO_KMH;
        move(state, train);
        look(state, train);

        // 次の信号
        NextSignal next = state.next;
        double nextLimit = -1.0D, distance = NONE;
        if (next != null) {
            double limit = limitOf(next.level());
            if (limit == 0.0D && state.previousNext > 0.0D && next.distance() < TOO_LATE_RANGE && speed > TOO_LATE_MIN_SPEED) {
                state.ignored = next.rail();
            }
            if (!next.rail().equals(state.ignored)) {
                nextLimit = limit;
                distance = Math.max(0.0D, next.distance() - STOP_MARGIN);
            }
        }
        if (nextLimit > 0.0D) {
            state.approach = nextLimit;
        }
        state.previousNext = nextLimit;

        double pattern = pattern(train, distance, nextLimit);
        boolean overPattern = pattern < NONE && speed > pattern || nextLimit == 0.0D && distance <= 0.0D;
        boolean accelerating = speed > state.lastSpeed + ACCEL_THRESHOLD;
        state.lastSpeed = speed;
        warnOverspeed(state, speed);
        if (!accelerating) {
            warnPattern(state, speed, pattern, nextLimit);
        }
        chime(state, train);

        if (overPattern || state.overspeed) {
            double target = !state.overspeed ? nextLimit : overPattern ? Math.min(nextLimit, state.limit) : state.limit;
            train.engageAtsBrake((float) (target / SPEED_TO_KMH));
        } else {
            train.releaseAtsBrake();
        }
        display(train, state.limit, pattern);
    }

    private static State create(EntityTrainBase train) {
        State state = new State();
        // 止まっている間は運転台の向き
        double yaw = (train.getYRot() + (train.getTrainDirection() == 1 ? 180.0F : 0.0F)) * Mth.DEG_TO_RAD;
        state.moveX = Math.sin(yaw);
        state.moveZ = Math.cos(yaw);
        state.x = train.getX();
        state.z = train.getZ();
        // 停止現示は在線で変わった物かもしれない
        state.limit = train.getSignal() > 1 ? limitOf(train.getSignal()) : -1.0D;
        return state;
    }

    private static void move(State state, EntityTrainBase train) {
        double dx = train.getX() - state.x, dz = train.getZ() - state.z;
        if (dx * dx + dz * dz > MOVE_EPSILON_SQ) {
            if (dx * state.moveX + dz * state.moveZ < 0.0D) {
                state.searchIn = 0;
            }
            double length = Math.sqrt(dx * dx + dz * dz);
            state.moveX = dx / length;
            state.moveZ = dz / length;
            state.x = train.getX();
            state.z = train.getZ();
        }
    }

    /** 数 tick ごとに線路をたどり、間は進んだ分を引く */
    private static void look(State state, EntityTrainBase train) {
        NextSignal before = state.next;
        if (--state.searchIn > 0) {
            if (before != null) {
                state.next = new NextSignal(before.rail(), before.level(), before.distance() - Math.abs(train.getSpeed()));
            }
            return;
        }
        state.searchIn = SEARCH_INTERVAL;
        double metersPerSecond = Math.abs(train.getSpeed()) * 20.0D, deceleration = AtsAeUtil.getMaxDeceleration(train);
        double stopping = deceleration > 0.1D ? metersPerSecond * metersPerSecond / (2.0D * deceleration) : 0.0D;
        state.next = NextSignal.find(train, state.moveX, state.moveZ, Math.max(MIN_RANGE, stopping * 2.0D + STOP_MARGIN));
        if (before != null && (state.next == null || !state.next.rail().equals(before.rail()))) {
            // 通り過ぎた。在線すると停止に変わるので、接近中の現示を使う
            boolean passed = before.distance() < train.getConfig().trainDistance + 1.0D + metersPerSecond;
            state.limit = passed ? state.approach : state.limit;
            state.approach = state.previousNext = -1.0D;
            state.ignored = null;
        }
    }

    private static double limitOf(int level) {
        return level < 1 || level > LIMITS.length ? -1.0D : LIMITS[level - 1];
    }

    /** 残りの距離で target まで落とせる速さ [km/h] */
    private static double pattern(EntityTrainBase train, double distance, double target) {
        double deceleration = AtsAeUtil.getMaxDeceleration(train);
        if (distance == NONE || target < 0.0D || deceleration <= 0.1D) {
            return NONE;
        }
        double end = target / 3.6D;
        return Math.sqrt(end * end + 2.0D * deceleration * distance) * 3.6D;
    }

    private static void warnOverspeed(State state, double speed) {
        if (state.limit >= 0.0D && speed > state.limit + OVERSPEED_MARGIN) {
            if (!state.overspeed) {
                state.stage = 0;
                state.chimes = OVERSPEED_CHIMES;
                state.overspeed = true;
            }
        } else if (state.limit < 0.0D || speed <= state.limit) {
            state.overspeed = false;
        }
    }

    /** パターンへ近づくほど多く鳴らす */
    private static void warnPattern(State state, double speed, double pattern, double target) {
        int stage = 0;
        if (pattern < NONE && pattern > 0.0D && speed > target) {
            for (int i = 0; i < STAGES.length; i++) {
                if (speed / pattern >= STAGES[i] - (i < state.stage ? STAGE_HYSTERESIS : 0.0D)) {
                    stage = i + 1;
                }
            }
        }
        if (stage > state.stage) {
            state.chimes += stage;
        }
        state.stage = stage;
    }

    private static void chime(State state, EntityTrainBase train) {
        if (state.chimeIn > 0) {
            state.chimeIn--;
        } else if (state.chimes > 0) {
            state.chimes--;
            state.chimeIn = CHIME_INTERVAL - 1;
            train.level().playSound(null, train.getX(), train.getY(), train.getZ(), AppleSound.ATS_CHIME, SoundSource.MASTER, 1.0F, 1.0F);
        }
    }

    /** 運転台の表示 */
    private static void display(EntityTrainBase train, double limit, double pattern) {
        DataMap map = train.getResourceState().getDataMap();
        set(map, "atsLimit", limit < 0.0D ? -1 : (int) Math.round(limit));
        set(map, "atsPattern", pattern == NONE ? -1 : (int) Math.round(pattern));
    }

    private static void set(DataMap map, String key, int value) {
        if (!map.contains(key) || map.getInt(key) != value) {
            map.setInt(key, value, DataMap.SYNC_FLAG);
        }
    }
}
