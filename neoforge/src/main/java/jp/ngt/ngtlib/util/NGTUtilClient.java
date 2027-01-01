package jp.ngt.ngtlib.util;

import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.Minecraft;

/** 本家 NGTUtilClient */
@SuppressWarnings("unused")
public final class NGTUtilClient {
    public NGTUtilClient() {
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
        var level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        var pos = new net.minecraft.core.BlockPos(x, y, z);
        return level == null || !level.hasChunkAt(pos) ? 0 : Math.max(level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos),
            level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos));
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
        checkGLError(msg, false);
    }

    public static void checkGLError(String msg, boolean silent) {
        int error = jp.ngt.ngtlib.renderer.GL11Facade.glGetError();
        if (error != 0 && !silent) jp.ngt.ngtlib.io.NGTLog.debug("GL_ERROR@" + msg + " " + error);
    }

    /** 1.12.2: ブロックの絵の 1 つ */
    public static net.minecraft.client.renderer.texture.TextureAtlasSprite getIcon(String name) {
        return jp.ngt.mccompat.client.LegacySprites.find(getRealMinecraft().getModelManager().getAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS), name);
    }
}
