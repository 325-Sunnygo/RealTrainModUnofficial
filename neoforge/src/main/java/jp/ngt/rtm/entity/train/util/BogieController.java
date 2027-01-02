package jp.ngt.rtm.entity.train.util;

import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.entity.ClientMotionBuffer;
import jp.ngt.rtm.entity.RTMEntities;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.util.Mth;

/** 台車を動かし、車体の位置を決める */
public class BogieController {
    private final EntityBogie[] bogies = new EntityBogie[2];

    /** angles: 保存した向き。無ければ車体に揃える */
    public void spawnBogies(EntityTrainBase train, float[] angles) {
        for (int i = 0; i < 2; i++) {
            EntityBogie bogie = new EntityBogie(RTMEntities.BOGIE.get(), train.level(), (byte) i);
            bogie.setFront(train.getTrainDirection() == i);
            bogie.setTrain(train);
            train.setBogie(i, bogie);
            Vec3 pos = bogiePos(train, i);
            bogie.setPos(pos.getX(), pos.getY(), pos.getZ());
            int k = (i + 1) * ClientMotionBuffer.BOGIE;
            if (angles == null) {
                bogie.start(Mth.wrapDegrees(train.getYRot() + i * 180.0F), 0.0F, 0.0F);
            } else {
                bogie.start(angles[k], angles[k + 1], angles[k + 2]);
            }
            train.level().addFreshEntity(bogie);
        }
    }

    public EntityBogie getBogie(int bogieId) {
        return this.bogies[bogieId];
    }

    // 1.12.2
    public EntityBogie getBogie(EntityTrainBase train, int bogieId) {
        return train.getBogie(bogieId);
    }

    public void setBogie(int bogieId, EntityBogie bogie) {
        this.bogies[bogieId] = bogie;
    }

    public void updateBogies() {
        this.getBogie(0).updateBogie();
        this.getBogie(1).updateBogie();
    }

    // 1.12.2
    public void updateBogies(EntityTrainBase train) {
        if (train.existBogies()) {
            this.updateBogies();
        }
    }

    public void setDead() {
        for (EntityBogie bogie : this.bogies) {
            if (bogie != null) {
                bogie.discard();
            }
        }
    }

    // 1.12.2
    public void setDead(EntityTrainBase train) {
        this.setDead();
    }

    /** prevTrain の後ろへ、連結の間隔を保って付いていく */
    public MotionState moveTrainWithBogie(EntityTrainBase train, EntityTrainBase prevTrain, float speed, boolean forceMove) {
        if (speed == 0.0F && !forceMove) {
            this.updateBogiePos(train, 0, UpdateFlag.NONE);
            this.updateBogiePos(train, 1, UpdateFlag.NONE);
            return MotionState.STOP;
        }
        int front = train.getTrainDirection();
        EntityBogie frontBogie = this.getBogie(front);
        float[][] pos = train.getConfig().getBogiePos();
        EntityBogie leader = null;
        float distance = 0.0F;
        if (prevTrain != null) {
            int rear = 1 - prevTrain.getTrainDirection();
            leader = prevTrain.getBogie(rear);
            distance = (float) (train.getDefaultDistanceToConnectedTrain(prevTrain)
                - Math.abs(prevTrain.getConfig().getBogiePos()[rear][2]) - Math.abs(pos[front][2]));
        }
        if (frontBogie.updateBogiePos(speed, distance, leader)
                && this.getBogie(1 - front).updateBogiePos(speed, Math.abs(pos[0][2] - pos[1][2]), frontBogie)) {
            train.onRail = true;
            this.updateTrainPos(train, pos[0][2], pos[1][2]);
            return MotionState.MOVE;
        }
        return train.onRail ? MotionState.STOP : MotionState.FLY;
    }

    /** 2 つの台車から車体の位置を決める */
    private void updateTrainPos(EntityTrainBase train, float lf, float lb) {
        double d0 = Math.abs(lf) / (Math.abs(lf - lb));
        double[] fp = this.getBogie(0).getPosBuf();
        double[] bp = this.getBogie(1).getPosBuf();

        double x = fp[0] + (bp[0] - fp[0]) * d0;
        double y = (fp[1] + bp[1]) * 0.5D;
        double z = fp[2] + (bp[2] - fp[2]) * d0;

        double x0 = fp[0] - bp[0];
        double y0 = fp[1] - bp[1];
        double z0 = fp[2] - bp[2];
        float yaw = Mth.wrapDegrees((float) NGTMath.toDegrees(Math.atan2(x0, z0)));
        float pitch = Mth.wrapDegrees((float) NGTMath.toDegrees(Math.atan2(y0, Math.sqrt(x0 * x0 + z0 * z0))));
        float roll = (this.getBogie(0).rotationRoll + -(this.getBogie(1).rotationRoll)) * 0.5F;

        Vec3 vec = new Vec3(0.0D, EntityTrainBase.TRAIN_HEIGHT, 0.0D);
        vec = vec.rotateAroundZ(-roll);
        vec = vec.rotateAroundY(yaw);
        x += vec.getX();
        y += vec.getY() - EntityTrainBase.TRAIN_HEIGHT;
        z += vec.getZ();

        float turn = yaw - train.getYRot();
        train.setPositionAndRotationDirect(x, y, z, yaw, pitch);
        train.updateRoll(roll, turn);

        this.updateBogiePos(train, 0, UpdateFlag.ALL);
        this.updateBogiePos(train, 1, UpdateFlag.ALL);
    }

    /** 車体の位置から台車の位置を決める */
    public void updateBogiePos(EntityTrainBase train, int bogieIndex, UpdateFlag flag) {
        Vec3 pos = bogiePos(train, bogieIndex);
        this.getBogie(bogieIndex).moveBogie(train, pos.getX(), pos.getY(), pos.getZ(), flag);
    }

    public static Vec3 bogiePos(EntityTrainBase train, int bogieIndex) {
        float[] pos = train.getConfig().getBogiePos()[bogieIndex];
        return new Vec3(pos[0], pos[1], pos[2]).rotateAroundX(train.getXRot()).rotateAroundY(train.getYRot())
            .add(train.getX(), train.getY(), train.getZ());
    }

    /** FLY: レールが無い */
    public enum MotionState {
        MOVE,
        STOP,
        FLY,
        NULL
    }

    public enum UpdateFlag {
        ALL,
        YAW,
        NONE
    }
}
