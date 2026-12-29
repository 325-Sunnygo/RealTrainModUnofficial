package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.portofino.realtrainmodunofficial.network.MovingMachinePayload;
import jp.ngt.rtm.block.BlockMovingMachine;
import jp.ngt.rtm.block.tileentity.TileEntityMovingMachine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** 本家 GuiMovingMachine */
public class MovingMachineScreen extends RtmScreen {
    private static final String[] LABELS = {"Width", "Height", "Depth", "Speed"};
    private static final String[] VEHICLE_TYPES = {"Car", "Ship", "Plane"};

    private final TileEntityMovingMachine machine;
    private final EditBox[] fields = new EditBox[LABELS.length];
    private boolean guide;
    private int vehicleType;

    public MovingMachineScreen(TileEntityMovingMachine machine) {
        super(Component.empty());
        this.machine = machine;
        this.guide = machine.guideVisibility;
        this.vehicleType = Math.floorMod(machine.vehicleType, VEHICLE_TYPES.length);
    }

    public static void open(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof TileEntityMovingMachine machine) {
            mc.setScreen(new MovingMachineScreen(machine));
        }
    }

    @Override
    protected void init() {
        int hw = this.width / 2;
        String[] values = {String.valueOf(this.machine.width), String.valueOf(this.machine.height),
            String.valueOf(this.machine.depth), String.valueOf(this.machine.speed)};
        for (int i = 0; i < LABELS.length; i++) {
            EditBox field = new EditBox(this.font, hw + 40, 44 + i * 24, 60, 20, Component.literal(LABELS[i]));
            field.setValue(values[i]);
            this.fields[i] = this.addRenderableWidget(field);
        }
        this.addRenderableWidget(Button.builder(this.guideLabel(), b -> {
            this.guide = !this.guide;
            b.setMessage(this.guideLabel());
        }).bounds(hw - 120, 44, 100, 20).build());
        // RTMU 独自: 乗り物の種類 (生成機だけ)
        if (this.machine.getBlockState().getBlock() instanceof BlockMovingMachine block && block.generator) {
            this.addRenderableWidget(Button.builder(Component.literal(VEHICLE_TYPES[this.vehicleType]), b -> {
                this.vehicleType = (this.vehicleType + 1) % VEHICLE_TYPES.length;
                b.setMessage(Component.literal(VEHICLE_TYPES[this.vehicleType]));
            }).bounds(hw - 120, 68, 100, 20).build());
        }
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
            this.send();
            this.onClose();
        }).bounds(hw - 155, this.height - 28, 150, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(hw + 5, this.height - 28, 150, 20).build());
    }

    private Component guideLabel() {
        return Component.literal("GuideVisibility : " + this.guide);
    }

    private float value(int index) {
        try {
            return Math.max(0.0F, Float.parseFloat(this.fields[index].getValue().trim()));
        } catch (NumberFormatException e) {
            return 0.0F;
        }
    }

    private void send() {
        PacketDistributor.sendToServer(new MovingMachinePayload(this.machine.getBlockPos(),
            (int) this.value(0), (int) this.value(1), (int) this.value(2),
            this.machine.offsetX, this.machine.offsetY, this.machine.offsetZ,
            this.value(3), this.guide, this.vehicleType));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        for (int i = 0; i < LABELS.length; i++) {
            PlainText.draw(g, this.font, LABELS[i], this.width / 2 + 10, 50 + i * 24, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
