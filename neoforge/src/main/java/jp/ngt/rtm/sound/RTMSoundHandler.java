package jp.ngt.rtm.sound;

import net.minecraft.client.Minecraft;

import java.util.List;

/** パックの音の一覧 */
public final class RTMSoundHandler {
    private RTMSoundHandler() {
    }

    /** パックの sound_ ドメインの音。スクリプトからは ALL_OGG_FILES */
    public static List<String> getALL_OGG_FILES() {
        return Minecraft.getInstance().getSoundManager().getAvailableSounds().stream()
            .filter(id -> id.getNamespace().startsWith("sound_")).map(Object::toString).sorted().toList();
    }
}
