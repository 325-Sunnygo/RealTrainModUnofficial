package com.portofino.realtrainmodunofficial.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 本家 GuiScreen 相当の土台。背景は 1.7.10 の drawDefaultBackground と同じ暗いグラデーションで、
 * 1.21 のぼかしとメニュー背景テクスチャは使わない。
 * Screen.render が背景を描くので、super.render を呼ぶ画面は自分で renderBackground を呼ばないこと。
 */
public abstract class RtmScreen extends Screen {
    protected RtmScreen(Component title) {
        super(title);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
    }
}
