package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.RTMUConfig;
import com.portofino.realtrainmodunofficial.client.RtmuSettings;
import jp.ngt.rtm.RTMConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** RTMU の設定画面。Esc メニューから開く */
public final class RtmuSettingsScreen extends RtmScreen {
    private static final int WIDTH = 240;
    /** マーカーを置ける距離の選択肢 [m] */
    private static final int NEAREST = 10, FARTHEST = 300, STEP = 10;

    private final Screen parent;
    /** RTM.cfg の railGeneratingDistance。閉じる時に書く */
    private int markerDistance = RTMConfig.railGeneratingDistance;

    public RtmuSettingsScreen(Screen parent) {
        super(Component.literal("RTMU設定"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = (this.width - WIDTH) / 2, y = Math.max(32, this.height / 2 - 40);
        this.addRenderableWidget(CycleButton.onOffBuilder(RtmuSettings.realtimeSound())
            .withTooltip(value -> Tooltip.create(Component.literal(
                "乗っている車両に音スクリプトがある時、走行音を RTMU が波形から作って鳴らします。元の音は止めます")))
            .create(x, y, WIDTH, 20, Component.literal("走行音リアルタイム波形生成"), (button, value) -> RtmuSettings.setRealtimeSound(value)));
        this.addRenderableWidget(new DistanceSlider(x, y + 24));
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(x, y + 54, WIDTH, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        // RTM.cfg にも同じ値を書く
        if (this.markerDistance != RTMConfig.railGeneratingDistance) RTMUConfig.set("railGeneratingDistance", this.markerDistance);
        this.minecraft.setScreen(this.parent);
    }

    /** 10 m 刻み。RTM.cfg に刻みの外の値があれば、動かすまでそのまま */
    private final class DistanceSlider extends AbstractSliderButton {
        private DistanceSlider(int x, int y) {
            super(x, y, WIDTH, 20, Component.empty(),
                (Math.clamp(RtmuSettingsScreen.this.markerDistance, NEAREST, FARTHEST) - NEAREST) / (double) (FARTHEST - NEAREST));
            this.setTooltip(Tooltip.create(Component.literal("マーカー同士をつなげられる距離です。RTM.cfg の GeneratingDistance と同じ値です")));
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal("マーカーを置ける距離: " + RtmuSettingsScreen.this.markerDistance + " m"));
        }

        @Override
        protected void applyValue() {
            int steps = (int) Math.round(this.value * (FARTHEST - NEAREST) / STEP);
            RtmuSettingsScreen.this.markerDistance = NEAREST + steps * STEP;
        }
    }
}
