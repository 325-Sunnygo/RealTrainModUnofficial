package jp.ngt.mccompat.forge;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** 旧 FMLLog */
public final class FMLLog {
    public static final Logger log = LogManager.getLogger("FML");

    private FMLLog() {
    }

    public static Logger getLogger() {
        return log;
    }

    public static void log(Level level, String format, Object... data) {
        log.log(level, String.format(format, data));
    }

    public static void log(Level level, Throwable error, String format, Object... data) {
        log.log(level, String.format(format, data), error);
    }

    public static void info(String format, Object... data) {
        log(Level.INFO, format, data);
    }

    public static void warning(String format, Object... data) {
        log(Level.WARN, format, data);
    }

    public static void severe(String format, Object... data) {
        log(Level.ERROR, format, data);
    }
}
