package jp.ngt.rtm.modelpack.cfg;

import java.util.stream.IntStream;

public abstract class VehicleBaseConfig extends ModelConfig {
    /**
     * {width, height}
     */
    protected float[] size;

    /**
     * direction texture path
     */
    public String rollsignTexture;
    /**
     * direction name
     */
    public String[] rollsignNames;
    public Rollsign[] rollsigns;

    /**
     * [ ][ state ]
     */
    public String[][] customButtons;
    /**
     * [ ]
     */
    public String[] customButtonTips;

    public VehicleParts[] door_left;
    public VehicleParts[] door_right;
    public VehicleParts[] pantograph_front;
    public VehicleParts[] pantograph_back;

    /**
     * stop
     */
    public String sound_Stop;
    /**
     * stop-
     */
    public String sound_S_A;
    /**
     * Comment translated.
     */
    public String sound_Acceleration;
    /**
     * Comment translated.
     */
    public String sound_Deceleration;
    /**
     * -stop
     */
    public String sound_D_S;
    /**
     * Comment translated.
     */
    public String sound_Horn;
    public String sound_DoorOpen;
    public String sound_DoorClose;

    /**
     * ATS
     */
    public String sound_ATSChime;
    public String sound_ATSBell;

    /**
     * inner {name, sound}
     */
    public String[][] sound_Announcement;

    public String soundScriptPath;

    /**
     * <br>
     * {float x, float y, float z, String name, int min, int max, float speed}<br>
     */
    public Object[][] smoke;

    /**
     * front
     */
    public Light[] headLights;
    /**
     * Comment translated.
     */
    public Light[] tailLights;
    /**
     * inner
     */
    public Light[] interiorLights;

    /**
     * position {x, y, z, type}<br>
     * <br>
     * type type <br>
     * 0: <br>
     * 1: modeldisplay <br>
     * 2: modeldisplay vehiclemodel for )<br>
     * 3: ( implementation)<br>
     * 4: modeldisplay
     */
    protected float[][] slotPos;
    @Deprecated
    protected int[][] seatPos;
    /**
     * position{x, y, z}
     */
    public float[][] playerPos;

    /**
     * driving display
     */
    public boolean notDisplayCab;

    public float wheelRotationSpeed;

    // ---- RTMU (original Gson JSON key reflect ) ----
    /** (front / / inner ) rendering lights */
    public boolean renderLight;
    /** (direction same ) */
    public String typeSignTexture;
    public String[] typeSignNames;
    public Rollsign[] typeSigns;
    /** format ( customButtons outer compatibilitykey) */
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


    /**
     * direction position class
     */
    public static class Rollsign {
        /**
         * direction <br>
         * textureup direction ( all) <br>
         * {uMin, uMax, vMin, vMax}<br>
         * uv 0.0~1.0 value<br>
         */
        public float[] uv;

        /**
         * direction position multiple <br>
         * texture vertex4 <br>
         * {{{ 1(x,y,z)},{ 2},{ 3},{ 4}}, ...}
         */
        public float[][][] pos;

        /**
         * direction
         */
        public boolean doAnimation;
        /**
         * Comment translated.
         */
        public boolean disableLighting;
    }

    public static class Light {
        public byte type;
        public int color;
        public float[] pos;
        public float r;
        /**
         * Comment translated.
         */
        public boolean reverse;
    }

    public static class VehicleParts extends Parts {
        public VehicleParts[] childParts;
        /**
         * movement:{x, y, z}<br>
         * rotation:{angle, vecX, vecY, vecZ}
         */
        public float[][] transform;
    }
}
