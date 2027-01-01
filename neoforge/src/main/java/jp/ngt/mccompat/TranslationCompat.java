package jp.ngt.mccompat;

import net.minecraft.network.chat.Component;

/** 旧 ChatComponentTranslation */
@SuppressWarnings("unused")
public final class TranslationCompat extends TextComponentCompat {
    public static final java.util.regex.Pattern field_150279_c = java.util.regex.Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");
    private final String key;
    private final Object[] arguments;

    public TranslationCompat(String key, Object... arguments) {
        super(Component.translatable(key, unwrap(arguments)));
        this.key = key;
        this.arguments = arguments;
    }

    private static Object[] unwrap(Object[] arguments) {
        Object[] result = arguments.clone();
        for (int i = 0; i < result.length; i++) {
            if (result[i] instanceof TextComponentCompat text) {
                result[i] = text.component;
            }
        }
        return result;
    }

    /** getKey */
    public String func_150268_i() { return this.key; }

    /** getFormatArgs */
    public Object[] func_150271_j() { return this.arguments; }
}
