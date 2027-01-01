package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.gui.GuiTextField;
import jp.ngt.mccompat.input.Keyboard;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** 画面が持つ入力欄 */
final class TextFields {
    private static final int MAX_LENGTH = 32767;

    final List<GuiTextFieldCustom> fields = new ArrayList<>();
    GuiTextField current;

    <T extends GuiTextFieldCustom> T add(T field, String text) {
        field.func_146203_f(MAX_LENGTH);
        field.func_146195_b(false);
        field.func_146180_a(text);
        this.fields.add(field);
        return field;
    }

    void click(int x, int y, int button, Consumer<GuiTextField> clicked) {
        for (GuiTextFieldCustom field : this.fields) {
            field.func_146192_a(x, y, button);
            if (field.func_146206_l()) {
                this.current = field;
                clicked.accept(field);
                break;
            }
        }
    }

    /** 使わなければ false */
    boolean type(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            Minecraft.getInstance().setScreen(null);
            return true;
        }
        if (key == Keyboard.KEY_TAB && !this.fields.isEmpty()) {
            if (this.current != null) {
                this.current.func_146195_b(false);
            }
            this.current = this.fields.get((this.fields.indexOf(this.current) + 1) % this.fields.size());
            this.current.func_146195_b(true);
            this.current.func_146202_e();
            this.current.func_146199_i(0);
            return true;
        }
        if (this.current != null) {
            this.current.func_146201_a(c, key);
            return true;
        }
        return false;
    }

    void tick() {
        if (this.current != null) {
            this.current.func_146178_a();
        }
    }
}
