package jp.apple.appleextended.reloader;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.PackButtonTextureCache;
import com.portofino.realtrainmodunofficial.client.render.PackModels;
import com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers;
import com.portofino.realtrainmodunofficial.client.render.WireDrawing;
import com.portofino.realtrainmodunofficial.client.sound.ExternalSoundPackBridge;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectPackLoader;
import com.portofino.realtrainmodunofficial.rail.RailPackLoader;
import com.portofino.realtrainmodunofficial.vehicle.VehiclePackLoader;
import jp.ngt.rtm.modelpack.ModelPackManager;
import net.minecraft.client.Minecraft;

/** ゲームを閉じずにモデルパックを読み直す */
public final class PackReloader {
    private static volatile boolean isReloading;

    private PackReloader() {
    }

    public static boolean isSystemBusy() {
        return isReloading;
    }

    /** 画面を止めずに読む */
    public static void startReload() {
        if (isReloading) {
            return;
        }
        isReloading = true;
        clear();
        Thread thread = new Thread(() -> {
            try {
                load();
            } catch (Throwable failure) {
                RealTrainModUnofficial.LOGGER.error("[RTMU] パックの読み直しに失敗", failure);
            }
            Minecraft.getInstance().execute(() -> {
                isReloading = false;
                Minecraft.getInstance().reloadResourcePacks();
            });
        }, "AppleReloader-Main");
        thread.setDaemon(true);
        thread.start();
    }

    /** 済むまで待つ */
    public static void reloadNow() {
        clear();
        load();
        Minecraft.getInstance().reloadResourcePacks();
    }

    /** 描画スレッドで */
    private static void clear() {
        PackModels.clear();
        RailScriptRenderers.clearRenderCaches();
        WireDrawing.clear();
        PackButtonTextureCache.invalidateAll();
        ModelPackManager.INSTANCE.clearCache();
    }

    private static void load() {
        VehiclePackLoader.reload();
        RailPackLoader.reload();
        InstalledObjectPackLoader.reload();
        ExternalSoundPackBridge.rebuild();
    }
}
