package com.portofino.realtrainmodunofficial.client.screen.widget;

import com.portofino.realtrainmodunofficial.client.render.LegacyOverlay;
import jp.ngt.mccompat.Minecraft;
import jp.ngt.mccompat.gui.GuiButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** 旧ボタンを今の画面に置く */
public final class LegacyButtonWidget extends AbstractWidget {
    private final GuiButton button;
    private final Consumer<GuiButton> onPress;

    public LegacyButtonWidget(GuiButton button, Consumer<GuiButton> onPress) {
        super(button.field_146128_h, button.field_146129_i, button.field_146120_f, button.field_146121_g, Component.literal(button.field_146126_j));
        this.button = button;
        this.onPress = onPress;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        LegacyOverlay.gui(graphics, () -> this.button.func_146112_a(Minecraft.func_71410_x(), mouseX, mouseY));
    }

    @Override
    protected boolean clicked(double mouseX, double mouseY) {
        return this.button.func_146116_c(Minecraft.func_71410_x(), (int) mouseX, (int) mouseY);
    }

    @Override
    public void playDownSound(SoundManager sounds) {
        this.button.func_146113_a(Minecraft.func_71410_x().func_147118_V());
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.onPress.accept(this.button);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
