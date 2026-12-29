package jp.ngt.ngtlib.renderer.model;

/** 壊れた MQO を黙って読み込まないための検査。文字列を 1 回だけ走査する。 */
final class MqoValidation {
    private static final int OUTSIDE = 0;
    private static final int VERTEX = 1;
    private static final int FACE = 2;

    private MqoValidation() {
    }

    static void validate(String text, String filename) {
        int chunk = OUTSIDE;
        int remaining = 0;
        int lineNumber = 0;
        int length = text.length();
        try {
            for (int next = 0; next < length; ) {
                int end = next;
                while (end < length && !isLineBreak(text.charAt(end))) end++;
                int start = next;
                next = end + 1;
                if (next < length && text.charAt(end) == '\r' && text.charAt(next) == '\n') next++;
                lineNumber++;
                while (start < end && text.charAt(start) <= ' ') start++;
                while (end > start && text.charAt(end - 1) <= ' ') end--;
                if (start == end || text.startsWith("//", start) && end - start >= 2
                        || end - start == 1 && text.charAt(start) == '{') {
                    continue;
                }
                if (chunk == OUTSIDE) {
                    if (startsWith(text, start, end, "vertex ") || startsWith(text, start, end, "face ")) {
                        chunk = text.charAt(start) == 'v' ? VERTEX : FACE;
                        int from = skipSpaces(text, wordEnd(text, start, end), end);
                        remaining = Integer.parseInt(text, from, wordEnd(text, from, end), 10);
                        require(remaining >= 0, "Negative list size");
                    }
                } else if (text.charAt(start) == '}') {
                    require(remaining == 0, "Incomplete vertex/face list");
                    chunk = OUTSIDE;
                } else {
                    require(--remaining >= 0, "Too many vertex/face records");
                    if (chunk == VERTEX) {
                        require(countWords(text, start, end) >= 2, "Missing vertex coordinates");
                        requireFinite(text, start, end, 3, "Non-finite vertex");
                    } else {
                        validateFace(text, start, end);
                    }
                }
            }
            require(chunk == OUTSIDE, "Unclosed vertex/face list");
        } catch (RuntimeException failure) {
            throw new ModelFormatException("Invalid MQO " + filename + " at line " + lineNumber, failure);
        }
    }

    private static void validateFace(String text, int start, int end) {
        int count = Integer.parseInt(text, start, wordEnd(text, start, end), 10);
        int open = text.indexOf("V(", start, end);
        int close = open < 0 ? -1 : text.indexOf(')', open + 2, end);
        require(close >= 0, "Missing face indices");
        require(countWords(text, open + 2, close) == count, "Face index count mismatch");
        for (int at = skipSpaces(text, open + 2, close); at < close; ) {
            int stop = wordEnd(text, at, close);
            require(Integer.parseInt(text, at, stop, 10) >= 0, "Negative MQO index");
            at = skipSpaces(text, stop, close);
        }
        open = text.indexOf("UV(", start, end);
        close = open < 0 ? -1 : text.indexOf(')', open + 3, end);
        if (close >= 0) {
            require(countWords(text, open + 3, close) == count * 2, "UV count mismatch");
            requireFinite(text, open + 3, close, Integer.MAX_VALUE, "Non-finite UV");
        }
    }

    private static void requireFinite(String text, int start, int end, int limit, String message) {
        int at = skipSpaces(text, start, end);
        for (int i = 0; i < limit && at < end; i++) {
            int stop = wordEnd(text, at, end);
            if (!isPlainDecimal(text, at, stop)) {
                require(Float.isFinite(Float.parseFloat(text.substring(at, stop))), message);
            }
            at = skipSpaces(text, stop, end);
        }
    }

    /** 符号・数字・小数点だけの短い数。必ず有限なので変換しなくてよい。 */
    private static boolean isPlainDecimal(String text, int start, int end) {
        int at = start;
        if (at < end && (text.charAt(at) == '-' || text.charAt(at) == '+')) at++;
        int digits = 0;
        int points = 0;
        for (; at < end; at++) {
            char c = text.charAt(at);
            if (c >= '0' && c <= '9') digits++;
            else if (c == '.') points++;
            else return false;
        }
        return digits > 0 && digits <= 30 && points <= 1;
    }

    private static int countWords(String text, int start, int end) {
        int words = 0;
        for (int at = skipSpaces(text, start, end); at < end; at = skipSpaces(text, wordEnd(text, at, end), end)) words++;
        return words;
    }

    private static boolean startsWith(String text, int start, int end, String prefix) {
        return end - start >= prefix.length() && text.startsWith(prefix, start);
    }

    private static int skipSpaces(String text, int at, int end) {
        while (at < end && text.charAt(at) <= ' ') at++;
        return at;
    }

    private static int wordEnd(String text, int at, int end) {
        while (at < end && text.charAt(at) > ' ') at++;
        return at;
    }

    /** 正規表現 \R と同じ改行 */
    private static boolean isLineBreak(char c) {
        return c == '\n' || c == '\r' || c == '\u000B' || c == '\f' || c == '\u0085' || c == '\u2028' || c == '\u2029';
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
