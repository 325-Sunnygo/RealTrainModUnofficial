package jp.ngt.ngtlib.util;

import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.Minecraft;

/** 本家 NGTUtilClient */
@SuppressWarnings("unused")
public final class NGTUtilClient {
    private NGTUtilClient() {
    }

    public static jp.ngt.mccompat.Minecraft getMinecraft() {
        jp.ngt.mccompat.Minecraft.refresh();
        return jp.ngt.mccompat.Minecraft.func_71410_x();
    }

    public static Minecraft getRealMinecraft() {
        return Minecraft.getInstance();
    }

    public static jp.ngt.mccompat.PlayerCompat getClientPlayer() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return null;
        }
        jp.ngt.mccompat.PlayerCompat compat = jp.ngt.mccompat.PlayerCompat.of(player);
        compat.refresh();
        return compat;
    }

    public static Object getClientWorld() {
        net.minecraft.world.level.Level level = Minecraft.getInstance().level;
        return level != null ? new jp.ngt.mccompat.WorldCompat(level) : null;
    }

    public static void bindTexture(Object texture) {
        GLRecorder r = GLRecorder.active();
        if (r != null) r.bindTexture(com.portofino.realtrainmodunofficial.client.render.PackTextures.bound(texture));
    }

    public static boolean usingShader() {
        // Iris が有効か
        return com.portofino.realtrainmodunofficial.client.ShaderCompat.isShaderPackInUse();
    }

    public static int getLightValue(Object world, int x, int y, int z) {
        return jp.ngt.ngtlib.util.NGTUtil.getLightValue(world, x, y, z);
    }

    public static void playSound(Object soundName, float volume, float pitch) {
        try {
            String name = String.valueOf(soundName);
            net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(name);
            if (rl == null) {
                return;
            }
            net.minecraft.sounds.SoundEvent ev = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(rl);
            net.minecraft.client.Minecraft mc = getRealMinecraft();
            if (mc.player != null) {
                mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(), ev,
                    net.minecraft.sounds.SoundSource.MASTER, volume, pitch, false);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void playSound(jp.ngt.ngtlib.sound.MovingSoundBase sound) {
        if (sound == null) {
            return;
        }
        try {
            getRealMinecraft().getSoundManager().play(sound);
        } catch (Throwable ignored) {
        }
    }

    public static void checkGLError(String msg) {
        int i = jp.ngt.ngtlib.renderer.GL11Facade.glGetError();
        if (i != 0) {
            jp.ngt.ngtlib.io.NGTLog.debug("GL_ERROR@" + msg);
        }
    }

}
