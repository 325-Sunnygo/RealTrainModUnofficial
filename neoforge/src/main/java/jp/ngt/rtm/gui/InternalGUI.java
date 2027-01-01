package jp.ngt.rtm.gui;

import jp.ngt.mccompat.input.Mouse;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.NGTRenderHelper;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;

/** モデルの面に置く画面。見ている所を右クリックで押す */
public class InternalGUI {
    private final float startX, startY, width, height;
    private int color;
    private final List<InternalButton> buttons = new ArrayList<>();
    private boolean mouseClicked;

    public InternalGUI(float startX, float startY, float width, float height) {
        this.startX = startX;
        this.startY = startY;
        this.width = width;
        this.height = height;
    }

    public InternalGUI setColor(int color) {
        this.color = color;
        return this;
    }

    public InternalButton addButton(InternalButton button) {
        this.buttons.add(button);
        return button;
    }

    public void render() {
        GL11Facade.glPushMatrix();
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawing(7);
        tessellator.setColorRGBA_I(this.color, 176);
        NGTRenderHelper.addQuadGuiFaceWithSize(this.startX, this.startY, this.width, this.height, 0.0F);
        tessellator.draw();
        GL11Facade.glDisable(GL11Facade.GL_BLEND);
        boolean playing = Minecraft.getInstance().screen == null, pressed = Mouse.isButtonDown(1);
        if (!pressed && playing) {
            this.mouseClicked = false;
        }
        GLHelper.startMousePicking(2.0F);
        for (int i = 0; i < this.buttons.size(); i++) {
            GL11Facade.glLoadName(i + 1);
            this.buttons.get(i).hovered = false;
            this.buttons.get(i).render(true);
        }
        if (GLHelper.finishMousePicking() > 0) {
            int id = GLHelper.getPickedObjId(0) - 1;
            if (id >= 0 && id < this.buttons.size()) {
                InternalButton button = this.buttons.get(id);
                button.hovered = true;
                if (!this.mouseClicked && pressed && playing) {
                    this.mouseClicked = true;
                    if (button.getListner() != null) {
                        button.getListner().onClick(button);
                    }
                    Minecraft.getInstance().player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 1.0F);
                }
            }
        }
        this.buttons.forEach(button -> button.render(false));
        GL11Facade.glPopMatrix();
    }
}
