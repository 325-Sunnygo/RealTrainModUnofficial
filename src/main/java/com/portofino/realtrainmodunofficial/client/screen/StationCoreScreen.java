package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.portofino.realtrainmodunofficial.network.StationNamePayload;
import jp.ngt.rtm.block.tileentity.TileEntityStation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** 本家 GuiStation */
public class StationCoreScreen extends RtmScreen {
    private static final String[] LABELS = {"Name", "Width", "Height", "Depth"};

    private final TileEntityStation station;
    private final EditBox[] fields = new EditBox[LABELS.length];

    public StationCoreScreen(TileEntityStation station) {
        super(Component.empty());
        this.station = station;
    }

    public static void open(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof TileEntityStation station) {
            mc.setScreen(new StationCoreScreen(station));
        }
    }

    @Override
    protected void init() {
        int hw = this.width / 2;
        String[] values = {this.station.getStationName(), String.valueOf(this.station.width),
            String.valueOf(this.station.height), String.valueOf(this.station.depth)};
        for (int i = 0; i < LABELS.length; i++) {
            EditBox field = new EditBox(this.font, hw - 40, 60 + i * 24, i == 0 ? 80 : 60, 20, Component.literal(LABELS[i]));
            field.setMaxLength(i == 0 ? 255 : 32);
            field.setValue(values[i]);
            this.fields[i] = this.addRenderableWidget(field);
        }
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
            PacketDistributor.sendToServer(new StationNamePayload(this.station.getBlockPos(), this.fields[0].getValue(),
                this.size(1, this.station.width), this.size(2, this.station.height), this.size(3, this.station.depth)));
            this.onClose();
        }).bounds(hw - 155, this.height - 28, 150, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(hw + 5, this.height - 28, 150, 20).build());
    }

    private int size(int index, int fallback) {
        try {
            return Integer.parseInt(this.fields[index].getValue().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        for (int i = 0; i < LABELS.length; i++) {
            PlainText.draw(g, this.font, LABELS[i], this.width / 2 - 80, 66 + i * 24, 0xFFFFFF);
        }
    }
}
