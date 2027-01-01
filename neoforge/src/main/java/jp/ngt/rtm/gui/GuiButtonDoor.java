package jp.ngt.rtm.gui;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.RTMCore;

/** ドアのスイッチ */
public class GuiButtonDoor extends GuiButton {
    private static final ResourceLocation TEXTURE = new ResourceLocation("rtm", "textures/gui/tab_inventory.png");

    public boolean opened;

    public GuiButtonDoor(int id, int x, int y, int width, int height) {
        super(id, x, y, width, height, "");
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146125_m) {
            return;
        }
        int x = this.field_146128_h, y = this.field_146129_i;
        NGTUtilClient.bindTexture(TEXTURE);
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
        this.field_146123_n = mouseX >= x && mouseY >= y && mouseX < x + this.field_146120_f && mouseY < y + this.field_146121_g;
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        // スイッチ、本体、ランプ
        this.func_73729_b(x + 25, y + (this.opened ? -10 : -4), 242, 80, 14, 100);
        this.func_73729_b(x, y, 192, 0, 64, 80);
        this.func_73729_b(x + 44, y + 48, 224, this.opened ? 80 : 88, 8, 8);
        this.func_146119_b(minecraft, mouseX, mouseY);
    }

    @Override
    public void func_146113_a(Object soundHandler) {
        RTMCore.proxy.playSound(net.minecraft.client.Minecraft.getInstance().player, new ResourceLocation("rtm", "train.lever"), 1.0F, 1.0F);
    }
}
