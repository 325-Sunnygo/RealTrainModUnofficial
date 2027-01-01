package jp.ngt.mccompat.gui;

import jp.ngt.mccompat.client.LegacyCallbacks;
import net.minecraft.client.resources.language.I18n;

/** GuiYesNo。はい・いいえ */
public class GuiYesNo extends GuiScreen {
    private final LegacyCallbacks.YesNo parent;
    private final String title, message, yes, no;
    private final int id;
    /** ticksUntilEnable */
    private int wait;

    public GuiYesNo(LegacyCallbacks.YesNo parent, String title, String message, int id) {
        this(parent, title, message, I18n.get("gui.yes"), I18n.get("gui.no"), id);
    }

    public GuiYesNo(LegacyCallbacks.YesNo parent, String title, String message, String yes, String no, int id) {
        this.parent = parent;
        this.title = title;
        this.message = message;
        this.yes = yes;
        this.no = no;
        this.id = id;
    }

    @Override
    public void func_73866_w_() {
        this.field_146292_n.add(new GuiButton(0, this.width / 2 - 155, this.height / 6 + 96, 150, 20, this.yes));
        this.field_146292_n.add(new GuiButton(1, this.width / 2 + 5, this.height / 6 + 96, 150, 20, this.no));
        this.func_146350_a(this.wait);
    }

    @Override
    public void func_146284_a(GuiButton button) { this.parent.func_73878_a(button.field_146127_k == 0, this.id); }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        this.func_73732_a(this.field_146289_q, this.title, this.width / 2, 70, 0xFFFFFF);
        this.func_73732_a(this.field_146289_q, this.message, this.width / 2, 90, 0xFFFFFF);
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    /** setButtonDelay */
    public void func_146350_a(int ticks) {
        this.wait = ticks;
        this.field_146292_n.forEach(button -> ((GuiButton) button).field_146124_l = ticks <= 0);
    }

    @Override
    public void func_73876_c() {
        if (this.wait > 0) {
            this.func_146350_a(this.wait - 1);
        }
    }
}
