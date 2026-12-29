package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.renderer.MotormanSkinLoader;
import com.portofino.realtrainmodunofficial.network.MotormanSkinPayload;
import jp.ngt.rtm.entity.npc.EntityMotorman;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** RTMU 独自: 運転士のスキン選択 (しゃがんで右クリック) */
public class MotormanSkinScreen extends RtmScreen {
    private final EntityMotorman motorman;
    private final List<String> skins = new ArrayList<>(List.of("", "default", "santa", "shishi"));

    public MotormanSkinScreen(EntityMotorman motorman) {
        super(Component.empty());
        this.motorman = motorman;
        this.skins.addAll(MotormanSkinLoader.listSkins());
    }

    private static Component label(String skin) {
        return Component.literal("スキン: " + switch (skin) {
            case "" -> "既定 (季節)";
            case "default" -> "標準";
            case "santa" -> "サンタ";
            case "shishi" -> "獅子舞";
            default -> skin;
        });
    }

    @Override
    protected void init() {
        int y = this.height / 2 - 10;
        Button name = this.addRenderableWidget(Button.builder(label(this.motorman.getSkin()), b -> this.cycle(b, 1))
            .bounds(this.width / 2 - 106, y, 212, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.cycle(name, -1))
            .bounds(this.width / 2 - 130, y, 20, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> this.cycle(name, 1))
            .bounds(this.width / 2 + 110, y, 20, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
            .bounds(this.width / 2 - 75, this.height - 28, 150, 20).build());
    }

    private void cycle(Button name, int step) {
        String skin = this.skins.get(Math.floorMod(Math.max(0, this.skins.indexOf(this.motorman.getSkin())) + step, this.skins.size()));
        this.motorman.setSkin(skin);
        name.setMessage(label(skin));
        PacketDistributor.sendToServer(new MotormanSkinPayload(this.motorman.getId(), skin));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
