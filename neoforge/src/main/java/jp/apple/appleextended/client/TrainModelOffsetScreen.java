package jp.apple.appleextended.client;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import jp.apple.appleextended.TrainModelBlockEntity;
import jp.apple.appleextended.TrainModelPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** 置物の位置調整 */
final class TrainModelOffsetScreen extends Screen {
    private static final String[] LABELS = {"Offset X", "Offset Y", "Offset Z",
        "Rotation Pitch (X)", "Rotation Yaw (Y)", "Rotation Roll (Z)", "Scale"};

    private final TrainModelBlockEntity block;
    private final EditBox[] fields = new EditBox[LABELS.length];

    TrainModelOffsetScreen(TrainModelBlockEntity block) {
        super(Component.literal("Offset"));
        this.block = block;
    }

    private float[] current() {
        TrainModelBlockEntity.Placement p = this.block.getPlacement();
        return new float[]{p.x(), p.y(), p.z(), p.pitch(), p.yaw(), p.roll(), p.scale()};
    }

    @Override
    protected void init() {
        float[] values = this.current();
        for (int i = 0; i < LABELS.length; i++) {
            EditBox field = new EditBox(this.font, this.width - 70, 20 + 30 * i, 60, 20, Component.literal(LABELS[i]));
            field.setValue(String.valueOf(values[i]));
            this.fields[i] = this.addRenderableWidget(field);
        }
        int y = this.height - 28;
        this.addRenderableWidget(Button.builder(Component.literal("適用して閉じる"), b -> {
            this.send();
            this.onClose();
        }).bounds(this.width / 2 - 158, y, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("適用"), b -> this.send())
            .bounds(this.width / 2 - 50, y, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> this.onClose())
            .bounds(this.width / 2 + 58, y, 100, 20).build());
    }

    private void send() {
        float[] values = this.current();
        for (int i = 0; i < values.length; i++) {
            try {
                values[i] = Float.parseFloat(this.fields[i].getValue().trim());
            } catch (NumberFormatException e) {
                // 数値でなければ今の値のまま
            }
        }
        PacketDistributor.sendToServer(new TrainModelPayload(this.block.getBlockPos(), this.block.getModel(),
            new TrainModelBlockEntity.Placement(values[0], values[1], values[2], values[3], values[4], values[5], values[6])));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // 車両が見えるよう暗くしない
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        for (int i = 0; i < LABELS.length; i++) {
            PlainText.draw(graphics, this.font, LABELS[i], this.width - 10 - this.font.width(LABELS[i]), 10 + 30 * i, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
