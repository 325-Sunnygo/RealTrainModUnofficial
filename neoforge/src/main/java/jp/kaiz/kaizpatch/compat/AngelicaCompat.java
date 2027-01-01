package jp.kaiz.kaizpatch.compat;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Angelica があれば GL の呼び出しを置き換える。無ければそのまま */
public final class AngelicaCompat {
    public static final AngelicaCompat INSTANCE = new AngelicaCompat();
    private static Pattern pattern;
    private static Method target;

    private AngelicaCompat() {
    }

    public static boolean isAvailable() {
        return pattern != null && target != null;
    }

    public static void init() {
        if (isAvailable()) {
            return;
        }
        try {
            Class<?> redirects = Class.forName("com.gtnewhorizons.angelica.api.GLRedirects");
            target = redirects.getMethod("getTargetMethodName", String.class);
            pattern = (Pattern) redirects.getMethod("getMethodRedirectPattern").invoke(null);
        } catch (ReflectiveOperationException | LinkageError absent) {
            target = null;
        }
    }

    public static String transformScript(String script) {
        if (!isAvailable()) {
            return script;
        }
        try {
            StringBuilder result = new StringBuilder("importPackage(Packages.com.gtnewhorizons.angelica.glsm);\n");
            Matcher matcher = pattern.matcher(script);
            boolean replaced = false;
            while (matcher.find()) {
                if (target.invoke(null, matcher.group()) instanceof String name) {
                    matcher.appendReplacement(result, Matcher.quoteReplacement("GLStateManager." + name));
                    replaced = true;
                }
            }
            return replaced ? matcher.appendTail(result).toString() : script;
        } catch (ReflectiveOperationException broken) {
            return script;
        }
    }
}
