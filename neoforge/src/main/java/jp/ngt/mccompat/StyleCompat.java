package jp.ngt.mccompat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/** 旧 ChatStyle。今と違って書き換えられる */
@SuppressWarnings("unused")
public final class StyleCompat {
    private Style style = Style.EMPTY;
    /** 付いている文。無ければ null */
    private final MutableComponent owner;

    public StyleCompat() {
        this.owner = null;
    }

    public StyleCompat(MutableComponent owner) {
        this.owner = owner;
        this.style = owner.getStyle();
    }

    private StyleCompat set(Style value) {
        this.style = value;
        if (this.owner != null) {
            this.owner.setStyle(value);
        }
        return this;
    }

    public Style style() { return this.style; }

    /** setColor */
    public StyleCompat func_150238_a(ChatFormatting color) { return this.set(this.style.withColor(color)); }
    /** setBold, setItalic, setStrikethrough, setUnderlined, setObfuscated */
    public StyleCompat func_150227_a(Boolean v) { return this.set(this.style.withBold(v)); }
    public StyleCompat func_150217_b(Boolean v) { return this.set(this.style.withItalic(v)); }
    public StyleCompat func_150225_c(Boolean v) { return this.set(this.style.withStrikethrough(v)); }
    public StyleCompat func_150228_d(Boolean v) { return this.set(this.style.withUnderlined(v)); }
    public StyleCompat func_150237_e(Boolean v) { return this.set(this.style.withObfuscated(v)); }
    /** setClickEvent, setHoverEvent, setInsertion, setParentStyle */
    public StyleCompat func_150241_a(ClickEvent v) { return this.set(this.style.withClickEvent(v)); }
    public StyleCompat func_150209_a(HoverEvent v) { return this.set(this.style.withHoverEvent(v)); }
    public StyleCompat func_179989_a(String v) { return this.set(this.style.withInsertion(v)); }
    public StyleCompat func_150221_a(StyleCompat parent) { return this.set(this.style.applyTo(parent.style)); }

    /** getColor */
    public ChatFormatting func_150215_a() {
        TextColor color = this.style.getColor();
        for (ChatFormatting format : ChatFormatting.values()) {
            if (color != null && format.isColor() && format.getColor() == color.getValue()) {
                return format;
            }
        }
        return null;
    }

    /** getBold, getItalic, getStrikethrough, getUnderlined, getObfuscated, isEmpty */
    public boolean func_150223_b() { return this.style.isBold(); }
    public boolean func_150242_c() { return this.style.isItalic(); }
    public boolean func_150236_d() { return this.style.isStrikethrough(); }
    public boolean func_150234_e() { return this.style.isUnderlined(); }
    public boolean func_150233_f() { return this.style.isObfuscated(); }
    public boolean func_150229_g() { return this.style.isEmpty(); }
    /** getFormattingCode */
    public String func_150218_j() {
        StringBuilder code = new StringBuilder();
        if (this.func_150215_a() != null) code.append(this.func_150215_a());
        if (this.style.isBold()) code.append(ChatFormatting.BOLD);
        if (this.style.isItalic()) code.append(ChatFormatting.ITALIC);
        if (this.style.isUnderlined()) code.append(ChatFormatting.UNDERLINE);
        if (this.style.isObfuscated()) code.append(ChatFormatting.OBFUSCATED);
        if (this.style.isStrikethrough()) code.append(ChatFormatting.STRIKETHROUGH);
        return code.toString();
    }

    public ClickEvent func_150235_h() { return this.style.getClickEvent(); }
    public HoverEvent func_150210_i() { return this.style.getHoverEvent(); }
    public String func_179986_j() { return this.style.getInsertion(); }
    /** createShallowCopy, createDeepCopy */
    public StyleCompat func_150232_l() { return new StyleCompat().set(this.style); }
    public StyleCompat func_150206_m() { return new StyleCompat().set(this.style); }

    @Override
    public String toString() { return this.style.toString(); }
}
