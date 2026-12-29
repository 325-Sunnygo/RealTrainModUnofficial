package jp.apple.appleextended.client;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import com.portofino.realtrainmodunofficial.client.screen.RtmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** 読み込まれている全ての音 (パックの音も含む) から選ぶ。 */
final class SoundSelectScreen extends RtmScreen {
    private static final int ROW = 10;
    private static final int TOP = 70;

    private final Screen parent;
    private final Consumer<String> onSelect;
    private List<String> all = List.of();
    private List<String> filtered = List.of();
    private EditBox search;
    private int scroll;
    private boolean dragging;

    SoundSelectScreen(Screen parent, Consumer<String> onSelect) {
        super(Component.literal("Select Sound"));
        this.parent = parent;
        this.onSelect = onSelect;
    }

    @Override
    protected void init() {
        String keyword = this.search == null ? "" : this.search.getValue();
        this.all = this.minecraft.getSoundManager().getAvailableSounds().stream().map(ResourceLocation::toString).sorted().toList();
        this.search = new EditBox(this.font, this.width / 2 - 100, 40, 200, 20, Component.literal("Search"));
        this.search.setMaxLength(256);
        this.search.setValue(keyword);
        this.search.setResponder(this::filter);
        this.addRenderableWidget(this.search);
        this.setInitialFocus(this.search);
        this.addRenderableWidget(Button.builder(Component.literal("Back"), b -> this.onClose()).bounds(10, this.height - 30, 80, 20).build());
        this.filter(keyword);
    }

    private void filter(String keyword) {
        String lower = keyword.toLowerCase(Locale.ROOT);
        this.filtered = this.all.stream().filter(name -> name.toLowerCase(Locale.ROOT).contains(lower)).toList();
        this.scroll = 0;
    }

    private int rows() {
        return Mth.clamp((this.height - TOP - 45) / ROW, 1, 20);
    }

    private int maxScroll() {
        return Math.max(0, this.filtered.size() - this.rows());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int center = this.width / 2;
        if (mouseY < TOP || mouseY >= TOP + this.rows() * ROW) {
            return false;
        }
        if (mouseX >= center - 100 && mouseX <= center + 100) {
            int index = (int) (mouseY - TOP) / ROW + this.scroll;
            // 一覧に無い名前は、入力した文字をそのまま使う
            String selected = index < this.filtered.size() ? this.filtered.get(index) : this.search.getValue();
            if (!selected.isEmpty()) {
                this.onSelect.accept(selected);
                this.onClose();
            }
            return true;
        }
        if (mouseX >= center + 110 && mouseX <= center + 120) {
            this.dragging = true;
            this.scrollToMouse(mouseY);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging) {
            this.scrollToMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void scrollToMouse(double mouseY) {
        double ratio = (mouseY - TOP - 5.0D) / Math.max(1, this.rows() * ROW - 10);
        this.scroll = Mth.clamp((int) Math.round(ratio * this.maxScroll()), 0, this.maxScroll());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.scroll = Mth.clamp(this.scroll - (int) Math.signum(scrollY), 0, this.maxScroll());
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int center = this.width / 2;
        int rows = this.rows();
        PlainText.centered(graphics, this.font, this.title, center, 15, 0xFFFFFF);
        graphics.fill(center - 105, TOP - 5, center + 105, TOP + rows * ROW + 5, 0xFF404040);
        for (int i = 0; i < rows && this.scroll + i < this.filtered.size(); i++) {
            int y = TOP + i * ROW;
            boolean hovered = mouseX >= center - 100 && mouseX <= center + 100 && mouseY >= y && mouseY < y + ROW;
            PlainText.draw(graphics, this.font, this.font.plainSubstrByWidth(this.filtered.get(this.scroll + i), 200),
                center - 100, y, hovered ? 0xFFFF00 : 0xFFFFFF);
        }
        if (this.filtered.isEmpty() && !this.search.getValue().isEmpty()) {
            PlainText.centered(graphics, this.font, "Not found. Click here to use raw ID.", center, TOP + 10, 0xAAAAAA);
        }
        if (this.maxScroll() > 0) {
            int y = TOP + this.scroll * (rows * ROW - 10) / this.maxScroll();
            graphics.fill(center + 115, TOP, center + 116, TOP + rows * ROW, 0xFFFFFFFF);
            graphics.fill(center + 110, y, center + 120, y + 10, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
