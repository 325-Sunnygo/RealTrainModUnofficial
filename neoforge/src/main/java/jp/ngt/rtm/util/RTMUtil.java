package jp.ngt.rtm.util;

import java.util.LinkedList;
import java.util.List;

/** デバッグ表示の文字 */
public final class RTMUtil {
    public static final List<String> MESSAGELIST = new LinkedList<>();

    private RTMUtil() {
    }

    public static void setDebugMessage(String message) {
        MESSAGELIST.add(message);
    }
}
