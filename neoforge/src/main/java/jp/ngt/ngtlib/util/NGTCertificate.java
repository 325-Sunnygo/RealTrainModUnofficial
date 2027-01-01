package jp.ngt.ngtlib.util;

import jp.ngt.ngtlib.io.NGTLog;

/** 認証。本家でも処理は止めてあり、いつでも使える */
public final class NGTCertificate {
    public NGTCertificate() {
    }

    public static boolean canUse() {
        return true;
    }

    public static boolean checkPlayerData(String player) {
        return true;
    }

    public static boolean registerKey(Object player, String key) {
        NGTLog.sendChatMessage(player, "message.regKey.3");
        return true;
    }

    public static void writePlayerData(String player) {
    }
}
