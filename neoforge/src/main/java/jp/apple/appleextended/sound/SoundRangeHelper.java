package jp.apple.appleextended.sound;

import net.minecraft.client.Minecraft;

/** 遠さで下がる音量 */
public final class SoundRangeHelper {
    private static final float DEFAULT_RANGE = 16.0F;

    private SoundRangeHelper() {
    }

    public static float calcVolume(float baseVolume, float soundRange, float x, float y, float z) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return baseVolume;
        }
        float distance = (float) Math.sqrt(player.distanceToSqr(x, y, z));
        if (distance >= soundRange) {
            return 0.0F;
        }
        // 16 までは下がらない
        float near = soundRange >= DEFAULT_RANGE ? DEFAULT_RANGE : 0.0F;
        return distance <= near ? baseVolume : baseVolume * (soundRange - distance) / (soundRange - near);
    }
}
