package com.portofino.realtrainmodunofficial.client.screen.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.UnaryOperator;

/** 本家 GuiButtonWithScrollingListBox: 押すと選択肢の一覧を下に開くボタン */
public final class DropdownButton extends Button {
    private final IntSupplier index;
    private final List<String> options;
    private final UnaryOperator<String> format;
    private final IntConsumer onSelect;

    public DropdownButton(int x, int y, int width, int height, IntSupplier index, List<String> options,
                          UnaryOperator<String> format, IntConsumer onSelect, java.util.function.Consumer<DropdownButton> onOpen) {
        super(x, y, width, height, Component.empty(), button -> onOpen.accept((DropdownButton) button), DEFAULT_NARRATION);
        this.index = index;
        this.options = options;
        this.format = format;
        this.onSelect = onSelect;
    }

    @Override
    public Component getMessage() {
        // 親のコンストラクターからも呼ばれる
        if (this.options == null) {
            return Component.empty();
        }
        int i = this.index.getAsInt();
        return Component.literal(this.format.apply(i >= 0 && i < this.options.size() ? this.options.get(i) : "null"));
    }

    /** ホイール: 端まで行ったら反対側へ */
    public void cycle(int step) {
        if (this.options.isEmpty()) {
            return;
        }
        int next = this.index.getAsInt() + step;
        this.select(next < 0 ? this.options.size() - 1 : next >= this.options.size() ? 0 : next);
        this.playDownSound(Minecraft.getInstance().getSoundManager());
    }

    private void select(int i) {
        if (i != this.index.getAsInt()) {
            this.onSelect.accept(i);
        }
    }

    /** 本家 GuiScrollingListBox + GuiScrollingList */
    public static final class ListBox {
        private static final int ROW = 10;
        private static final int BAR = 6;
        private final DropdownButton owner;
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private double scroll;
        private boolean draggingBar;

        public ListBox(DropdownButton owner, int screenHeight) {
            this.owner = owner;
            this.x = owner.getX();
            this.y = owner.getY() + owner.getHeight();
            this.width = owner.getWidth();
            this.height = Math.min(owner.options.size() * ROW + 10, screenHeight - this.y - 5);
            owner.active = false;
        }

        public void close() {
            this.owner.active = true;
        }

        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        }

        private int maxScroll() {
            return Math.max(0, this.owner.options.size() * ROW - (this.height - 4));
        }

        private int thumbHeight() {
            return Mth.clamp(this.height * this.height / Math.max(1, this.owner.options.size() * ROW), 32, Math.max(32, this.height - 8));
        }

        public void scroll(double amount) {
            this.scroll = Mth.clamp(this.scroll - amount * ROW / 2.0D, 0.0D, this.maxScroll());
        }

        public void click(double mouseX, double mouseY) {
            if (mouseX >= this.x + this.width - BAR && this.maxScroll() > 0) {
                this.draggingBar = true;
                return;
            }
            int row = Mth.floor((mouseY - this.y - 4 + this.scroll) / ROW);
            if (row >= 0 && row < this.owner.options.size()) {
                this.owner.select(row);
            }
        }

        public void drag(double deltaY) {
            if (this.draggingBar) {
                deltaY *= -(double) this.maxScroll() / Math.max(1, this.height - this.thumbHeight());
            }
            this.scroll = Mth.clamp(this.scroll - deltaY, 0.0D, this.maxScroll());
        }

        public void release() {
            this.draggingBar = false;
        }

        public void render(GuiGraphics g, Font font) {
            int right = this.x + this.width;
            int bottom = this.y + this.height;
            g.pose().pushPose();
            g.pose().translate(0.0F, 0.0F, 400.0F);
            g.enableScissor(this.x, this.y, right, bottom);
            g.fillGradient(this.x, this.y, right, bottom, 0xC0101010, 0xD0101010);
            int selected = this.owner.index.getAsInt();
            for (int i = 0; i < this.owner.options.size(); i++) {
                int top = this.y + 4 + i * ROW - (int) this.scroll;
                if (top > bottom || top + ROW < this.y) {
                    continue;
                }
                if (i == selected) {
                    g.fill(this.x, top - 2, right - BAR, top + 8, 0xFF808080);
                    g.fill(this.x + 1, top - 1, right - BAR - 1, top + 7, 0xFF000000);
                }
                PlainText.centered(g, font, this.owner.options.get(i), this.x + (this.width - BAR) / 2, top - 1, 0xFFFFFF);
            }
            int max = this.maxScroll();
            if (max > 0) {
                int thumb = this.thumbHeight();
                int top = this.y + (int) (this.scroll * (this.height - thumb) / max);
                g.fill(right - BAR, this.y, right, bottom, 0xFF000000);
                g.fill(right - BAR, top, right, top + thumb, 0xFF808080);
                g.fill(right - BAR, top, right - 1, top + thumb - 1, 0xFFC0C0C0);
            }
            g.disableScissor();
            g.pose().popPose();
        }
    }
}
