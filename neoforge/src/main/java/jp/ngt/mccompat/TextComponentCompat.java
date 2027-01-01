package jp.ngt.mccompat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.List;

/** 旧チャット文 */
public class TextComponentCompat {
    public final MutableComponent component;

    public TextComponentCompat(String text) {
        this(Component.literal(String.valueOf(text)));
    }

    public TextComponentCompat(Component component) {
        this.component = component instanceof MutableComponent mutable ? mutable : component.copy();
    }

    /** appendText */
    public TextComponentCompat func_150258_a(String text) {
        this.component.append(text);
        return this;
    }

    /** appendSibling */
    public TextComponentCompat func_150257_a(TextComponentCompat text) {
        this.component.append(text.component);
        return this;
    }

    /** getUnformattedText */
    public String func_150260_c() {
        return this.component.getString();
    }

    /** getFormattedText */
    public String func_150254_d() {
        return this.component.getString();
    }

    /** getUnformattedComponentText */
    public String func_150261_e() {
        return this.func_150265_g();
    }

    /** getText */
    public String func_150265_g() {
        StringBuilder text = new StringBuilder();
        this.component.getContents().visit(part -> {
            text.append(part);
            return java.util.Optional.empty();
        });
        return text.toString();
    }

    /** createCopy */
    public TextComponentCompat func_150259_f() {
        return new TextComponentCompat(this.component.copy());
    }

    /** getSiblings */
    public List<Component> func_150253_a() {
        return this.component.getSiblings();
    }

    /** getStyle */
    public StyleCompat func_150256_b() {
        return new StyleCompat(this.component);
    }

    /** setStyle */
    public TextComponentCompat func_150255_a(Object style) {
        Style value = style instanceof StyleCompat compat ? compat.style() : style instanceof Style real ? real : null;
        if (value != null) {
            this.component.setStyle(value);
        }
        return this;
    }

    @Override
    public String toString() {
        return this.component.getString();
    }
}
