package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.network.SignalConverterPayload;
import jp.ngt.rtm.electric.SignalConverterType;
import jp.ngt.rtm.electric.TileEntitySignalConverter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** signalconvert set jp.ngt.rtm.gui.GuiSignalConverter */
public class SignalConverterScreen extends Screen {
    private final BlockPos pos;
    private final SignalConverterType type;
    private final int[] initial;
    private int comparatorIndex;
    private EditBox valueTrue;
    private EditBox valueFalse;

    public SignalConverterScreen(BlockPos pos, SignalConverterType type, int[] signalLevel, int comparator) {
        super(Component.translatable("screen.realtrainmodunofficial.signal_converter"));
        this.pos = pos;
        this.type = type;
        this.initial = signalLevel;
        this.comparatorIndex = comparator;
    }

    @Override
    protected void init() {
        int hw = this.width / 2;

        // Legacy behavior.
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
            this.sendPacket();
            this.onClose();
        }).bounds(hw - 155, this.height - 28, 150, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(hw + 5, this.height - 28, 150, 20).build());

        int i0 = 0;
        if (this.type == SignalConverterType.RSOut) {
            // Legacy behavior.
            this.addRenderableWidget(Button.builder(
                Component.literal(TileEntitySignalConverter.ComparatorType.getType(this.comparatorIndex).operator),
                b -> {
                    this.comparatorIndex = (this.comparatorIndex + 1)
                        % TileEntitySignalConverter.ComparatorType.values().length;
                    b.setMessage(Component.literal(
                        TileEntitySignalConverter.ComparatorType.getType(this.comparatorIndex).operator));
                }).bounds(hw - 36, 60, 30, 20).build());
            i0 = 16;
        }

        this.valueTrue = new EditBox(this.font, hw - 20 + i0, 60, 40, 20, Component.literal("signal0"));
        this.valueTrue.setMaxLength(5);
        this.valueTrue.setValue(Integer.toString(this.initial[0]));
        this.addRenderableWidget(this.valueTrue);

        // Legacy behavior.
        if (this.type == SignalConverterType.RSIn || this.type == SignalConverterType.Wireless) {
            this.valueFalse = new EditBox(this.font, hw - 20 + i0, 100, 40, 20, Component.literal("signal1"));
            this.valueFalse.setMaxLength(5);
            this.valueFalse.setValue(Integer.toString(this.initial[1]));
            this.addRenderableWidget(this.valueFalse);
        }
    }

    /** formatSignalLevel: value return */
    private int[] formatSignalLevel() {
        int[] ia = new int[2];
        EditBox[] fields = {this.valueTrue, this.valueFalse};
        for (int i = 0; i < fields.length; ++i) {
            if (fields[i] == null) {
                continue;
            }
            // Legacy behavior.
            int max = 127;
            if (this.type == SignalConverterType.Wireless) {
                max = i == 1 ? 25 : 32767;
            }
            int value = clampFromString(fields[i].getValue(), 0, max);
            fields[i].setValue(String.valueOf(value));
            ia[i] = value;
        }
        return ia;
    }

    /** NGTMath.getIntFromString(s, min, max, def) */
    private static int clampFromString(String s, int min, int max) {
        int value;
        try {
            value = Integer.parseInt(s.trim());
        } catch (Exception e) {
            value = 0;
        }
        return Math.max(min, Math.min(max, value));
    }

    /** sendPacket: RSIn / Wireless outer 2 value 0 */
    private void sendPacket() {
        int[] ia = this.formatSignalLevel();
        if (this.type != SignalConverterType.RSIn && this.type != SignalConverterType.Wireless) {
            ia[1] = 0;
        }
        PacketDistributor.sendToServer(new SignalConverterPayload(this.pos, ia[0], ia[1], this.comparatorIndex));
    }

    /** keyTyped: Enter value */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER
                || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER) {
            this.formatSignalLevel();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int hw = this.width / 2;
        // Legacy behavior.
        if (this.type == SignalConverterType.RSIn) {
            graphics.drawCenteredString(this.font, "Output signal level", hw, 30, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "RS_ON", hw, 45, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "RS_OFF", hw, 85, 0xFFFFFF);
        } else if (this.type == SignalConverterType.RSOut) {
            graphics.drawCenteredString(this.font, "Input signal level", hw, 40, 0xFFFFFF);
        } else if (this.type == SignalConverterType.Wireless) {
            graphics.drawCenteredString(this.font, "Channel", hw, 45, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "Chunk Load Range", hw, 85, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public static void open(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null
            || !(mc.level.getBlockEntity(pos) instanceof TileEntitySignalConverter converter)) {
            return;
        }
        SignalConverterType type = converter.getConverterType();
        // Legacy behavior.
        if (type == SignalConverterType.Increment || type == SignalConverterType.Decrement) {
            return;
        }
        mc.setScreen(new SignalConverterScreen(pos, type,
            converter.getSignalLevel(), converter.getComparator().id));
    }

    /** 1.21 disabled ( 1.7.10 GUI ) */
    @Override
    protected void renderBlurredBackground(float partialTick) {
    }
}
