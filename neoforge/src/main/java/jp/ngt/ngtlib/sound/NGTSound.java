package jp.ngt.ngtlib.sound;

import jp.ngt.mccompat.forge.Side;
import jp.ngt.ngtlib.event.TickProcessQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;

/** 音を次の tick で鳴らす (1.12.2) */
public class NGTSound {
    public static void playSound(SoundInstance sound) {
        TickProcessQueue.getInstance(Side.CLIENT).add(world -> {
            Minecraft.getInstance().getSoundManager().play(sound);
            return true;
        });
    }
}
