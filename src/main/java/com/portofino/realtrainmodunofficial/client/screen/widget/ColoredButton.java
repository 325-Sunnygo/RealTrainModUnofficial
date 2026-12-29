package com.portofino.realtrainmodunofficial.client.screen.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** 本家 GuiButtonColored: 単色のボタン */
public final class ColoredButton extends Button {
    private final int color;
    private final int textColor;

    public ColoredButton(int x, int y, int width, int height, String text, int color, int textColor, OnPress onPress) {
        super(x, y, width, height, Component.literal(text), onPress, DEFAULT_NARRATION);
        this.color = 0xFF000000 | color;
        this.textColor = 0xFF000000 | textColor;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, this.color);
        PlainText.centered(g, Minecraft.getInstance().font, this.getMessage(),
            this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, this.textColor);
    }
}
