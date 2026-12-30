package jp.ngt.rtm.modelpack.cfg;

public class VehicleConfig extends VehicleBaseConfig implements IConfigWithType {
    public static final String TYPE = "ModelVehicle";

    /**
     * name( )
     */
    private String name;
    /**
     * model
     */
    public ModelSource model;
    /**
     * Car, Plane, Ship
     */
    public String vehicleType;

    //or less count array{OnGround, InAir}
    /**
     * Comment translated.
     */
    private float[] friction;
    /**
     * speed
     */
    private float[] acceleration;
    /**
     * speed
     */
    private float[] maxSpeed;
    /**
     * Y rotation
     */
    private float[] maxYaw;
    /**
     * count
     */
    //private float[] speedCoefficient;
    private float[] yawCoefficient;
    private float[] pitchCoefficient;
    private float[] rollCoefficient;
    public boolean changeYawOnStopping;
    /** (1.12.2) */
    public float[] vibration = {0.0F, 0.0F};
    public float hoveringSpeed;
    public float[] gripPos;
    public float connectionDistance;

    @Override
    public void init() {
        super.init();

        if (this.playerPos == null || this.playerPos.length != 1) {
            this.playerPos = new float[][]{{0.0F, 0.0F, 0.0F}};
        }
    }

    @Override
    public ModelSource getModel() {
        return this.model;
    }

    public float getFriction(boolean onGround) {
        if (this.friction == null) {
            return 0.9F;
        }
        return this.friction[onGround ? 0 : 1];
    }

    public float getAcceleration(boolean onGround) {
        if (this.acceleration == null) {
            return 0.0125F;
        }
        return this.acceleration[onGround ? 0 : 1];
    }

    public float getMaxSpeed(boolean onGround) {
        if (this.maxSpeed == null) {
            return 0.8F;
        }
        return this.maxSpeed[onGround ? 0 : 1];
    }

    public float getMaxYaw(boolean onGround) {
        if (this.maxYaw == null) {
            return 15.0F;
        }
        return this.maxYaw[onGround ? 0 : 1];
    }

	/*public float getSpeedCoefficient(boolean onGround)
	{
		if(this.speedCoefficient == null){return 5.0F;}
		return this.speedCoefficient[onGround ? 0 : 1];
	}*/

    public float getYawCoefficient(boolean onGround) {
        if (this.yawCoefficient == null) {
            return 4.5F;
        }
        return this.yawCoefficient[onGround ? 0 : 1];
    }

    public float getPitchCoefficient(boolean onGround) {
        if (this.pitchCoefficient == null) {
            return 2.5F;
        }
        return this.pitchCoefficient[onGround ? 0 : 1];
    }

    public float getRollCoefficient(boolean onGround) {
        if (this.rollCoefficient == null) {
            return 45.0F;
        }
        return this.rollCoefficient[onGround ? 0 : 1];
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getModelType() {
        return TYPE;
    }

    public static VehicleConfig getDummy() {
        VehicleConfig cfg = new VehicleConfig();
        cfg.name = "dummy";
        cfg.vehicleType = "N";
        cfg.init();
        return cfg;
    }

    /** RTMU: (VehicleConfigAdapter) from name set */
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getSubType() {
        return this.vehicleType;
    }
}