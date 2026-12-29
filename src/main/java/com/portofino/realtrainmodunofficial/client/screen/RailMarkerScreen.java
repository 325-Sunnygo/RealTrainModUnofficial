package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.portofino.realtrainmodunofficial.network.MarkerAnchorPayload;
import jp.ngt.rtm.rail.RTMRailBlocks;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** 本家 GuiRailMarker */
public class RailMarkerScreen extends RtmScreen {
    private static final String[] LABELS = {
        "Anchor Yaw", "Anchor Pitch", "Anchor Length H", "Anchor Length V", "Cant Center", "Cant Edge", "Cant Random"
    };

    private final TileEntityMarker marker;
    private final EditBox[] fields = new EditBox[LABELS.length];

    public RailMarkerScreen(TileEntityMarker marker) {
        super(Component.empty());
        this.marker = marker;
    }

    @Override
    protected void init() {
        RailPosition rp = this.marker.getMarkerRP();
        float[] values = {rp.anchorYaw, rp.anchorPitch, rp.anchorLengthHorizontal, rp.anchorLengthVertical,
            rp.cantCenter, rp.cantEdge, rp.cantRandom};
        boolean isSwitch = this.marker.getBlockState().is(RTMRailBlocks.MARKER_SWITCH.get());
        for (int i = 0; i < LABELS.length; i++) {
            EditBox field = new EditBox(this.font, this.width - 70, 20 + i * 30, 60, 20, Component.literal(LABELS[i]));
            field.setValue(String.valueOf(values[i]));
            field.setEditable(!isSwitch || i != 1 && i != 3 && i != 4 && i != 5);
            this.fields[i] = this.addRenderableWidget(field);
        }
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
            this.apply(rp);
            this.onClose();
        }).bounds(this.width / 2 - 105, this.height - 28, 100, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(this.width / 2 + 5, this.height - 28, 100, 20).build());
    }

    private float value(int index, float fallback) {
        try {
            float value = Float.parseFloat(this.fields[index].getValue().trim());
            return Float.isFinite(value) ? value : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void apply(RailPosition rp) {
        rp.anchorYaw = this.value(0, rp.anchorYaw);
        rp.anchorPitch = this.value(1, rp.anchorPitch);
        rp.anchorLengthHorizontal = this.value(2, rp.anchorLengthHorizontal);
        rp.anchorLengthVertical = this.value(3, rp.anchorLengthVertical);
        rp.cantCenter = this.value(4, rp.cantCenter);
        rp.cantEdge = this.value(5, rp.cantEdge);
        rp.cantRandom = this.value(6, rp.cantRandom);
        this.marker.onChangeRailShape();
        PacketDistributor.sendToServer(new MarkerAnchorPayload(this.marker.getBlockPos(), rp.writeToNBT()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        for (int i = 0; i < LABELS.length; i++) {
            PlainText.centered(g, this.font, LABELS[i], this.width - 70, 10 + i * 30, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
