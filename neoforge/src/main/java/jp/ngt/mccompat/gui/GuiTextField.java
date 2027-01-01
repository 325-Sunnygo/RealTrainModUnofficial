package jp.ngt.mccompat.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.Minecraft;
import jp.ngt.mccompat.input.Keyboard;
import net.minecraft.util.StringUtil;

/** 旧 GuiTextField */
public class GuiTextField extends Gui {
    /** 選んだ所は白地に青 */
    private static final int SELECTED_BACK = 0xFFFFFFFF, SELECTED_TEXT = 0x1F1FFF;

    private final int id;
    /** xPosition, yPosition */
    public int field_146209_f, field_146210_g;
    /** width, height */
    public int field_146218_h, field_146219_i;
    protected String text = "";
    protected int maxLength = 32, cursorCounter;
    protected boolean background = true, canLoseFocus = true, focused, enabled = true, visible = true;
    /** 見えている最初の文字 */
    protected int scroll;
    protected int cursor, selectionEnd;
    protected int enabledColor = 0xE0E0E0, disabledColor = 0x707070;

    public GuiTextField(Object font, int x, int y, int width, int height) {
        this(0, font, x, y, width, height);
    }

    public GuiTextField(int id, Object font, int x, int y, int width, int height) {
        this.id = id;
        this.field_146209_f = x;
        this.field_146210_g = y;
        this.field_146218_h = width;
        this.field_146219_i = height;
    }

    private static Minecraft.FontRendererCompat font() {
        return Minecraft.func_71410_x().field_71466_p;
    }

    /** getId */
    public int func_175206_d() {
        return this.id;
    }

    /** updateCursorCounter */
    public void func_146178_a() {
        this.cursorCounter++;
    }

    /** setText */
    public void func_146180_a(String value) {
        this.text = value.length() > this.maxLength ? value.substring(0, this.maxLength) : value;
        this.func_146202_e();
    }

    /** getText */
    public String func_146179_b() {
        return this.text;
    }

    /** getSelectedText */
    public String func_146207_c() {
        return this.text.substring(Math.min(this.cursor, this.selectionEnd), Math.max(this.cursor, this.selectionEnd));
    }

    /** writeText */
    public void func_146191_b(String value) {
        String added = StringUtil.filterText(value);
        int from = Math.min(this.cursor, this.selectionEnd), to = Math.max(this.cursor, this.selectionEnd);
        int room = this.maxLength - this.text.length() + to - from;
        if (room < added.length()) {
            added = added.substring(0, Math.max(room, 0));
        }
        String next = this.text.substring(0, from) + added + this.text.substring(to);
        if (this.accepts(next)) {
            this.text = next;
            this.func_146190_e(from + added.length());
            this.func_190516_a(this.id, next);
        }
    }

    /** 入れてよい文字列か */
    protected boolean accepts(String value) {
        return this.validator == null || this.validator.test(value);
    }

    private java.util.function.Predicate<String> validator;
    private GuiResponder responder;

    /** setGuiResponder, setValidator, setResponderEntryValue */
    public void func_175207_a(GuiResponder value) { this.responder = value; }

    public void func_175205_a(java.util.function.Predicate<String> value) { this.validator = value; }

    public void func_190516_a(int id, String value) {
        if (this.responder != null) {
            this.responder.func_175319_a(id, value);
        }
    }

    /** deleteWords */
    public void func_146177_a(int count) {
        if (!this.text.isEmpty()) {
            if (this.selectionEnd != this.cursor) {
                this.func_146191_b("");
            } else {
                this.func_146175_b(this.func_146187_c(count) - this.cursor);
            }
        }
    }

    /** deleteFromCursor */
    public void func_146175_b(int count) {
        if (this.text.isEmpty()) {
            return;
        }
        if (this.selectionEnd != this.cursor) {
            this.func_146191_b("");
            return;
        }
        int from = Math.max(count < 0 ? this.cursor + count : this.cursor, 0);
        int to = Math.min(count < 0 ? this.cursor : this.cursor + count, this.text.length());
        String next = this.text.substring(0, from) + this.text.substring(to);
        if (!this.accepts(next)) {
            return;
        }
        this.text = next;
        this.func_190516_a(this.id, next);
        if (count < 0) {
            this.func_146182_d(count);
        }
    }

    /** getNthWordFromCursor */
    public int func_146187_c(int count) {
        return this.func_146183_a(count, this.cursor);
    }

    public int func_146183_a(int count, int from) {
        return this.func_146197_a(count, from, true);
    }

    public int func_146197_a(int count, int from, boolean skipSpaces) {
        int at = from;
        for (int i = 0; i < Math.abs(count); i++) {
            if (count < 0) {
                while (skipSpaces && at > 0 && this.text.charAt(at - 1) == ' ') {
                    at--;
                }
                while (at > 0 && this.text.charAt(at - 1) != ' ') {
                    at--;
                }
            } else {
                at = this.text.indexOf(' ', at);
                if (at == -1) {
                    at = this.text.length();
                }
                while (skipSpaces && at < this.text.length() && this.text.charAt(at) == ' ') {
                    at++;
                }
            }
        }
        return at;
    }

    /** moveCursorBy */
    public void func_146182_d(int count) {
        this.func_146190_e(this.selectionEnd + count);
    }

    /** setCursorPosition */
    public void func_146190_e(int position) {
        this.cursor = Math.clamp(position, 0, this.text.length());
        this.func_146199_i(this.cursor);
    }

    /** setCursorPositionZero */
    public void func_146196_d() {
        this.func_146190_e(0);
    }

    /** setCursorPositionEnd */
    public void func_146202_e() {
        this.func_146190_e(this.text.length());
    }

    /** textboxKeyTyped。c: 文字か番号 */
    public boolean func_146201_a(Object c, int key) {
        return this.type(c instanceof Number number ? (char) number.intValue()
            : c instanceof Character letter ? letter : String.valueOf(c).isEmpty() ? 0 : String.valueOf(c).charAt(0), key);
    }

    private boolean type(char c, int key) {
        if (!this.focused) {
            return false;
        }
        boolean shift = GuiScreen.func_146272_n(), control = GuiScreen.func_146271_m();
        switch (c) {
            case 1 -> {
                this.func_146202_e();
                this.func_146199_i(0);
                return true;
            }
            case 3 -> {
                GuiScreen.func_146275_d(this.func_146207_c());
                return true;
            }
            case 22 -> {
                this.edit(() -> this.func_146191_b(GuiScreen.func_146277_j()));
                return true;
            }
            case 24 -> {
                GuiScreen.func_146275_d(this.func_146207_c());
                this.edit(() -> this.func_146191_b(""));
                return true;
            }
            default -> {
            }
        }
        switch (key) {
            case Keyboard.KEY_BACK -> this.edit(() -> this.delete(control, -1));
            case Keyboard.KEY_DELETE -> this.edit(() -> this.delete(control, 1));
            case Keyboard.KEY_HOME -> this.move(shift, 0);
            case Keyboard.KEY_END -> this.move(shift, this.text.length());
            case Keyboard.KEY_LEFT -> this.step(shift, control, -1);
            case Keyboard.KEY_RIGHT -> this.step(shift, control, 1);
            default -> {
                if (!StringUtil.isAllowedChatCharacter(c)) {
                    return false;
                }
                this.edit(() -> this.func_146191_b(Character.toString(c)));
            }
        }
        return true;
    }

    private void edit(Runnable change) {
        if (this.enabled) {
            change.run();
        }
    }

    private void delete(boolean word, int count) {
        if (word) {
            this.func_146177_a(count);
        } else {
            this.func_146175_b(count);
        }
    }

    private void move(boolean select, int position) {
        if (select) {
            this.func_146199_i(position);
        } else {
            this.func_146190_e(position);
        }
    }

    private void step(boolean select, boolean word, int count) {
        this.move(select, word ? this.func_146183_a(count, select ? this.selectionEnd : this.cursor) : this.selectionEnd + count);
    }

    /** mouseClicked */
    public boolean func_146192_a(int x, int y, int button) {
        boolean inside = x >= this.field_146209_f && x < this.field_146209_f + this.field_146218_h
            && y >= this.field_146210_g && y < this.field_146210_g + this.field_146219_i;
        if (this.canLoseFocus) {
            this.func_146195_b(inside);
        }
        if (this.focused && button == 0) {
            int width = x - this.field_146209_f - (this.background ? 4 : 0);
            this.func_146190_e(font().func_78269_a(this.shown(), width).length() + this.scroll);
        }
        return inside;
    }

    private String shown() {
        return font().func_78269_a(this.text.substring(this.scroll), this.func_146200_o());
    }

    /** drawTextBox */
    public void func_146194_f() {
        if (!this.visible) {
            return;
        }
        int left = this.field_146209_f, top = this.field_146210_g;
        int right = left + this.field_146218_h, bottom = top + this.field_146219_i;
        if (this.background) {
            func_73734_a(left - 1, top - 1, right + 1, bottom + 1, 0xFFA0A0A0);
            func_73734_a(left, top, right, bottom, 0xFF000000);
        }
        int color = this.enabled ? this.enabledColor : this.disabledColor;
        String shown = this.shown();
        int at = this.cursor - this.scroll, end = Math.clamp(this.selectionEnd - this.scroll, 0, shown.length());
        boolean inside = at >= 0 && at <= shown.length();
        int x = this.background ? left + 4 : left, y = this.background ? top + (this.field_146219_i - 8) / 2 : top;
        font().func_78261_a(shown, x, y, color);
        int cursorX = inside ? x + font().func_78256_a(shown.substring(0, at)) : at > 0 ? x + this.field_146218_h : x;
        boolean bar = this.cursor < this.text.length() || this.text.length() >= this.maxLength;
        if (end != at) {
            int from = Math.clamp(Math.min(at, end), 0, shown.length()), to = Math.clamp(Math.max(at, end), 0, shown.length());
            int start = x + font().func_78256_a(shown.substring(0, from));
            func_73734_a(start - 1, y - 1, Math.min(x + font().func_78256_a(shown.substring(0, to)), right), y + 10, SELECTED_BACK);
            font().func_78276_b(shown.substring(from, to), start, y, SELECTED_TEXT);
        }
        if (this.focused && this.cursorCounter / 6 % 2 == 0 && inside) {
            if (bar) {
                func_73734_a(cursorX, y - 1, cursorX + 1, y + 10, 0xFFD0D0D0);
            } else {
                font().func_78261_a("_", cursorX + 1, y, color);
            }
        }
    }

    /** setMaxStringLength */
    public void func_146203_f(int length) {
        this.maxLength = length;
        if (this.text.length() > length) {
            this.text = this.text.substring(0, length);
        }
    }

    /** getMaxStringLength */
    public int func_146208_g() {
        return this.maxLength;
    }

    /** getCursorPosition */
    public int func_146198_h() {
        return this.cursor;
    }

    /** getEnableBackgroundDrawing */
    public boolean func_146181_i() {
        return this.background;
    }

    public void func_146185_a(boolean draw) {
        this.background = draw;
    }

    /** setTextColor */
    public void func_146193_g(int color) {
        this.enabledColor = color;
    }

    /** setDisabledTextColour */
    public void func_146204_h(int color) {
        this.disabledColor = color;
    }

    /** setFocused */
    public void func_146195_b(boolean focus) {
        if (focus && !this.focused) {
            this.cursorCounter = 0;
        }
        this.focused = focus;
    }

    /** isFocused */
    public boolean func_146206_l() {
        return this.focused;
    }

    /** setEnabled */
    public void func_146184_c(boolean enable) {
        this.enabled = enable;
    }

    /** getSelectionEnd */
    public int func_146186_n() {
        return this.selectionEnd;
    }

    /** getWidth */
    public int func_146200_o() {
        return this.background ? this.field_146218_h - 8 : this.field_146218_h;
    }

    /** setSelectionPos */
    public void func_146199_i(int position) {
        int length = this.text.length();
        this.selectionEnd = Math.clamp(position, 0, length);
        this.scroll = Math.min(this.scroll, length);
        int width = this.func_146200_o();
        int last = this.shown().length() + this.scroll;
        if (this.selectionEnd == this.scroll) {
            this.scroll -= font().func_78262_a(this.text, width, true).length();
        }
        if (this.selectionEnd > last) {
            this.scroll += this.selectionEnd - last;
        } else if (this.selectionEnd <= this.scroll) {
            this.scroll = this.selectionEnd;
        }
        this.scroll = Math.clamp(this.scroll, 0, length);
    }

    /** setCanLoseFocus */
    public void func_146205_d(boolean can) {
        this.canLoseFocus = can;
    }

    /** getVisible */
    public boolean func_146176_q() {
        return this.visible;
    }

    /** setVisible */
    public void func_146189_e(boolean show) {
        this.visible = show;
    }
}
