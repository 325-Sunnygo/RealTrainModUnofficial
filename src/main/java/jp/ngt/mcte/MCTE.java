package jp.ngt.mcte;

import net.minecraft.world.item.Item;

/** MCTE (Minecraft Train Editor) scriptcompatibility */
@SuppressWarnings("unused")
public final class MCTE {
    private MCTE() {
    }

    public static final String MODID = "MCTE";
    public static final String VERSION = "1.7.10.16 KaizPatchX/remaster-1.21.1";

    // GUI ID (original value)
    public static short guiIdEditor = 1700;
    public static short guiIdGenerator = 1701;
    public static short guiIdPainter = 1702;
    public static short guiIdItemMiniature = 1703;

    public static final byte KEY_EditMode = 0;
    public static final byte KEY_Clear = 6;
    public static final byte KEY_EditMenu = 7;
    public static final byte KEY_Undo = 8;

    /** */
    public static final String USE_EDITOR = "useEditor";
    /** Undo keepcount */
    public static int numberOfUndo;
    /** rotation */
    public static int rotationInterval = 15;

    public static Item itemMiniature;
    /** miniature: MCTE.miniature sameitem */
    public static Item miniature;

    static {
        try {
            itemMiniature = miniature =
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.MINIATURE_ITEM.get();
        } catch (Throwable t) {
            jp.ngt.ngtlib.io.NGTLog.debug("[MCTE] item statics not ready: " + t);
        }
    }
}
