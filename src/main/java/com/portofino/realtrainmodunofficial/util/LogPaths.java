package com.portofino.realtrainmodunofficial.util;

/** log filepath from for info */
public final class LogPaths {

    private static final String HOME = System.getProperty("user.home", "");

    private LogPaths() {
    }

    /** logoutput for path platformdirectory down ~ */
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
