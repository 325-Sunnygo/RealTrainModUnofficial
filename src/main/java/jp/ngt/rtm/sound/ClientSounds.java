package jp.ngt.rtm.sound;

import jp.ngt.ngtlib.sound.MovingSoundBase;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 本家 ClientProxy.playSound と、サーバーから届いた音の再生。 */
public final class ClientSounds {
    private ClientSounds() {
    }

    public static ResourceLocation location(String domain, String path) {
        return new jp.ngt.mccompat.ResourceLocation(domain, path).toReal();
    }

    /** 1.7.10 の ResourceLocation (大文字や日本語を含みうる) を、読み込んだ sounds.json と同じ変換に通す */
    public static ResourceLocation location(Object sound) {
        if (sound instanceof ResourceLocation location) {
            return location;
        }
        if (sound instanceof jp.ngt.mccompat.ResourceLocation location) {
            return location.toReal();
        }
        return new jp.ngt.mccompat.ResourceLocation(String.valueOf(sound)).toReal();
    }

    public static void play(Entity entity, Object sound, float volume, float pitch, float range) {
        start(new MovingSoundEntity(entity, sound, false, range), volume, pitch);
    }

    public static void play(BlockEntity tile, Object sound, float volume, float pitch, float range) {
        start(new MovingSoundTileEntity(tile, location(sound), false, range), volume, pitch);
    }

    private static void start(MovingSoundCustom<?> sound, float volume, float pitch) {
        sound.setVolume(volume);
        sound.setPitch(pitch);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    /** World.playSoundEffect: その場に置いたまま動かない音。列車の音量設定は掛からない。 */
    public static void playAt(double x, double y, double z, Object sound, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new PositionedSound(location(sound), x, y, z, volume, pitch));
    }

    private static final class PositionedSound extends MovingSoundBase {
        private PositionedSound(ResourceLocation location, double x, double y, double z, float volume, float pitch) {
            super(location);
            this.x = x;
            this.y = y;
            this.z = z;
            this.volume = volume;
            this.pitch = pitch;
        }
    }
}
