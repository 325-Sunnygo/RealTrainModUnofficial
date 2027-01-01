package jp.ngt.rtm.gui;

import com.portofino.realtrainmodunofficial.client.screen.ModelSelectScreen;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;

/** モデルの選択ボタン */
public class GuiButtonSelectModel extends GuiButton {
    private final ModelSetBase<?> modelSet;
    private final ModelSelectScreen parentGui;
    public boolean notCheckPos;
    /** 開く前から選ばれていた */
    public boolean isSelected;

    public GuiButtonSelectModel(int id, int x, int y, Object modelSet, String name, ModelSelectScreen parent) {
        super(id, x, y, 160, 32, name);
        this.modelSet = (ModelSetBase<?>) modelSet;
        this.parentGui = parent;
    }

    public GuiButtonSelectModel(int id, int x, int y, Object modelSet, String name) {
        this(id, x, y, modelSet, name, null);
        this.notCheckPos = true;
    }

    /** 画像だけを描く */
    public void renderButtonNormal(Object minecraft) {
        NGTUtilClient.bindTexture(this.modelSet.getButtonTexture());
        this.func_73729_b(this.field_146128_h, this.field_146129_i, 0, 0, 160, 32);
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        if (this.field_146125_m && (this.notCheckPos || this.field_146129_i >= -20 && this.field_146129_i < this.parentGui.height + 20)) {
            this.modelSet.renderSelectButton(this, minecraft, mouseX, mouseY);
        }
    }
}
