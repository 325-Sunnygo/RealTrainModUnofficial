package jp.ngt.rtm.sound;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTJson;
import jp.ngt.ngtlib.io.NGTText;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.network.PacketNotice;

import java.io.File;
import java.util.Arrays;

/** 番号で選ぶ音の一覧 (1.12.2) */
public final class SpeakerSounds {
    public static final int MAX_SOUND_ID = 64;
    private static final SpeakerSounds CLIENT = new SpeakerSounds(false);
    private static final SpeakerSounds SERVER = new SpeakerSounds(true);

    private final File file = new File(NGTFileLoader.getModsDir().get(0), "rtm/speaker_sounds.json");
    private final boolean server;
    private String[] sounds = new String[MAX_SOUND_ID];

    private SpeakerSounds(boolean server) {
        this.server = server;
        if (server && this.file.exists()) {
            this.sounds = Arrays.copyOf(NGTJson.getObjectFromJson(NGTText.readText(this.file, false, ""), String[].class), MAX_SOUND_ID);
        }
    }

    public static SpeakerSounds getInstance(boolean server) {
        return server ? SERVER : CLIENT;
    }

    /** 全部を相手へ送る */
    public void syncSoundList() {
        for (int i = 0; i < this.sounds.length; ++i) {
            if (this.sounds[i] != null) {
                this.setSound(i + 1, this.sounds[i], true);
            }
        }
    }

    public String getSound(int id) {
        return this.sounds[id - 1];
    }

    public void setSound(int id, String sound, boolean sync) {
        this.sounds[id - 1] = sound;
        String message = "speaker," + id + "," + sound;
        if (this.server) {
            this.file.getParentFile().mkdirs();
            NGTJson.writeToJson(NGTJson.getJsonFromObject(this.sounds), this.file);
            RTMCore.NETWORK_WRAPPER.sendToAll(new PacketNotice(PacketNotice.Side_CLIENT, message));
        } else if (sync) {
            RTMCore.NETWORK_WRAPPER.sendToServer(new PacketNotice(PacketNotice.Side_SERVER, message));
        }
    }

    public void onGetPacket(String message, boolean sync) {
        String[] parts = message.split(",", 3);
        int id = Integer.parseInt(parts[1]);
        if (id > 0 && id <= MAX_SOUND_ID) {
            this.setSound(id, parts[2], sync);
        }
    }
}
