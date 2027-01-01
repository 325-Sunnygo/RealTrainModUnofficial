package jp.ngt.mccompat.forge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 旧 launchwrapper の共有の置き場 */
public final class Launch {
    public static final Map<String, Object> blackboard = new ConcurrentHashMap<>();
    public static final ClassLoader classLoader = Launch.class.getClassLoader();

    private Launch() {
    }
}
