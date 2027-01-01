package jp.apple.appleextended.config;

import com.portofino.realtrainmodunofficial.client.screen.RtmScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.IntStream;

/** AppleExtended の設定画面。サーバー側の項目は出さない (本家) */
public final class AppleConfigScreen extends RtmScreen {
    private static final int WIDTH = 200;
    private static final List<Integer> INTERVALS = IntStream.rangeClosed(0, 20).boxed().toList();
    private final Screen parent;

    public AppleConfigScreen(Screen parent) {
        super(Component.literal("AppleExtended Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<AppleConfig.Flag> flags = AppleConfig.FLAGS.stream()
            .filter(flag -> !flag.category().equals(AppleConfig.CATEGORY_SECURITY)).toList();
        int x = (this.width - WIDTH) / 2, y = Math.max(28, this.height / 2 - 12 * (flags.size() + 2));
        this.addRenderableWidget(CycleButton.<Integer>builder(value -> Component.literal(value == 0 ? "OFF" : value + " tick"))
            .withValues(INTERVALS).withInitialValue(AppleConfig.notchRepeatInterval)
            .withTooltip(value -> Tooltip.create(Component.literal("A/D でノッチを送る間隔")))
            .create(x, y, WIDTH, 20, Component.literal("notchRepeatInterval"), (button, value) -> AppleConfig.notchRepeatInterval = value));
        for (AppleConfig.Flag flag : flags) {
            y += 24;
            this.addRenderableWidget(CycleButton.onOffBuilder(flag.value().getAsBoolean())
                .withTooltip(value -> Tooltip.create(Component.literal(flag.comment())))
                .create(x, y, WIDTH, 20, Component.literal(flag.name()), (button, value) -> flag.setter().accept(value)));
        }
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(x, y + 30, WIDTH, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        AppleConfig.save();
        this.minecraft.setScreen(this.parent);
    }
}
