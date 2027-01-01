package jp.ngt.mccompat.input;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** LWJGL 2 の Keyboard */
public final class Keyboard {
    private Keyboard() {
    }

    public static final int KEY_ESCAPE = 1;
    public static final int KEY_1 = 2;
    public static final int KEY_2 = 3;
    public static final int KEY_3 = 4;
    public static final int KEY_4 = 5;
    public static final int KEY_5 = 6;
    public static final int KEY_6 = 7;
    public static final int KEY_7 = 8;
    public static final int KEY_8 = 9;
    public static final int KEY_9 = 10;
    public static final int KEY_0 = 11;
    public static final int KEY_MINUS = 12;
    public static final int KEY_EQUALS = 13;
    public static final int KEY_BACK = 14;
    public static final int KEY_TAB = 15;
    public static final int KEY_Q = 16;
    public static final int KEY_W = 17;
    public static final int KEY_E = 18;
    public static final int KEY_R = 19;
    public static final int KEY_T = 20;
    public static final int KEY_Y = 21;
    public static final int KEY_U = 22;
    public static final int KEY_I = 23;
    public static final int KEY_O = 24;
    public static final int KEY_P = 25;
    public static final int KEY_RETURN = 28;
    public static final int KEY_NONE = 0;

    public static final int KEY_LCONTROL = 29;
    public static final int KEY_A = 30;
    public static final int KEY_S = 31;
    public static final int KEY_D = 32;
    public static final int KEY_F = 33;
    public static final int KEY_G = 34;
    public static final int KEY_H = 35;
    public static final int KEY_J = 36;
    public static final int KEY_K = 37;
    public static final int KEY_L = 38;
    public static final int KEY_LSHIFT = 42;
    public static final int KEY_Z = 44;
    public static final int KEY_X = 45;
    public static final int KEY_C = 46;
    public static final int KEY_V = 47;
    public static final int KEY_B = 48;
    public static final int KEY_N = 49;
    public static final int KEY_M = 50;
    public static final int KEY_SPACE = 57;
    public static final int KEY_UP = 200;
    public static final int KEY_LEFT = 203;
    public static final int KEY_RIGHT = 205;
    public static final int KEY_DOWN = 208;
    public static final int KEY_DELETE = 211;
    public static final int KEY_RSHIFT = 54;
    public static final int KEY_RCONTROL = 157;
    public static final int KEY_LMENU = 56;
    public static final int KEY_RMENU = 184;

    public static boolean isKeyDown(int lwjgl2Key) {
        if (lwjgl2Key == KEY_NONE) {
            return false;
        }
        int glfwKey = toGlfw(lwjgl2Key);
        if (glfwKey < 0) {
            return false;
        }
        try {
            long window = Minecraft.getInstance().getWindow().getWindow();
            return GLFW.glfwGetKey(window, glfwKey) == GLFW.GLFW_PRESS;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String getKeyName(int lwjgl2Key) {
        if (lwjgl2Key == KEY_NONE) {
            return "NONE";
        }
        int glfwKey = toGlfw(lwjgl2Key);
        if (glfwKey >= 0) {
            try {
                String name = GLFW.glfwGetKeyName(glfwKey, 0);
                if (name != null && !name.isBlank()) {
                    return name.toUpperCase(java.util.Locale.ROOT);
                }
            } catch (Throwable ignored) {
            }
            String fixed = fixedKeyName(glfwKey);
            if (fixed != null) {
                return fixed;
            }
        }
        return String.valueOf(lwjgl2Key);
    }

    private static String fixedKeyName(int glfwKey) {
        return switch (glfwKey) {
            case GLFW.GLFW_KEY_ENTER -> "ENTER";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_ESCAPE -> "ESCAPE";
            case GLFW.GLFW_KEY_BACKSPACE -> "BACKSPACE";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCONTROL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCONTROL";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LMENU";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RMENU";
            case GLFW.GLFW_KEY_UP -> "UP";
            case GLFW.GLFW_KEY_DOWN -> "DOWN";
            case GLFW.GLFW_KEY_LEFT -> "LEFT";
            case GLFW.GLFW_KEY_RIGHT -> "RIGHT";
            default -> null;
        };
    }

    public static boolean isCreated() {
        return true;
    }

    public static int toGlfw(int key) {
        return switch (key) {
            case KEY_ESCAPE -> GLFW.GLFW_KEY_ESCAPE;
            case KEY_1 -> GLFW.GLFW_KEY_1;
            case KEY_2 -> GLFW.GLFW_KEY_2;
            case KEY_3 -> GLFW.GLFW_KEY_3;
            case KEY_4 -> GLFW.GLFW_KEY_4;
            case KEY_5 -> GLFW.GLFW_KEY_5;
            case KEY_6 -> GLFW.GLFW_KEY_6;
            case KEY_7 -> GLFW.GLFW_KEY_7;
            case KEY_8 -> GLFW.GLFW_KEY_8;
            case KEY_9 -> GLFW.GLFW_KEY_9;
            case KEY_0 -> GLFW.GLFW_KEY_0;
            case KEY_MINUS -> GLFW.GLFW_KEY_MINUS;
            case KEY_EQUALS -> GLFW.GLFW_KEY_EQUAL;
            case KEY_BACK -> GLFW.GLFW_KEY_BACKSPACE;
            case KEY_TAB -> GLFW.GLFW_KEY_TAB;
            case KEY_Q -> GLFW.GLFW_KEY_Q;
            case KEY_W -> GLFW.GLFW_KEY_W;
            case KEY_E -> GLFW.GLFW_KEY_E;
            case KEY_R -> GLFW.GLFW_KEY_R;
            case KEY_T -> GLFW.GLFW_KEY_T;
            case KEY_Y -> GLFW.GLFW_KEY_Y;
            case KEY_U -> GLFW.GLFW_KEY_U;
            case KEY_I -> GLFW.GLFW_KEY_I;
            case KEY_O -> GLFW.GLFW_KEY_O;
            case KEY_P -> GLFW.GLFW_KEY_P;
            case KEY_RETURN -> GLFW.GLFW_KEY_ENTER;
            case KEY_LCONTROL -> GLFW.GLFW_KEY_LEFT_CONTROL;
            case KEY_A -> GLFW.GLFW_KEY_A;
            case KEY_S -> GLFW.GLFW_KEY_S;
            case KEY_D -> GLFW.GLFW_KEY_D;
            case KEY_F -> GLFW.GLFW_KEY_F;
            case KEY_G -> GLFW.GLFW_KEY_G;
            case KEY_H -> GLFW.GLFW_KEY_H;
            case KEY_J -> GLFW.GLFW_KEY_J;
            case KEY_K -> GLFW.GLFW_KEY_K;
            case KEY_L -> GLFW.GLFW_KEY_L;
            case KEY_LSHIFT -> GLFW.GLFW_KEY_LEFT_SHIFT;
            case KEY_Z -> GLFW.GLFW_KEY_Z;
            case KEY_X -> GLFW.GLFW_KEY_X;
            case KEY_C -> GLFW.GLFW_KEY_C;
            case KEY_V -> GLFW.GLFW_KEY_V;
            case KEY_B -> GLFW.GLFW_KEY_B;
            case KEY_N -> GLFW.GLFW_KEY_N;
            case KEY_M -> GLFW.GLFW_KEY_M;
            case KEY_SPACE -> GLFW.GLFW_KEY_SPACE;
            case KEY_UP -> GLFW.GLFW_KEY_UP;
            case KEY_LEFT -> GLFW.GLFW_KEY_LEFT;
            case KEY_RIGHT -> GLFW.GLFW_KEY_RIGHT;
            case KEY_DOWN -> GLFW.GLFW_KEY_DOWN;
            case KEY_DELETE -> GLFW.GLFW_KEY_DELETE;
            case KEY_RSHIFT -> GLFW.GLFW_KEY_RIGHT_SHIFT;
            case KEY_RCONTROL -> GLFW.GLFW_KEY_RIGHT_CONTROL;
            case KEY_LMENU -> GLFW.GLFW_KEY_LEFT_ALT;
            case KEY_RMENU -> GLFW.GLFW_KEY_RIGHT_ALT;
            case KEY_LBRACKET -> GLFW.GLFW_KEY_LEFT_BRACKET;
            case KEY_RBRACKET -> GLFW.GLFW_KEY_RIGHT_BRACKET;
            case KEY_SEMICOLON -> GLFW.GLFW_KEY_SEMICOLON;
            case KEY_APOSTROPHE -> GLFW.GLFW_KEY_APOSTROPHE;
            case KEY_GRAVE -> GLFW.GLFW_KEY_GRAVE_ACCENT;
            case KEY_BACKSLASH -> GLFW.GLFW_KEY_BACKSLASH;
            case KEY_COMMA -> GLFW.GLFW_KEY_COMMA;
            case KEY_PERIOD -> GLFW.GLFW_KEY_PERIOD;
            case KEY_SLASH -> GLFW.GLFW_KEY_SLASH;
            case KEY_MULTIPLY -> GLFW.GLFW_KEY_KP_MULTIPLY;
            case KEY_CAPITAL -> GLFW.GLFW_KEY_CAPS_LOCK;
            case KEY_NUMLOCK -> GLFW.GLFW_KEY_NUM_LOCK;
            case KEY_SCROLL -> GLFW.GLFW_KEY_SCROLL_LOCK;
            case KEY_SUBTRACT -> GLFW.GLFW_KEY_KP_SUBTRACT;
            case KEY_ADD -> GLFW.GLFW_KEY_KP_ADD;
            case KEY_DECIMAL -> GLFW.GLFW_KEY_KP_DECIMAL;
            case KEY_NUMPADEQUALS -> GLFW.GLFW_KEY_KP_EQUAL;
            case KEY_NUMPADENTER -> GLFW.GLFW_KEY_KP_ENTER;
            case KEY_DIVIDE -> GLFW.GLFW_KEY_KP_DIVIDE;
            case KEY_SYSRQ -> GLFW.GLFW_KEY_PRINT_SCREEN;
            case KEY_PAUSE -> GLFW.GLFW_KEY_PAUSE;
            case KEY_HOME -> GLFW.GLFW_KEY_HOME;
            case KEY_PRIOR -> GLFW.GLFW_KEY_PAGE_UP;
            case KEY_END -> GLFW.GLFW_KEY_END;
            case KEY_NEXT -> GLFW.GLFW_KEY_PAGE_DOWN;
            case KEY_INSERT -> GLFW.GLFW_KEY_INSERT;
            case KEY_LMETA -> GLFW.GLFW_KEY_LEFT_SUPER;
            case KEY_RMETA -> GLFW.GLFW_KEY_RIGHT_SUPER;
            case KEY_APPS -> GLFW.GLFW_KEY_MENU;
            case KEY_F1 -> GLFW.GLFW_KEY_F1;
            case KEY_F2 -> GLFW.GLFW_KEY_F2;
            case KEY_F3 -> GLFW.GLFW_KEY_F3;
            case KEY_F4 -> GLFW.GLFW_KEY_F4;
            case KEY_F5 -> GLFW.GLFW_KEY_F5;
            case KEY_F6 -> GLFW.GLFW_KEY_F6;
            case KEY_F7 -> GLFW.GLFW_KEY_F7;
            case KEY_F8 -> GLFW.GLFW_KEY_F8;
            case KEY_F9 -> GLFW.GLFW_KEY_F9;
            case KEY_F10 -> GLFW.GLFW_KEY_F10;
            case KEY_F11 -> GLFW.GLFW_KEY_F11;
            case KEY_F12 -> GLFW.GLFW_KEY_F12;
            case KEY_F13 -> GLFW.GLFW_KEY_F13;
            case KEY_F14 -> GLFW.GLFW_KEY_F14;
            case KEY_F15 -> GLFW.GLFW_KEY_F15;
            case KEY_F16 -> GLFW.GLFW_KEY_F16;
            case KEY_F17 -> GLFW.GLFW_KEY_F17;
            case KEY_F18 -> GLFW.GLFW_KEY_F18;
            case KEY_F19 -> GLFW.GLFW_KEY_F19;
            case KEY_NUMPAD0 -> GLFW.GLFW_KEY_KP_0;
            case KEY_NUMPAD1 -> GLFW.GLFW_KEY_KP_1;
            case KEY_NUMPAD2 -> GLFW.GLFW_KEY_KP_2;
            case KEY_NUMPAD3 -> GLFW.GLFW_KEY_KP_3;
            case KEY_NUMPAD4 -> GLFW.GLFW_KEY_KP_4;
            case KEY_NUMPAD5 -> GLFW.GLFW_KEY_KP_5;
            case KEY_NUMPAD6 -> GLFW.GLFW_KEY_KP_6;
            case KEY_NUMPAD7 -> GLFW.GLFW_KEY_KP_7;
            case KEY_NUMPAD8 -> GLFW.GLFW_KEY_KP_8;
            case KEY_NUMPAD9 -> GLFW.GLFW_KEY_KP_9;
            default -> -1;
        };
    }

    /** LWJGL 2 の残りのキー */
    public static final int EVENT_SIZE = 18, CHAR_NONE = 0, KEY_LBRACKET = 26, KEY_RBRACKET = 27;
    public static final int KEY_SEMICOLON = 39, KEY_APOSTROPHE = 40, KEY_GRAVE = 41, KEY_BACKSLASH = 43;
    public static final int KEY_COMMA = 51, KEY_PERIOD = 52, KEY_SLASH = 53, KEY_MULTIPLY = 55;
    public static final int KEY_CAPITAL = 58, KEY_F1 = 59, KEY_F2 = 60, KEY_F3 = 61;
    public static final int KEY_F4 = 62, KEY_F5 = 63, KEY_F6 = 64, KEY_F7 = 65;
    public static final int KEY_F8 = 66, KEY_F9 = 67, KEY_F10 = 68, KEY_NUMLOCK = 69;
    public static final int KEY_SCROLL = 70, KEY_NUMPAD7 = 71, KEY_NUMPAD8 = 72, KEY_NUMPAD9 = 73;
    public static final int KEY_SUBTRACT = 74, KEY_NUMPAD4 = 75, KEY_NUMPAD5 = 76, KEY_NUMPAD6 = 77;
    public static final int KEY_ADD = 78, KEY_NUMPAD1 = 79, KEY_NUMPAD2 = 80, KEY_NUMPAD3 = 81;
    public static final int KEY_NUMPAD0 = 82, KEY_DECIMAL = 83, KEY_F11 = 87, KEY_F12 = 88;
    public static final int KEY_F13 = 100, KEY_F14 = 101, KEY_F15 = 102, KEY_F16 = 103;
    public static final int KEY_F17 = 104, KEY_F18 = 105, KEY_KANA = 112, KEY_F19 = 113;
    public static final int KEY_CONVERT = 121, KEY_NOCONVERT = 123, KEY_YEN = 125, KEY_NUMPADEQUALS = 141;
    public static final int KEY_CIRCUMFLEX = 144, KEY_AT = 145, KEY_COLON = 146, KEY_UNDERLINE = 147;
    public static final int KEY_KANJI = 148, KEY_STOP = 149, KEY_AX = 150, KEY_UNLABELED = 151;
    public static final int KEY_NUMPADENTER = 156, KEY_SECTION = 167, KEY_NUMPADCOMMA = 179, KEY_DIVIDE = 181;
    public static final int KEY_SYSRQ = 183, KEY_FUNCTION = 196, KEY_PAUSE = 197, KEY_HOME = 199;
    public static final int KEY_PRIOR = 201, KEY_END = 207, KEY_NEXT = 209, KEY_INSERT = 210;
    public static final int KEY_CLEAR = 218, KEY_LMETA = 219, KEY_LWIN = 219, KEY_RMETA = 220;
    public static final int KEY_RWIN = 220, KEY_APPS = 221, KEY_POWER = 222, KEY_SLEEP = 223;
    public static final int KEYBOARD_SIZE = 256;

    /** GLFW → LWJGL 2。無ければ 0 */
    public static int fromGlfw(int glfwKey) {
        for (int key = 1; key < KEYBOARD_SIZE; key++) {
            if (toGlfw(key) == glfwKey) {
                return key;
            }
        }
        return KEY_NONE;
    }

    /** 名前 → 番号 */
    public static int getKeyIndex(String name) {
        try {
            return Keyboard.class.getField("KEY_" + name).getInt(null);
        } catch (ReflectiveOperationException e) {
            return KEY_NONE;
        }
    }

    public static int getKeyCount() { return KEYBOARD_SIZE; }

    public static void create() { }

    public static void destroy() { }

    public static void poll() { }

    private static boolean repeat;
    private static char eventCharacter;
    private static int eventKey;
    private static boolean eventState;

    /** 今の出来事 */
    public static void event(char c, int key, boolean state) {
        eventCharacter = c;
        eventKey = key;
        eventState = state;
    }

    public static void enableRepeatEvents(boolean enable) { repeat = enable; }

    public static boolean areRepeatEventsEnabled() { return repeat; }

    /** 押した瞬間は画面側が使うので常に空 */
    public static boolean next() { return false; }

    public static int getNumKeyboardEvents() { return 0; }

    public static int getEventKey() { return eventKey; }

    public static char getEventCharacter() { return eventCharacter; }

    public static boolean getEventKeyState() { return eventState; }

    public static long getEventNanoseconds() { return System.nanoTime(); }

    public static boolean isRepeatEvent() { return false; }
}
