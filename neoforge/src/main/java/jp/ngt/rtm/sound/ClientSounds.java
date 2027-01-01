package jp.ngt.rtm.sound;

import jp.ngt.ngtlib.sound.MovingSoundBase;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 音の再生 */
public final class ClientSounds {
    private ClientSounds() {
    }

    public static ResourceLocation location(String domain, String path) {
        return new jp.ngt.mccompat.ResourceLocation(domain, path).toReal();
    }

    /** 名前を sounds.json と同じ変換に通す */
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
        if (entity instanceof jp.ngt.rtm.entity.train.EntityBogie bogie && String.valueOf(sound).contains("joint")) {
            jp.apple.appleextended.train.render.TrainBodySway.onJoint(bogie);
        }
        start(new MovingSoundEntity(entity, sound, false, range), volume, pitch);
    }

    public static void play(BlockEntity tile, Object sound, float volume, float pitch, float range) {
        start(new MovingSoundTileEntity(tile, location(sound), false, range), volume, pitch);
    }

    public static void start(MovingSoundCustom<?> sound, float volume, float pitch) {
        if (jp.apple.appleextended.config.AppleConfig.isBlocked(sound.getLocation().getPath())) {
            return;
        }
        sound.setVolume(volume);
        sound.setPitch(pitch);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    /** 動かない音 */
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
