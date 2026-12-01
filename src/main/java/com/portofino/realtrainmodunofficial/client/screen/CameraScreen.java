package com.portofino.realtrainmodunofficial.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** jp.ngt.rtm.gui.GuiCamera */
public class CameraScreen extends Screen {

    public CameraScreen() {
        super(Component.literal("Camera"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fillGradient(0,0,width,height,0xC0101010,0xD0101010);
        super.render(g, mouseX, mouseY, partialTick);

        int halfW = this.width / 2;
        // Legacy behavior.
        g.drawCenteredString(this.font, "R", halfW - 90, 25, 0xFF0000);
        g.drawCenteredString(this.font, "G", halfW - 90, 45, 0x00FF00);
        g.drawCenteredString(this.font, "B", halfW - 90, 65, 0x0000FF);
        g.drawCenteredString(this.font, "Hex", halfW - 90, 90, 0xFFFFFF);
        g.drawCenteredString(this.font, "Alpha", halfW - 95, 115, 0xFFFFFF);
        g.drawCenteredString(this.font, "Radius", halfW + 12, 65, 0xFFFFFF);

        // Legacy behavior.
        g.fill(halfW + 8, 20, halfW + 40, 52, 0xFFFFFFFF);
    }

}
