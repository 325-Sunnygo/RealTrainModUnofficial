package jp.ngt.rtm;

import jp.ngt.rtm.modelpack.ResourceType;
import jp.ngt.rtm.modelpack.cfg.*;
import jp.ngt.rtm.modelpack.modelset.*;

/** モデルの種類 */
@SuppressWarnings("unused")
public final class RTMResource {
    private RTMResource() {
    }

    public static final ResourceType FIREARM = new ResourceType("ModelFirearm", FirearmConfig.class, ModelSetFirearm.class, false).setDefault("40cmArtillery");
    public static final ResourceType RAIL = new ResourceType("ModelRail", RailConfig.class, ModelSetRail.class, false).setDefault("1067mm_Wood");
    public static final ResourceType SIGNAL = new ResourceType("ModelSignal", SignalConfig.class, ModelSetSignal.class, false).setDefault("4colorB");
    public static final ResourceType CONTAINER = new ResourceType("ModelContainer", ContainerConfig.class, ModelSetContainer.class, false).setDefault("19g_JRF_0");
    public static final ResourceType NPC = new ResourceType("ModelNPC", NPCConfig.class, ModelSetNPC.class, false).setDefault("MannequinNGT01");
    public static final ResourceType WIRE = new ResourceType("ModelWire", WireConfig.class, ModelSetWire.class, false).setDefault("BasicWireBlack");
    public static final ResourceType SIGNBOARD = new ResourceType("SignBoard", SignboardConfig.class, TextureSetSignboard.class, false).setDefault("textures/signboard/ngt_a01.png");
    public static final ResourceType FLAG = new ResourceType("Flag", FlagConfig.class, TextureSetFlag.class, false).setDefault("textures/flag/flag_RTM3Anniversary.png");
    public static final ResourceType RRS = new ResourceType("RRS", RRSConfig.class, TextureSetRRS.class, false).setCustomLoading(true).setDefault("textures/rrs/rrs_01.png");
    public static final ResourceType MECHANISM = new ResourceType("ModelMechanism", MechanismConfig.class, ModelSetMechanism.class, false).setDefault("gear_1000mm");

    public static final ResourceType CONNECTOR = new ResourceType("ModelConnector", ConnectorConfig.class, ModelSetConnector.class, true);
    public static final ResourceType CONNECTOR_RELAY = CONNECTOR.getSubType("Relay").setDefault("Insulator01");
    public static final ResourceType CONNECTOR_INPUT = CONNECTOR.getSubType("Input").setDefault("Input01");
    public static final ResourceType CONNECTOR_OUTPUT = CONNECTOR.getSubType("Output").setDefault("Output01");

    public static final ResourceType MACHINE = new ResourceType("ModelMachine", MachineConfig.class, ModelSetMachine.class, true);
    public static final ResourceType MACHINE_GATE = MACHINE.getSubType("Gate").setDefault("CrossingGate01L");
    public static final ResourceType MACHINE_POINT = MACHINE.getSubType("Point").setDefault("Point01M");
    public static final ResourceType MACHINE_TURNSTILE = MACHINE.getSubType("Turnstile").setDefault("Turnstile01");
    public static final ResourceType MACHINE_VENDOR = MACHINE.getSubType("Vendor").setDefault("Vendor01");
    public static final ResourceType MACHINE_LIGHT = MACHINE.getSubType("Light").setDefault("SearchLight01");
    public static final ResourceType MACHINE_BUMPINGPOST = MACHINE.getSubType("BumpingPost").setDefault("BumpingPost_Type2");
    public static final ResourceType MACHINE_ANTENNA_SEND = MACHINE.getSubType("Antenna_Send").setDefault("ATC_01");
    public static final ResourceType MACHINE_ANTENNA_RECEIVE = MACHINE.getSubType("Antenna_Receive").setDefault("TrainDetector_01");
    public static final ResourceType MACHINE_SPEAKER = MACHINE.getSubType("Speaker").setDefault("Speaker01");

    public static final ResourceType ORNAMENT = new ResourceType("ModelOrnament", OrnamentConfig.class, ModelSetOrnament.class, true);
    public static final ResourceType ORNAMENT_LAMP = ORNAMENT.getSubType("Lamp").setDefault("Fluorescent01");
    public static final ResourceType ORNAMENT_STAIR = ORNAMENT.getSubType("Stair").setDefault("ScaffoldStair01");
    public static final ResourceType ORNAMENT_SCAFFOLD = ORNAMENT.getSubType("Scaffold").setDefault("Scaffold01");
    public static final ResourceType ORNAMENT_POLE = ORNAMENT.getSubType("Pole").setDefault("LinePole01");
    public static final ResourceType ORNAMENT_PIPE = ORNAMENT.getSubType("Pipe").setDefault("Pipe01");
    public static final ResourceType ORNAMENT_PLANT = ORNAMENT.getSubType("Plant").setDefault("Tree01");

    public static final ResourceType TRAIN = new ResourceType("ModelTrain", TrainConfig.class, ModelSetTrain.class, true);
    public static final ResourceType TRAIN_EC = TRAIN.getSubType("EC").setDefault("223-2000_M");
    public static final ResourceType TRAIN_DC = TRAIN.getSubType("DC").setDefault("kiha600");
    public static final ResourceType TRAIN_CC = TRAIN.getSubType("CC").setDefault("koki100");
    public static final ResourceType TRAIN_TC = TRAIN.getSubType("TC").setDefault("torpedo-car");
    public static final ResourceType TRAIN_TEST = TRAIN.getSubType("Test").setDefault("objTest");

    public static final ResourceType VEHICLE = new ResourceType("ModelVehicle", VehicleConfig.class, ModelSetVehicle.class, true);
    public static final ResourceType VEHICLE_CAR = VEHICLE.getSubType("Car").setDefault("CV33");
    public static final ResourceType VEHICLE_PLANE = VEHICLE.getSubType("Plane").setDefault("NGT-1");
    public static final ResourceType VEHICLE_SHIP = VEHICLE.getSubType("Ship").setDefault("WoodBoat");
    public static final ResourceType VEHICLE_TROLLEY = VEHICLE.getSubType("Trolley").setDefault("trolley");
    public static final ResourceType VEHICLE_LIFT = VEHICLE.getSubType("Lift").setDefault("lift_1seat");
}
