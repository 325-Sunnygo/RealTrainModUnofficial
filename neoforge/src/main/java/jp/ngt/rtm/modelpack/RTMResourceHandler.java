package jp.ngt.rtm.modelpack;

import com.portofino.realtrainmodunofficial.client.sound.ExternalSoundPackBridge;

import java.util.List;

/** モデルパックの sounds.json。読み込みは ExternalSoundPackBridge */
public class RTMResourceHandler {
    /** 読んだ sound_ のドメイン */
    public static List<String> registerSounds() {
        return ExternalSoundPackBridge.generatedNamespaces().stream().filter(domain -> domain.startsWith("sound_")).sorted().toList();
    }
}
