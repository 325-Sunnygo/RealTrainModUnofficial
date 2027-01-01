package jp.ngt.mccompat.gui;

import jp.ngt.mccompat.Gui;
import net.minecraft.client.resources.language.I18n;

import java.util.ArrayList;
import java.util.List;

/** 旧 GuiLabel */
public class GuiLabel extends Gui {
    public int field_146167_a, field_146161_f;
    public int field_146162_g, field_146174_h;
    /** id */
    public int field_175204_i;
    public boolean field_146172_j = true;
    private final List<String> lines = new ArrayList<>();
    private boolean centered;
    private final int color;

    public GuiLabel(Object font, int id, int x, int y, int width, int height, int color) {
        this.field_175204_i = id;
        this.field_146162_g = x;
        this.field_146174_h = y;
        this.field_146167_a = width;
        this.field_146161_f = height;
        this.color = color;
    }

    /** addLine */
    public void func_175202_a(String key) {
        this.lines.add(I18n.get(key));
    }

    /** setCentered */
    public GuiLabel func_175203_a() {
        this.centered = true;
        return this;
    }

    /** drawLabel */
    public void func_146159_a(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146172_j) {
            return;
        }
        int y = this.field_146174_h + this.field_146161_f / 2 - this.lines.size() * 10 / 2;
        for (String line : this.lines) {
            if (this.centered) {
                this.func_73732_a(null, line, this.field_146162_g + this.field_146167_a / 2, y, this.color);
            } else {
                this.func_73731_b(null, line, this.field_146162_g, y, this.color);
            }
            y += 10;
        }
    }
}
