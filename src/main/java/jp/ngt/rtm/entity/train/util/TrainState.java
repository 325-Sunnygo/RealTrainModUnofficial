package jp.ngt.rtm.entity.train.util;

import java.util.Arrays;

/** jp.ngt.rtm.entity.train.util.TrainState */
public enum TrainState {
    Door_Close(TrainStateType.State_Door.id, 0, "close"),
    Door_OpenRight(TrainStateType.State_Door.id, 1, "open_right"),
    Door_OpenLeft(TrainStateType.State_Door.id, 2, "open_left"),
    Door_OpenAll(TrainStateType.State_Door.id, 3, "open_all"),

    Light_Off(TrainStateType.State_Light.id, 0, "off"),
    Light_Head(TrainStateType.State_Light.id, 1, "on_0"),
    Light_Head_Tail(TrainStateType.State_Light.id, 2, "on_1"),

    Pantograph_Down(TrainStateType.State_Pantograph.id, 0, "down"),
    Pantograph_Up(TrainStateType.State_Pantograph.id, 1, "up"),

    Direction_Front(TrainStateType.State_Direction.id, 0, "front"),
    Direction_Center(TrainStateType.State_Direction.id, 1, "center"),
    Direction_Back(TrainStateType.State_Direction.id, 2, "back"),

    InteriorLight_Off(TrainStateType.State_InteriorLight.id, 0, "off"),
    InteriorLight_On(TrainStateType.State_InteriorLight.id, 1, "on_0"),
    InteriorLight_Rainbow(TrainStateType.State_InteriorLight.id, 2, "on_1"),
    ;

    public final int id;
    public final byte data;
    public final String stateName;
    /** (1.12.2) */
    public final TrainStateType type;

    TrainState(int par1, int par2, String par3) {
        this.id = par1;
        this.type = TrainStateType.get(par1);
        this.data = (byte) par2;
        this.stateName = par3;
    }

    private static final TrainState[] STATES = values();
    private static final TrainStateType[] TYPES = TrainStateType.values();
    private static final TrainStateType[] TYPES_BY_ID = new TrainStateType[16];
    static {
        for (TrainStateType t : TYPES) {
            if (t.id >= 0 && t.id < TYPES_BY_ID.length) {
                TYPES_BY_ID[t.id] = t;
            }
        }
    }

    public static TrainState getState(int par1Id, byte par2Data) {
        for (TrainState state : STATES) {
            if (state.id == par1Id && state.data == par2Data) {
                return state;
            }
        }
        return Door_Close;
    }

    public static TrainStateType getStateType(int par1Id) {
        if (par1Id >= 0 && par1Id < TYPES_BY_ID.length) {
            TrainStateType found = TYPES_BY_ID[par1Id];
            if (found != null) {
                return found;
            }
        }
        return TrainStateType.State_Door;
    }

    public enum TrainStateType {
        State_TrainDir(0, "train_dir", 0, 1),
        State_Notch(1, "notch", -8, 5),
        State_Signal(2, "signal", -1, 127),// 6
        State_Door(4, "door", 0, 3),
        State_Light(5, "light", 0, 2),
        State_Pantograph(6, "pantograph", 0, 1),
        State_ChunkLoader(7, "chunk_loader", 0, 8),
        State_Destination(8, "destination", 0, 127),
        State_Announcement(9, "announcement", 0, 127),
        /** formationinner position(front, ,rear) */
        State_Direction(10, "direction", 0, 2),
        State_InteriorLight(11, "interior_light", 0, 2);

        public final int id;
        public final String stateName;
        public final byte min;
        public final byte max;

        TrainStateType(int par1, String par2, int par3, int par4) {
            this.id = par1;
            this.stateName = par2;
            this.min = (byte) par3;
            this.max = (byte) par4;
        }

        // ---- 1.12.2 本家の TrainStateType にあるメソッド ----

        public static TrainStateType get(int id) {
            for (TrainStateType type : values()) {
                if (type.id == id) {
                    return type;
                }
            }
            return State_TrainDir;
        }

        /** ノッチは車両の減速段数・加速段数で決まる */
        public byte getMin(jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> vehicle) {
            return this == State_Notch && vehicle instanceof jp.ngt.rtm.entity.train.EntityTrainBase train
                    ? (byte) train.getEmergencyBrakeNotch() : this.min;
        }

        public byte getMax(jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> vehicle) {
            return this == State_Notch && vehicle instanceof jp.ngt.rtm.entity.train.EntityTrainBase train
                    && train.getConfig() != null && train.getConfig().accelerateions != null
                    ? (byte) train.getConfig().accelerateions.length : this.max;
        }

        public byte clap(byte value, jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> vehicle) {
            byte low = this.getMin(vehicle);
            byte high = this.getMax(vehicle);
            return value < low ? low : value > high ? high : value;
        }

        // ---- originalscriptcompatibility ---- original script TrainStat…
        public static final TrainStateType Direction = State_TrainDir;
        public static final TrainStateType Notch = State_Notch;
        public static final TrainStateType Signal = State_Signal;
        public static final TrainStateType Door = State_Door;
        public static final TrainStateType Light = State_Light;
        public static final TrainStateType Pantograph = State_Pantograph;
        public static final TrainStateType ChunkLoader = State_ChunkLoader;
        public static final TrainStateType Destination = State_Destination;
        public static final TrainStateType Announcement = State_Announcement;
        public static final TrainStateType Role = State_Direction;
        public static final TrainStateType InteriorLight = State_InteriorLight;
    }
}
