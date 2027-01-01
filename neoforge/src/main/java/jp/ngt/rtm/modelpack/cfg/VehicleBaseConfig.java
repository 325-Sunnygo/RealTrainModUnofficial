package jp.ngt.rtm.modelpack.cfg;

import java.util.stream.IntStream;

/** 乗り物の JSON の共通部分 */
public abstract class VehicleBaseConfig extends ModelConfig {
    protected float[] size;

    public String rollsignTexture;
    public String[] rollsignNames;
    public Rollsign[] rollsigns;

    public String[][] customButtons;
    public String[] customButtonTips;

    public VehicleParts[] door_left;
    public VehicleParts[] door_right;
    public VehicleParts[] pantograph_front;
    public VehicleParts[] pantograph_back;

    public String sound_Stop;
    public String sound_S_A;
    public String sound_Acceleration;
    public String sound_Deceleration;
    public String sound_D_S;
    public String sound_Horn;
    public String sound_DoorOpen;
    public String sound_DoorClose;

    public String sound_ATSChime;
    public String sound_ATSBell;

    public String[][] sound_Announcement;

    public String soundScriptPath;

    public Object[][] smoke;

    public Light[] headLights;
    public Light[] tailLights;
    public Light[] interiorLights;

    protected float[][] slotPos;
    @Deprecated
    protected int[][] seatPos;
    public float[][] playerPos;

    public boolean notDisplayCab;

    public float wheelRotationSpeed;

    public boolean renderLight;
    public String typeSignTexture;
    public String[] typeSignNames;
    public Rollsign[] typeSigns;
    public String[] customButtonNames;
    public String[] buttonNames;
    public String[] buttons;

    @Override
    public void init() {
        super.init();

        if (this.size == null) {
            this.size = new float[]{2.75F, 1.25F};
        }

        if (this.slotPos == null) {
            if (this.seatPos != null) {
                this.slotPos = new float[this.seatPos.length][];
                IntStream.range(0, this.slotPos.length).forEach(i -> {
                    float x = (float) this.seatPos[i][0] * 0.0625F;
                    float y = (float) this.seatPos[i][1] * 0.0625F;
                    float z = (float) this.seatPos[i][2] * 0.0625F;
                    float type = (float) this.seatPos[i][3];
                    this.slotPos[i] = new float[]{x, y, z, type};
                });
            } else {
                this.slotPos = new float[][]{};
            }
        }

        if (this.playerPos == null) {
            this.playerPos = new float[][]{{0.8F, 0.0F, 9.187F}, {-0.8F, 0.0F, -9.187F}};
        }

        if (this.wheelRotationSpeed <= 0.0F) {
            this.wheelRotationSpeed = 1.0F;
        }

        if (this.customButtons == null) {
            this.customButtons = new String[][]{};
        }

        if (this.customButtonTips == null) {
            this.customButtonTips = new String[this.customButtons.length];
        }
    }

    public abstract ModelSource getModel();

    public float[] getSize() {
        return this.size;
    }

    public float[][] getSlotPos() {
        return this.slotPos;
    }

    public float[][] getPlayerPos() {
        return this.playerPos;
    }

    public static class Rollsign {
        public float[] uv;

        public float[][][] pos;

        public boolean doAnimation;
        public boolean disableLighting;

        public Rollsign() {
        }

        public Rollsign(VehicleBaseConfig outer) {
        }
    }

    public static class Light {
        public byte type;
        public int color;
        public float[] pos;
        public float r;
        public boolean reverse;

        public Light() {
        }

        public Light(VehicleBaseConfig outer) {
        }
    }

    public static class VehicleParts extends Parts {
        public VehicleParts[] childParts;
        public float[][] transform;

        public VehicleParts() {
        }

        public VehicleParts(VehicleBaseConfig outer) {
        }
    }
}
