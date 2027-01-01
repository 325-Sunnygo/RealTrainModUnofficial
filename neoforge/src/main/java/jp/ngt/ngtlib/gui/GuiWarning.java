package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.Minecraft;
import jp.ngt.mccompat.forge.RenderGameOverlayEvent;
import jp.ngt.mccompat.gui.GuiScreen;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTCertificate;
import net.minecraft.client.resources.language.I18n;

/** 認証が要る時の点滅 */
public class GuiWarning extends GuiScreen {
    private int counter;
    private boolean red;

    public GuiWarning(Object minecraft) {
    }

    public void onRender(RenderGameOverlayEvent event) {
        if (event.isCancelable() || event.type != RenderGameOverlayEvent.ElementType.EXPERIENCE || NGTCertificate.canUse()) {
            return;
        }
        if (++this.counter > 10) {
            this.counter = 0;
            this.red = !this.red;
        }
        GL11Facade.glPushMatrix();
        GL11Facade.glScalef(2.5D, 2.5D, 2.5D);
        Minecraft.func_71410_x().field_71466_p.func_78261_a(I18n.get("gui.warning"), 2, 5, this.red ? 0xFF0000 : 0xFFFF00);
        GL11Facade.glPopMatrix();
    }
}
