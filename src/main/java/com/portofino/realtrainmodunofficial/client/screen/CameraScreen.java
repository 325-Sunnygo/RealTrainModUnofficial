package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** jp.ngt.rtm.gui.GuiCamera */
public class CameraScreen extends RtmScreen {

    public CameraScreen() {
        super(Component.literal("Camera"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);

        int halfW = this.width / 2;
        // Legacy behavior.
        PlainText.centered(g, this.font, "R", halfW - 90, 25, 0xFF0000);
        PlainText.centered(g, this.font, "G", halfW - 90, 45, 0x00FF00);
        PlainText.centered(g, this.font, "B", halfW - 90, 65, 0x0000FF);
        PlainText.centered(g, this.font, "Hex", halfW - 90, 90, 0xFFFFFF);
        PlainText.centered(g, this.font, "Alpha", halfW - 95, 115, 0xFFFFFF);
        PlainText.centered(g, this.font, "Radius", halfW + 12, 65, 0xFFFFFF);

        // Legacy behavior.
        g.fill(halfW + 8, 20, halfW + 40, 52, 0xFFFFFFFF);
    }
}
