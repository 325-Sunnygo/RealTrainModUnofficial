package jp.ngt.rtm.render;

import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;

/** jp.ngt.rtm.render.VehiclePartsRenderer */
public class VehiclePartsRenderer extends EntityPartsRenderer {
    /** bogie case false (デフォルトは車両 true) */
    private boolean isvehicle = true;

    public VehiclePartsRenderer(String... par1) {
        super(par1);
        if (par1 != null && par1.length >= 1) {
            if ("true".equals(par1[0])) {
                this.isvehicle = true;
            } else if ("false".equals(par1[0])) {
                this.isvehicle = false;
            }
        }
    }

    /** PartsRenderer.render: script render(entity, pa */
    public void render(Object t, int pass, float partialTick) {
        this.currentPass = pass;
        // script flag (call modelrendering )
        this.execRenderScript(t, pass, partialTick);
    }

    public float getWheelRotationR(Object entity) {
        if (entity == null) {
            return 0.0F;
        }
        if (!this.isvehicle && entity instanceof EntityBogie bogie) {
            EntityTrainBase train = bogie.getTrain();
            if (train != null) {
                return train.wheelRotationR * (bogie.getBogieId() == 0 ? 1.0F : -1.0F);
            }
        }
        return entity instanceof EntityVehicleBase<?> v ? v.wheelRotationR : 0.0F;
    }

    public float getWheelRotationL(Object entity) {
        if (entity == null) {
            return 0.0F;
        }
        if (!this.isvehicle && entity instanceof EntityBogie bogie) {
            EntityTrainBase train = bogie.getTrain();
            if (train != null) {
                return train.wheelRotationL * (bogie.getBogieId() == 0 ? 1.0F : -1.0F);
            }
        }
        return entity instanceof EntityVehicleBase<?> v ? v.wheelRotationL : 0.0F;
    }

    public float getDoorMovementR(Object entity) {
        if (!(entity instanceof EntityVehicleBase<?> v)) {
            return 0.0F;
        }
        return (float) v.doorMoveR / (float) EntityVehicleBase.MAX_DOOR_MOVE;
    }

    public float getDoorMovementL(Object entity) {
        if (!(entity instanceof EntityVehicleBase<?> v)) {
            return 0.0F;
        }
        return (float) v.doorMoveL / (float) EntityVehicleBase.MAX_DOOR_MOVE;
    }

    public int getDoorMoveR(Object entity) {
        return entity instanceof EntityVehicleBase<?> v ? v.doorMoveR : 0;
    }

    public int getDoorMoveL(Object entity) {
        return entity instanceof EntityVehicleBase<?> v ? v.doorMoveL : 0;
    }

    /** 本家 RTM 互換: 転換クロスシート等の座席回転率 (-1.0F ~ 1.0F) */
    public float getSeatRotation(Object entity) {
        if (entity instanceof EntityTrainBase train) {
            return (float) train.seatRotation / (float) EntityTrainBase.MAX_SEAT_ROTATION;
        }
        return 0.0F;
    }

    public float getPantographMovementFront(Object entity) {
        if (!(entity instanceof EntityVehicleBase<?> v)) {
            return 0.0F;
        }
        return (float) v.pantograph_F / (float) EntityVehicleBase.MAX_PANTOGRAPH_MOVE;
    }

    public float getPantographMovementBack(Object entity) {
        if (!(entity instanceof EntityVehicleBase<?> v)) {
            return 0.0F;
        }
        return (float) v.pantograph_B / (float) EntityVehicleBase.MAX_PANTOGRAPH_MOVE;
    }
}
