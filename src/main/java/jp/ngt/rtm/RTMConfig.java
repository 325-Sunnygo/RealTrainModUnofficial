package jp.ngt.rtm;

/** jp.ngt.rtm.RTMConfig (rail only) */
@SuppressWarnings("unused")
public final class RTMConfig {
    // setcategory (original)
    public static final String CATEGORY_SOUND = "Sound";
    public static final String CATEGORY_RAIL = "Rail";
    public static final String CATEGORY_ITEM = "Item";
    public static final String CATEGORY_ENTITY = "Entity";
    public static final String CATEGORY_MODEL = "Model";
    public static final String CATEGORY_MOD = "MOD";
    public static final String CATEGORY_BLOCK = "Block";
    public static final String CATEGORY_MARKER = "Marker";
    public static final String CATEGORY_LOAD = "Load";

    /** railgeneratedistance (default:64, max:256) */
    public static short railGeneratingDistance = 64;
    /** railgenerateheight (default:8, max:256) */
    public static short railGeneratingHeight = 8;

    public static short markerDisplayDistance = 100;

    // (0.0 1.0) original 0 100 config value /100
    public static float trainSoundVol = 1.0F;
    public static float gunSoundVol = 1.0F;
    public static byte crossingGateSoundType;
    public static boolean expandPlayableSoundCount = true;

    // distance (block)
    public static float trainRunningSoundRange = 48.0F;
    public static float trainJointSoundRange = 48.0F;
    public static float trainBrakeReleaseSoundRange = 32.0F;
    public static float trainHornSoundRange = 96.0F;
    public static float crossingGateSoundRange = 32.0F;

    public static boolean gunBreakBlock = true;
    public static boolean deleteBat;
    public static boolean useServerModelPack;
    public static boolean versionCheck = true;
    /** model (normal ) */
    public static boolean smoothing = true;
    public static boolean use1122Marker;
    public static boolean markerDistanceMoreRealPosition = true;

    public static int mirrorTextureSize = 512;
    public static byte mirrorRenderingFrequency = 1;
    /** model loadspeed (1: 2: 3: ) */
    public static int loadSpeed = 2;
    public static int fixRTMCachedModelMemoryLimitMiB = 256;
    public static int fixRTMCachedModelProtectSeconds = 10;

    private RTMConfig() {
    }
}
