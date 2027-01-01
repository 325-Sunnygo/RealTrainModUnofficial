package jp.ngt.rtm.entity.vehicle;

import com.portofino.realtrainmodunofficial.entity.CarEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** 無人の車を決めた分だけ動かす (1.12.2) */
public final class VehicleController {
    private Vec3 start = Vec3.ZERO;
    private double moveDistance;
    private float startYaw, rotation;

    /** まだ動かす分があるか */
    public boolean isActive() {
        return this.moveDistance > 0.0D || this.rotation != 0.0F;
    }

    /** 前に進む入力。近づくと弱くなる */
    public float getForward(Entity vehicle) {
        double moved = Math.sqrt(vehicle.distanceToSqr(this.start));
        if (moved >= this.moveDistance) {
            this.moveDistance = 0.0D;
            return 0.0F;
        }
        return (float) (1.0D - moved / this.moveDistance);
    }

    /** 曲がる入力 */
    public float getStrafe(Entity vehicle) {
        if (Math.abs(this.rotation) > Math.abs(vehicle.getYRot() - this.startYaw)) {
            return 1.0F;
        }
        this.rotation = 0.0F;
        return 0.0F;
    }

    /** 無人の時だけ動かす */
    public void onUpdate(CarEntity vehicle) {
        if (this.isActive() && vehicle.getFirstPassenger() == null) {
            vehicle.updateMotion(null, this.getStrafe(vehicle), this.getForward(vehicle));
        }
    }

    public void setMoveDistance(Entity vehicle, double par1) {
        this.start = vehicle.position();
        this.moveDistance = par1;
    }

    public void addYaw(Entity vehicle, float par1) {
        this.startYaw = vehicle.getYRot();
        this.rotation = par1;
    }
}
