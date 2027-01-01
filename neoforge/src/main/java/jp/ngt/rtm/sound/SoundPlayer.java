package jp.ngt.rtm.sound;

import jp.ngt.rtm.RTMConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 踏切の警報音 */
public class SoundPlayer {
    private SoundPlayer() {
    }

    public void playSound(BlockEntity tile, ResourceLocation src, boolean repeat) {
    }

    public void stopSound() {
    }

    public boolean isPlaying() {
        return false;
    }

    public static SoundPlayer create() {
        return create(net.neoforged.fml.loading.FMLEnvironment.dist.isClient());
    }

    public static SoundPlayer create(boolean client) {
        return client ? new SoundPlayerClient() : new SoundPlayer();
    }

    private static class SoundPlayerClient extends SoundPlayer {
        private MovingSoundTileEntity sound;

        @Override
        public void playSound(BlockEntity tile, ResourceLocation src, boolean repeat) {
            if (this.sound != null) {
                this.stopSound();
            }
            this.sound = new MovingSoundTileEntity(tile, src, repeat, RTMConfig.crossingGateSoundRange);
            net.minecraft.client.Minecraft.getInstance().getSoundManager().play(this.sound);
        }

        @Override
        public void stopSound() {
            if (this.sound != null) {
                this.sound.stop();
                this.sound = null;
            }
        }

        @Override
        public boolean isPlaying() {
            return this.sound != null;
        }
    }
}
