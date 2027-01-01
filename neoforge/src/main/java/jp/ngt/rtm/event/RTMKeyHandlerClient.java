package jp.ngt.rtm.event;

import com.portofino.realtrainmodunofficial.client.TrainControlKeyMappings;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.network.PacketRTMKey;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** 本家のキーの名前 */
public final class RTMKeyHandlerClient {
    public static final RTMKeyHandlerClient INSTANCE = new RTMKeyHandlerClient();

    public static final KeyMapping KEY_HORN = TrainControlKeyMappings.KEY_HORN;
    public static final KeyMapping KEY_CHIME = TrainControlKeyMappings.KEY_CHIME;
    public static final KeyMapping KEY_ATS = TrainControlKeyMappings.KEY_ATS;
    public static final KeyMapping KEY_EB = TrainControlKeyMappings.KEY_EB;
    public static final KeyMapping KEY_CHIME_NEXT = TrainControlKeyMappings.KEY_CHIME_NEXT;
    public static final KeyMapping KEY_CHIME_PREV = TrainControlKeyMappings.KEY_CHIME_PREV;
    public static final KeyMapping KEY_REVERSER_FORWARD = TrainControlKeyMappings.KEY_REVERSER_FORWARD;
    public static final KeyMapping KEY_REVERSER_BACK = TrainControlKeyMappings.KEY_REVERSER_BACK;
    public static final KeyMapping KEY_PANTOGRAPH = TrainControlKeyMappings.KEY_PANTOGRAPH;
    public static final KeyMapping KEY_DEST_PREV = TrainControlKeyMappings.KEY_DEST_PREV;
    public static final KeyMapping KEY_DEST_NEXT = TrainControlKeyMappings.KEY_DEST_NEXT;

    private RTMKeyHandlerClient() {
    }

    /** サーバーでキーを押したことにする */
    public void sendKeyToServer(byte key, String sound) {
        RTMCore.NETWORK_WRAPPER.sendToServer(new PacketRTMKey(Minecraft.getInstance().player, key, sound));
    }
}
