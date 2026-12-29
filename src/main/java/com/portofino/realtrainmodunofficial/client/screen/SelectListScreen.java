package com.portofino.realtrainmodunofficial.client.screen;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** 本家 GuiSelect: アイコンと名前の一覧。ダブルクリックで決定する。 */
public class SelectListScreen<T> extends RtmScreen {
    private static final ResourceLocation SLOT = ResourceLocation.withDefaultNamespace("container/slot");

    private final Screen previous;
    private final List<T> values;
    private final Function<T, Component> name;
    private final Function<T, ItemStack> icon;
    private final Consumer<T> onSelect;

    public SelectListScreen(Screen previous, List<T> values, Function<T, Component> name, Function<T, ItemStack> icon,
                            Consumer<T> onSelect) {
        super(Component.empty());
        this.previous = previous;
        this.values = values;
        this.name = name;
        this.icon = icon;
        this.onSelect = onSelect;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(new SelectionList());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(this.width / 2 - 75, this.height - 28, 150, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.previous);
    }

    private final class SelectionList extends ObjectSelectionList<Row> {
        SelectionList() {
            super(SelectListScreen.this.minecraft, SelectListScreen.this.width - 80, SelectListScreen.this.height - 40, 10, 24);
            this.setX(40);
            SelectListScreen.this.values.forEach(value -> this.addEntry(new Row(value)));
        }

        @Override
        public int getRowWidth() {
            return this.width - 20;
        }

        @Override
        protected int getScrollbarPosition() {
            return this.getRight() - 6;
        }
    }

    private final class Row extends ObjectSelectionList.Entry<Row> {
        private final T value;
        private final Component label;
        private final ItemStack stack;
        private long lastClick;

        Row(T value) {
            this.value = value;
            this.label = SelectListScreen.this.name.apply(value);
            this.stack = SelectListScreen.this.icon.apply(value);
        }

        @Override
        public Component getNarration() {
            return this.label;
        }

        @Override
        public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mouseX, int mouseY,
                           boolean hovered, float partialTick) {
            g.blitSprite(SLOT, left + 1, top + 1, 18, 18);
            g.renderItem(this.stack, left + 2, top + 2);
            g.drawString(SelectListScreen.this.font, this.label, left + 23, top + 6, 0xFFFFFF, false);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            long now = Util.getMillis();
            if (now - this.lastClick < 250L) {
                SelectListScreen.this.onSelect.accept(this.value);
                SelectListScreen.this.onClose();
            }
            this.lastClick = now;
            return true;
        }
    }
}
