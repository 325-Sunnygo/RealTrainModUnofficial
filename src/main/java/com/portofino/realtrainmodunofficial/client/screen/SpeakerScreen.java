package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.network.ConfigureSpeakerPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** 本家 GuiSpeaker。ボタンは画面に入る行だけ作る。 */
public class SpeakerScreen extends RtmScreen {
    private static final int SLOTS = 64;
    private static final int ROW = 20;
    private static final int SELECT_WIDTH = 30;
    private static final int SOUND_WIDTH = 200;

    private final BlockPos pos;
    private final List<Button> rows = new ArrayList<>();
    private List<String> sounds = List.of();
    private EditBox searchField;
    private String searchText = "";
    private int scrollMain;
    private int scrollSub;
    private int chooseSoundId;

    public SpeakerScreen(BlockPos pos) {
        super(Component.empty());
        this.pos = pos.immutable();
    }

    @Override
    protected void init() {
        this.rows.clear();
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
            .bounds(this.width / 2 + 20, this.height - 28, 120, 20).build());
        this.searchField = new EditBox(this.font, this.width / 2 - 140, this.height - 28, 120, 20, Component.empty());
        this.searchField.setMaxLength(32767);
        this.searchField.setValue(this.searchText);
        this.searchField.setResponder(text -> {
            this.searchText = text;
            this.initSoundList();
        });
        this.addRenderableWidget(this.searchField);
        this.initSoundList();
    }

    private void initSoundList() {
        this.scrollSub = 0;
        // 本家 RTMSoundHandler.ALL_OGG_FILES: パックの sound_ ドメインの音
        this.sounds = this.chooseSoundId <= 0 ? List.of()
            : this.minecraft.getSoundManager().getAvailableSounds().stream()
                .filter(id -> id.getNamespace().startsWith("sound_"))
                .map(Object::toString)
                .filter(id -> id.contains(this.searchText))
                .sorted().toList();
        this.rebuildRows();
    }

    private void rebuildRows() {
        this.rows.forEach(this::removeWidget);
        this.rows.clear();
        int visible = this.height / ROW + 1;
        for (int i = this.scrollMain; i < Math.min(SLOTS, this.scrollMain + visible); i++) {
            int id = i + 1;
            Button button = Button.builder(Component.literal("select"), b -> {
                this.chooseSoundId = id;
                this.rebuildWidgets();
            }).bounds(this.width - SELECT_WIDTH, (i - this.scrollMain) * ROW, SELECT_WIDTH, ROW).build();
            button.active = id != this.chooseSoundId;
            this.rows.add(this.addRenderableWidget(button));
        }
        for (int i = this.scrollSub; i < Math.min(this.sounds.size(), this.scrollSub + visible); i++) {
            String sound = this.sounds.get(i);
            this.rows.add(this.addRenderableWidget(Button.builder(Component.literal(sound), b -> this.choose(sound))
                .bounds(this.width - SELECT_WIDTH - SOUND_WIDTH, (i - this.scrollSub) * ROW, SOUND_WIDTH, ROW).build()));
        }
    }

    private void choose(String sound) {
        PacketDistributor.sendToServer(new ConfigureSpeakerPayload(this.pos, this.chooseSoundId, sound));
        this.chooseSoundId = 0;
        this.onClose();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0D) {
            int step = scrollY > 0.0D ? 1 : -1;
            if (this.chooseSoundId > 0) {
                this.scrollSub = scroll(this.scrollSub - step, this.sounds.size());
            } else {
                this.scrollMain = scroll(this.scrollMain - step, SLOTS);
            }
            this.rebuildRows();
        }
        return true;
    }

    private static int scroll(int scroll, int max) {
        return Math.max(0, Math.min(scroll, max - 1));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!(this.minecraft.level.getBlockEntity(this.pos) instanceof InstalledObjectBlockEntity speaker)) {
            return;
        }
        for (int i = this.scrollMain; i < SLOTS; i++) {
            int y = (i - this.scrollMain) * ROW + 4;
            if (y > this.height) {
                break;
            }
            PlainText.draw(graphics, this.font, (i + 1) + " : " + speaker.getSpeakerSound(i + 1), 20, y, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
