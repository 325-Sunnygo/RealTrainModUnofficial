package jp.ngt.mccompat.lwjgl;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;

/** LWJGL 2 の Sys */
@SuppressWarnings("unused")
public final class Sys {
    private Sys() {
    }

    public static String getVersion() { return "2.9.4"; }
    public static void initialize() { }
    public static boolean is64Bit() { return true; }
    /** 1 秒の刻み */
    public static long getTimerResolution() { return 1000L; }
    public static long getTime() { return Util.getMillis(); }
    public static void alert(String title, String message) { jp.ngt.ngtlib.io.NGTLog.debug("[%s] %s", title, message); }
    public static String getClipboard() { return Minecraft.getInstance().keyboardHandler.getClipboard(); }

    /** 確認の画面を挟む */
    public static boolean openURL(String url) {
        net.minecraft.client.gui.screens.ConfirmLinkScreen.confirmLinkNow(Minecraft.getInstance().screen, url, false);
        return true;
    }
}
