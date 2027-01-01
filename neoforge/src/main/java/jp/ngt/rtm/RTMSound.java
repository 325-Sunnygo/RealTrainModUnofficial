package jp.ngt.rtm;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.rtm.sound.SoundObj;
import net.minecraft.world.level.block.SoundType;

import java.util.List;

/** 音の名前 (1.12.2) */
public final class RTMSound {
    public static final String EMPTY = "rtm:sounds/none.ogg";
    public static final String LEVER = "rtm:sounds/train/lever.ogg";
    public static final String ATS = "rtm:sounds/train/ats.ogg";
    public static final String ATS_BELL = "rtm:sounds/train/ats_bell.ogg";
    public static final String CP_FIN = "rtm:sounds/train/cp_fin.ogg";
    public static final String JOINT = "rtm:sounds/train/joint.ogg";
    public static final String JOINT_REVERB = "rtm:sounds/train/joint_reverb.ogg";
    public static final String GUN = "rtm:sounds/item/gun.ogg";

    public static final SoundObj BLOCK_METAL = new SoundObj("rtm:block.metal");
    public static final SoundType SOUND_METAL2 = RTMSoundTypes.METAL2;

    private static List<String> oggFiles;

    private RTMSound() {
    }

    /** ALL_OGG_FILES: パックの音の一覧。使う時に調べる */
    public static synchronized List<String> getALL_OGG_FILES() {
        if (oggFiles == null) {
            oggFiles = NGTFileLoader.findPackEntries(name -> name.startsWith("assets/") && name.contains("/sounds/") && name.endsWith(".ogg")).stream()
                .map(entry -> entry.entryName().substring("assets/".length()).replaceFirst("/", ":")).distinct().toList();
        }
        return oggFiles;
    }

    /** パックの入れ替え */
    public static synchronized void registerSoundDomains() {
        oggFiles = null;
    }
}
