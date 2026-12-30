package jp.ngt.rtm;

/** jp.ngt.rtm.RTMCore */
@SuppressWarnings("unused")
public final class RTMCore {
    public static final String MODID = "RTM";
    public static final String NAME = "RealTrainMod";
    public static final String VERSION = "1.7.10.41 KaizPatchX/remaster-1.21.1";

    /** RTMCore.proxy (CommonProxy/ClientProxy) */
    public static final RTMProxy proxy = new RTMProxy();

    /** driving key (script keyinput ) */
    public static final byte KEY_Forward = 0;
    public static final byte KEY_Back = 1;
    public static final byte KEY_Horn = 2;
    public static final byte KEY_Chime = 3;
    public static final byte KEY_ControlPanel = 4;
    public static final byte KEY_Fire = 5;
    public static final byte KEY_ATS = 6;
    public static final byte KEY_LEFT = 7;
    public static final byte KEY_RIGHT = 8;
    public static final byte KEY_JUMP = 9;
    public static final byte KEY_SNEAK = 10;
    public static final byte KEY_EB = 11;

    /** for */
    public static final String EDIT_VEHICLE = "editVehicle";
    public static final String EDIT_RAIL = "editRail";
    public static final String DRIVE_TRAIN = "driveTrain";
    public static final String CHANGE_MODEL = "changeModel";
    public static final String EDIT_ORNAMENT = "editOrnament";

    /** send packet ( model use) */
    public static final int PacketSize = 512;
    public static final int PACKET_SIZE = 512;
    public static final int BUILD_NO = 43;
    public static final String USE_RAZER = "useRazer";
    public static final String USE_GUN = "useGun";
    public static final String USE_CANNON = "useCannon";
    public static final int ATOMIC_BOM_META = 2;

    // 1.12.2 本家では RTMCore にある設定値。スクリプトからは RTMCore.smoothing のように読める
    public static boolean getSmoothing() { return RTMConfig.smoothing; }
    public static float getTrainSoundVol() { return RTMConfig.trainSoundVol; }
    public static float getGunSoundVol() { return RTMConfig.gunSoundVol; }
    public static short getRailGeneratingDistance() { return RTMConfig.railGeneratingDistance; }
    public static short getRailGeneratingHeight() { return RTMConfig.railGeneratingHeight; }
    public static short getMarkerDisplayDistance() { return RTMConfig.markerDisplayDistance; }

    public static boolean getGunBreakBlock() { return RTMConfig.gunBreakBlock; }
    public static boolean getDeleteBat() { return RTMConfig.deleteBat; }
    public static boolean getUseServerModelPack() { return RTMConfig.useServerModelPack; }
    public static boolean getVersionCheck() { return RTMConfig.versionCheck; }
    public static int getMirrorTextureSize() { return RTMConfig.mirrorTextureSize; }
    public static byte getMirrorRenderingFrequency() { return RTMConfig.mirrorRenderingFrequency; }
    public static int getConnectorSearchRange() { return 128; }
    public static jp.ngt.ngtlib.NGTCore.NetworkWrapper getNETWORK_WRAPPER() { return jp.ngt.ngtlib.NGTCore.NETWORK_WRAPPER; }

    // GUI ID original reference script for value
    public static short guiIdSelectEntityModel = 0;
    public static short guiIdSelectTileEntityModel = 1;
    public static short guiIdSelectItemModel = 2;
    public static short guiIdRailItemSettings = 3;
    public static short guiIdFreightCar = 4;
    public static short guiIdItemContainer = 5;
    public static short guiIdSelectTexture = 6;
    public static short guiIdTrainControlPanel = 7;
    public static short guiIdTrainWorkBench = 8;
    public static short guiIdSignalConverter = 9;
    public static short guiIdTicketVendor = 10;
    public static short guiIdStation = 11;
    public static short guiIdPaintTool = 12;
    public static short guiIdMovingMachine = 13;
    public static short guiIdTurnplate = 14;
    public static short guiIdNPC = 15;
    public static short guiIdMotorman = 16;
    public static short guiIdRailMarker = 17;
    public static short guiIdSpeaker = 18;
    public static short guiIdCamera = 19;
    public static short guiIdChangeOffset = 20;

    public static short guiIdMarkerItemSettings = 21;
    public static short guiIdDataForm = 22;
    public static short guiIdSelectTileEntityTexture = 23;
    public static short guiIdSelectItemTexture = 24;
    public static short guiIdSignboard = 25;
    public static short guiIdConvertModel = 26;
    public static short guiIdDecoration = 27;

    /** (本家では mod 本体) */
    public static final RTMCore instance = new RTMCore();

    private RTMCore() {
    }
}
