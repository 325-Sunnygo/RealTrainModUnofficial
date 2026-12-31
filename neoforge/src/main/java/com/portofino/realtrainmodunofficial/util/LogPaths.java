package com.portofino.realtrainmodunofficial.util;

/** ログに出すパスから個人名を消す */
public final class LogPaths {

    private static final String HOME = System.getProperty("user.home", "");

    private LogPaths() {
    }

    public static Object safe(Object path) {
        if (path == null) {
            return null;
        }
        String s = String.valueOf(path);
        if (!HOME.isEmpty() && s.startsWith(HOME)) {
            return "~" + s.substring(HOME.length());
        }
        return s;
    }
}
