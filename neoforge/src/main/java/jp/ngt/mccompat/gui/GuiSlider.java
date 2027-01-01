package jp.ngt.mccompat.gui;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;

/** GuiSlider。つまみを引いて値を決める */
public class GuiSlider extends GuiButton {
    /** FormatHelper */
    public interface FormatHelper {
        String func_175318_a(int id, String name, float value);
    }

    /** isMouseDown */
    public boolean field_175228_o;
    /** sliderPosition: 0～1 */
    private float field_175227_p;
    private final String name;
    private final float min, max;
    private final GuiResponder responder;
    private final FormatHelper format;

    public GuiSlider(GuiResponder responder, int id, int x, int y, String name, float min, float max, float value, FormatHelper format) {
        super(id, x, y, 150, 20, "");
        this.name = name;
        this.min = min;
        this.max = max;
        this.field_175227_p = (value - min) / (max - min);
        this.format = format;
        this.responder = responder;
        this.field_146126_j = this.func_175221_e();
    }

    /** getSliderValue, getSliderPosition */
    public float func_175220_c() { return this.min + (this.max - this.min) * this.field_175227_p; }

    public float func_175217_d() { return this.field_175227_p; }

    /** setSliderValue, setSliderPosition */
    public void func_175218_a(float value, boolean tell) {
        this.field_175227_p = (value - this.min) / (this.max - this.min);
        this.changed(tell);
    }

    public void func_175219_a(float position) {
        this.field_175227_p = position;
        this.changed(true);
    }

    private void changed(boolean tell) {
        this.field_146126_j = this.func_175221_e();
        if (tell && this.responder != null) {
            this.responder.func_175320_a(this.field_146127_k, this.func_175220_c());
        }
    }

    /** getDisplayString */
    public String func_175221_e() {
        return this.format == null ? I18n.get(this.name) + ": " + this.func_175220_c() : this.format.func_175318_a(this.field_146127_k, I18n.get(this.name), this.func_175220_c());
    }

    @Override
    public int func_146114_a(boolean hovered) { return 0; }

    @Override
    public void func_146119_b(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146125_m) {
            return;
        }
        if (this.field_175228_o) {
            this.drag(mouseX);
        }
        int x = this.field_146128_h + (int) (this.field_175227_p * (this.field_146120_f - 8));
        this.func_73729_b(x, this.field_146129_i, 0, 66, 4, 20);
        this.func_73729_b(x + 4, this.field_146129_i, 196, 66, 4, 20);
    }

    private void drag(int mouseX) {
        this.func_175219_a(Mth.clamp((mouseX - this.field_146128_h - 4) / (float) (this.field_146120_f - 8), 0.0F, 1.0F));
    }

    @Override
    public boolean func_146116_c(Object minecraft, int mouseX, int mouseY) {
        if (!super.func_146116_c(minecraft, mouseX, mouseY)) {
            return false;
        }
        this.drag(mouseX);
        this.field_175228_o = true;
        return true;
    }

    @Override
    public void func_146118_a(int mouseX, int mouseY) { this.field_175228_o = false; }
}
