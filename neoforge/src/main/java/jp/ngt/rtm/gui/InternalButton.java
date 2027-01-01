package jp.ngt.rtm.gui;

import jp.ngt.mccompat.Minecraft;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTRenderHelper;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.ColorUtil;

/** モデルの面に置くボタン */
public class InternalButton {
    private final float startX, startY, width, height;
    private int color;
    private String text = "";
    private int textColor = 0xFFFFFF;
    private float textScale = 0.05F;
    private ButtonListner listner;
    public boolean hovered;

    public InternalButton(float startX, float startY, float width, float height) {
        this.startX = startX;
        this.startY = startY;
        this.width = width;
        this.height = height;
    }

    public InternalButton setText(String text, int color, float scale) {
        this.text = text;
        this.textColor = color;
        this.textScale = scale;
        return this;
    }

    public InternalButton setColor(int color) {
        this.color = color;
        return this;
    }

    public InternalButton setListner(ButtonListner listner) {
        this.listner = listner;
        return this;
    }

    public ButtonListner getListner() {
        return this.listner;
    }

    public void render(boolean pickMode) {
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawing(7);
        tessellator.setColorRGBA_I(this.hovered ? ColorUtil.multiplicating(this.color, 0xD0D0D0) : this.color, 255);
        NGTRenderHelper.addQuadGuiFaceWithSize(this.startX, this.startY, this.width, this.height, 0.01F);
        tessellator.draw();
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        if (!pickMode) {
            GL11Facade.glPushMatrix();
            GL11Facade.glScalef(this.textScale, -this.textScale, this.textScale);
            GL11Facade.glTranslatef(1.0D, 0.0D, 0.25D);
            Minecraft.func_71410_x().field_71466_p.func_85187_a(this.text, (int) Math.floor(this.startX / this.textScale),
                (int) Math.floor(-this.startY / this.textScale - 10.0F), this.textColor, false);
            GL11Facade.glPopMatrix();
        }
    }

    public interface ButtonListner {
        void onClick(InternalButton button);
    }
}
