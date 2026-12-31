package jp.ngt.ngtlib.renderer.model;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/** モデルを 1 行ずつ読む */
abstract class ModelReader {
    private static final int HEAD = 1024 * 1024;
    private static final Charset[] CHARSETS = {StandardCharsets.UTF_8, Charset.forName("windows-31j")};
    private static final float[] TENS = {1, 10, 100, 1E3F, 1E4F, 1E5F, 1E6F, 1E7F, 1E8F, 1E9F, 1E10F};

    final PolygonModel model;
    GroupObject group;
    String text;

    ModelReader(PolygonModel model) { this.model = model; }

    /** 前後の空白を除いた空でない行 */
    abstract void line(int start, int end);

    /** 始めの 1 MiB で文字コードを決める (本家) */
    static String decode(byte[] bytes) {
        int head = Math.min(bytes.length, HEAD);
        for (Charset charset : CHARSETS) {
            String text = new String(bytes, 0, head, charset);
            // 切れ目の文字は見ない
            if (text.indexOf('\uFFFD', 0, Math.max(0, text.length() - 10)) >= 0) continue;
            return head == bytes.length ? text : new String(bytes, charset);
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    final PolygonModel read(String source) {
        this.text = source;
        int length = source.length(), number = 0;
        try {
            for (int next = 0; next < length; ) {
                int start = next, end = next;
                while (end < length && source.charAt(end) != '\n' && source.charAt(end) != '\r') end++;
                next = end + 1;
                if (next < length && source.charAt(end) == '\r' && source.charAt(next) == '\n') next++;
                number++;
                while (start < end && source.charAt(start) <= ' ') start++;
                while (end > start && source.charAt(end - 1) <= ' ') end--;
                if (start < end) this.line(start, end);
            }
        } catch (RuntimeException failure) {
            throw new ModelFormatException("Invalid model " + this.model.fileName + " at line " + number, failure);
        }
        for (GroupObject group : this.model.groupObjects) {
            for (Face face : group.faces) if (face.faceNormal == null) face.calculateFaceNormal(this.model.accuracy);
        }
        return this.model;
    }

    static boolean blank(char c) { return c == ' ' || c >= '\t' && c <= '\r'; }

    /** 次の語の始め */
    final int word(int at, int end) {
        while (at < end && blank(this.text.charAt(at))) at++;
        return at;
    }

    final int wordEnd(int at, int end) {
        while (at < end && !blank(this.text.charAt(at))) at++;
        return at;
    }

    /** 語とその後の空白で始まるか */
    final boolean starts(int start, int end, String word) {
        int next = start + word.length();
        return next < end && this.text.startsWith(word, start) && blank(this.text.charAt(next));
    }

    /** 2 語目の始め */
    final int second(int start, int end) { return this.word(this.wordEnd(start, end), end); }

    final void begin(String name, float smoothingAngle) {
        this.group = new GroupObject(name, this.model.drawMode);
        this.group.smoothingAngle = smoothingAngle;
        this.model.groupObjects.add(this.group);
    }

    final int integer(int start, int end) { return Integer.parseInt(this.text, start, end, 10); }

    /** 読めない数は 0 ("-NAN" など) */
    final float number(int start, int end) {
        int at = start, value = 0, digits = 0, point = -1;
        boolean negative = at < end && this.text.charAt(at) == '-';
        if (negative) at++;
        for (; at < end; at++) {
            char c = this.text.charAt(at);
            if (c >= '0' && c <= '9' && value < 1_677_721) {
                value = value * 10 + c - '0';
                digits++;
            } else if (c == '.' && point < 0) {
                point = at;
            } else {
                return this.parse(start, end);
            }
        }
        int scale = point < 0 ? 0 : end - point - 1;
        if (digits == 0 || scale >= TENS.length) return this.parse(start, end);
        // どちらも誤差なく表せる数なので、割り算の結果も正しく丸まる
        float result = value / TENS[scale];
        return negative ? -result : result;
    }

    private float parse(int start, int end) {
        try {
            return Float.parseFloat(this.text.substring(start, end));
        } catch (NumberFormatException broken) {
            // 本家も読み込みをやめる
            throw new ModelFormatException("Number formatting error : " + this.text.substring(start, end), broken);
        }
    }
}
