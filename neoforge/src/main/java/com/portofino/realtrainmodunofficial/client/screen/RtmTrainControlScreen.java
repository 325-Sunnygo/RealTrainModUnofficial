package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.client.screen.widget.DropdownButton;
import com.portofino.realtrainmodunofficial.network.TrainControlPayload;
import jp.apple.appleextended.ats.AtsAeTickHandler;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.entity.train.util.FormationEntry;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.entity.train.util.TrainState.TrainStateType;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/** 運転台 (本家 GuiTrainControlPanel) */
public class RtmTrainControlScreen extends RtmContainerScreen<RtmTrainControlScreen.PanelMenu> {
    private static final int TAB_W = 28;
    private static final int TAB_H = 32;

    private enum Tab {
        INVENTORY("Player_Inventory", "tab_inventory", new ItemStack(Blocks.CHEST)),
        SETTING("Setting", "tab_setting", new ItemStack(RealTrainModUnofficialItems.CROWBAR_ITEM.get())),
        FUNCTION("Function", "tab_setting", new ItemStack(RealTrainModUnofficialItems.WRENCH_ITEM.get())),
        FORMATION("Formation", "tab_formation", new ItemStack(RealTrainModUnofficialItems.TRAIN_ITEM.get()));

        final String label;
        final ResourceLocation texture;
        final ItemStack icon;

        Tab(String label, String texture, ItemStack icon) {
            this.label = label;
            this.texture = ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/" + texture + ".png");
            this.icon = icon;
        }

        int x() {
            return this.ordinal() * (TAB_W + 1);
        }
    }

    private final EntityTrainBase train;
    private final Player player;
    private final Button[] directionButtons = new Button[3];
    private DropdownButton.ListBox listBox;

    public RtmTrainControlScreen(EntityTrainBase train) {
        super(new PanelMenu(Minecraft.getInstance().player), Minecraft.getInstance().player.getInventory(),
            Component.literal("Train Control Panel"), 176, 166);
        this.train = train;
        this.player = Minecraft.getInstance().player;
    }

    @Override
    protected void init() {
        super.init();
        this.rebuild();
    }

    private void rebuild() {
        this.clearWidgets();
        this.listBox = null;
        Arrays.fill(this.directionButtons, null);
        switch (this.menu.tab) {
            case SETTING -> this.addSettingButtons();
            case FUNCTION -> this.addFunctionButtons();
            case FORMATION -> this.addFormationButtons();
            case INVENTORY -> {
            }
        }
        this.addRenderableWidget(new DoorButton(this.leftPos + this.imageWidth + 20, this.topPos + 20, false));
        this.addRenderableWidget(new DoorButton(this.leftPos - 84, this.topPos + 20, true));
    }

    private void addSettingButtons() {
        int x = this.leftPos;
        int y = this.topPos;
        this.addStateButton(x + 4, y + 4, 82, TrainStateType.State_InteriorLight);
        this.addStateButton(x + 90, y + 4, 82, TrainStateType.State_Light);
        this.addStateButton(x + 4, y + 28, 82, TrainStateType.State_Pantograph);
        for (int i = 0; i < 3; i++) {
            byte data = (byte) i;
            this.directionButtons[i] = this.addRenderableWidget(new LabelButton(x + 91 + 27 * i, y + 28, 27,
                () -> this.stateText(TrainStateType.State_Direction, data),
                b -> this.setState(TrainStateType.State_Direction, data)));
        }
        this.updateDirectionButtons();

        this.addStateButton(x + 28, y + 52, 120, TrainStateType.State_ChunkLoader);
        this.addArrows(y + 52, TrainStateType.State_ChunkLoader);

        TrainConfig config = this.train.getConfig();
        // ATS は出ている段のすぐ下。全部出ている時だけ、ホットバーとの間に収める
        int ats = y + 76;
        if (config.rollsignTexture != null && !config.rollsignTexture.isBlank()
                && config.rollsignNames != null && config.rollsignNames.length > 0) {
            this.addDropdown(y + 76, TrainStateType.State_Destination, Arrays.asList(config.rollsignNames));
            ats = y + 100;
        }
        if (config.sound_Announcement != null && config.sound_Announcement.length > 0) {
            this.addDropdown(y + 100, TrainStateType.State_Announcement,
                Arrays.stream(config.sound_Announcement).map(s -> s[0]).toList());
            ats = y + 121;
        }
        // AE の ATS
        this.addRenderableWidget(new LabelButton(x + 4, ats, 80, () -> AtsAeTickHandler.isEnabled(this.train) ? "ATS: ON" : "ATS: OFF",
            b -> this.send("apple_ats", AtsAeTickHandler.isEnabled(this.train) ? 0 : 1)));
    }

    private void addStateButton(int x, int y, int width, TrainStateType type) {
        this.addRenderableWidget(new StateButton(x, y, width, type));
    }

    private void addArrows(int y, TrainStateType type) {
        this.addRenderableWidget(new LabelButton(this.leftPos + 4, y, 20, () -> "<", b -> this.stepState(type, -1)));
        this.addRenderableWidget(new LabelButton(this.leftPos + 152, y, 20, () -> ">", b -> this.stepState(type, 1)));
    }

    private void addDropdown(int y, TrainStateType type, List<String> names) {
        String label = I18n.get("state." + type.stateName);
        this.addRenderableWidget(new DropdownButton(this.leftPos + 28, y, 120, 20,
            () -> this.train.getTrainStateData(type.id), names, name -> label + " " + name,
            i -> this.setState(type, i), this::openList));
        this.addArrows(y, type);
    }

    private void openList(DropdownButton button) {
        this.listBox = new DropdownButton.ListBox(button, this.height);
    }

    private void closeList() {
        this.listBox.close();
        this.listBox = null;
    }

    private void stepState(TrainStateType type, int step) {
        TrainConfig config = this.train.getConfig();
        int min = type.min;
        int max = switch (type) {
            case State_Destination -> config.rollsignNames == null ? 0 : config.rollsignNames.length - 1;
            case State_Announcement -> config.sound_Announcement == null ? 0 : config.sound_Announcement.length - 1;
            default -> type.max;
        };
        int data = this.train.getTrainStateData(type.id) + step;
        this.setState(type, data < min ? max : data > max ? min : data);
    }

    private void setState(TrainStateType type, int data) {
        this.send("set_state", type.id << 8 | data & 0xFF);
    }

    private void send(String action, int value) {
        PacketDistributor.sendToServer(new TrainControlPayload(this.train.getId(), action, value));
    }

    private void updateDirectionButtons() {
        int direction = this.train.getTrainStateData(TrainStateType.State_Direction.id);
        for (int i = 0; i < 3; i++) {
            if (this.directionButtons[i] != null) {
                this.directionButtons[i].active = i != direction;
            }
        }
    }

    private String stateText(TrainStateType type, byte data) {
        String key = "state." + type.stateName;
        return type == TrainStateType.State_ChunkLoader ? I18n.get(key) + data
            : I18n.get(key + "." + TrainState.getState(type.id, data).stateName);
    }

    private void addFunctionButtons() {
        TrainConfig config = this.train.getConfig();
        for (int i = 0; i < config.customButtons.length; i++) {
            int index = i;
            int x = this.leftPos + 4 + i % 3 * 57;
            int y = this.topPos + 4 + i / 3 * 24;
            List<String> options = Arrays.asList(config.customButtons[i]);
            // RTMU 独自: ["slider:名前"] は 0〜100%
            if (options.size() == 1 && options.getFirst().startsWith("slider:")) {
                this.addRenderableWidget(new CustomSlider(this.leftPos + 4, y, options.getFirst().substring(7), index));
                continue;
            }
            AbstractWidget button = this.addRenderableWidget(new DropdownButton(x, y, 54, 20,
                () -> this.customValue(index), options, name -> name, value -> this.setCustomValue(index, value), this::openList));
            String tip = i < config.customButtonTips.length ? config.customButtonTips[i] : null;
            if (tip != null && !tip.isBlank()) {
                button.setTooltip(Tooltip.create(Component.literal(tip)));
            }
        }
    }

    private int customValue(int index) {
        return this.train.getResourceState().getDataMap().getInt("Button" + index);
    }

    private void setCustomValue(int index, int value) {
        this.train.getResourceState().getDataMap().setInt("Button" + index, value, 0);
        this.send("set_custom_button", index << 8 | value & 0xFF);
    }

    private void addFormationButtons() {
        Formation formation = this.train.getFormation();
        int size = formation == null ? 0 : formation.size();
        for (int i = 0; i < size; i++) {
            FormationEntry entry = formation.get(i);
            if (entry != null && entry.train != null) {
                this.addRenderableWidget(new FormationButton(this.leftPos + 8 + i % 5 * 32, this.topPos + 25 + i / 5 * 32,
                    entry, i == 0 ? 0 : i == size - 1 ? 2 : 1));
            }
        }
    }

    @Override
    protected void containerTick() {
        if (this.train.isRemoved() || this.player.getVehicle() != this.train) {
            this.onClose();
            return;
        }
        this.updateDirectionButtons();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean overList = this.listBox != null && this.listBox.contains(mouseX, mouseY);
        super.render(g, overList ? -1 : mouseX, overList ? -1 : mouseY, partialTick);
        if (this.listBox != null) {
            this.listBox.render(g, this.font);
            return;
        }
        for (Tab tab : Tab.values()) {
            if (this.isHovering(tab.x() + 3, -TAB_H + 3, 23, 27, mouseX, mouseY)) {
                g.renderTooltip(this.font, Component.translatable(tab.label), mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        for (Tab tab : Tab.values()) {
            if (tab != this.menu.tab) {
                this.renderTab(g, tab, false);
            }
        }
        g.blit(this.menu.tab.texture, this.leftPos - 1, this.topPos - 1, 0, 0, this.imageWidth, this.imageHeight);
        this.renderTab(g, this.menu.tab, true);
        if (this.menu.tab == Tab.INVENTORY) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, this.leftPos + 26, this.topPos + 8,
                this.leftPos + 75, this.topPos + 78, 30, 0.0625F, mouseX, mouseY, this.player);
        }
    }

    /** 左右の半分を両端に合わせる */
    private void renderTab(GuiGraphics g, Tab tab, boolean selected) {
        ResourceLocation sprite = ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_"
            + (selected ? "selected_" : "unselected_") + (tab.ordinal() + 1));
        int x = this.leftPos + tab.x();
        int y = this.topPos - 28;
        g.blitSprite(sprite, 26, 32, 0, 0, x, y, 14, 32);
        g.blitSprite(sprite, 26, 32, 12, 0, x + 14, y, 14, 32);
        g.renderItem(tab.icon, x + 6, y + 9);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }

    private Tab tabAt(double mouseX, double mouseY) {
        double x = mouseX - this.leftPos;
        double y = mouseY - this.topPos;
        for (Tab tab : Tab.values()) {
            if (x >= tab.x() && x <= tab.x() + TAB_W && y >= -TAB_H && y <= 0) {
                return tab;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.listBox != null) {
            if (this.listBox.contains(mouseX, mouseY)) {
                this.listBox.click(mouseX, mouseY);
            } else {
                this.closeList();
            }
            return true;
        }
        if (button == 0 && this.tabAt(mouseX, mouseY) != null) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.listBox != null) {
            this.listBox.release();
            return true;
        }
        Tab tab = button == 0 ? this.tabAt(mouseX, mouseY) : null;
        if (tab != null && !this.isDragging()) {
            this.menu.tab = tab;
            this.rebuild();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.listBox != null) {
            this.listBox.drag(dragY);
            return true;
        }
        // スライダーは自分で渡す
        if (this.getFocused() != null && this.isDragging() && button == 0
                && this.getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0.0D) {
            return false;
        }
        if (this.listBox != null) {
            this.listBox.scroll(Math.signum(scrollY));
            return true;
        }
        int step = scrollY > 0.0D ? -1 : 1;
        for (GuiEventListener child : this.children()) {
            if (child.isMouseOver(mouseX, mouseY)) {
                if (child instanceof DropdownButton dropdown) {
                    dropdown.cycle(step);
                    return true;
                } else if (child instanceof StateButton state) {
                    this.stepState(state.type, step);
                    state.playDownSound(this.minecraft.getSoundManager());
                    return true;
                }
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        // F: 値を編成全体へ
        if (key == GLFW.GLFW_KEY_F && this.menu.tab == Tab.FUNCTION && this.listBox == null) {
            int index = 0;
            for (GuiEventListener child : this.children()) {
                if (child instanceof DropdownButton || child instanceof CustomSlider) {
                    if (child instanceof AbstractWidget widget && widget.isHovered()) {
                        this.send("set_custom_button_formation", index << 8 | this.customValue(index) & 0xFF);
                        widget.playDownSound(this.minecraft.getSoundManager());
                        return true;
                    }
                    index++;
                }
            }
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    private static class LabelButton extends Button {
        private final Supplier<String> label;

        LabelButton(int x, int y, int width, Supplier<String> label, OnPress onPress) {
            super(x, y, width, 20, Component.empty(), onPress, DEFAULT_NARRATION);
            this.label = label;
        }

        @Override
        public Component getMessage() {
            return this.label == null ? Component.empty() : Component.literal(this.label.get());
        }
    }

    private final class StateButton extends LabelButton {
        private final TrainStateType type;

        StateButton(int x, int y, int width, TrainStateType type) {
            super(x, y, width, () -> RtmTrainControlScreen.this.stateText(type, RtmTrainControlScreen.this.train.getTrainStateData(type.id)),
                b -> RtmTrainControlScreen.this.stepState(type, 1));
            this.type = type;
        }
    }

    private final class CustomSlider extends AbstractSliderButton {
        private final String label;
        private final int index;

        CustomSlider(int x, int y, String label, int index) {
            super(x, y, 168, 20, Component.empty(), 0.0D);
            this.label = label;
            this.index = index;
            int value = RtmTrainControlScreen.this.customValue(index);
            this.value = value <= 0 ? 1.0D : Math.min(100, value) / 100.0D;
            this.updateMessage();
        }

        private int percent() {
            return (int) Math.round(this.value * 100.0D);
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(this.label + " " + this.percent() + "%"));
        }

        @Override
        protected void applyValue() {
            // 0 は未設定と同じなので使わない
            RtmTrainControlScreen.this.setCustomValue(this.index, Math.max(1, this.percent()));
        }
    }

    private final class FormationButton extends Button {
        private final FormationEntry entry;
        private final int v;

        FormationButton(int x, int y, FormationEntry entry, int v) {
            super(x, y, 32, 16, Component.literal(String.valueOf(entry.entryId + 1)), b -> {
            }, DEFAULT_NARRATION);
            this.entry = entry;
            this.v = v;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int u = this.entry.train.isControlCar() ? 1 : 0;
            g.blit(Tab.FORMATION.texture, this.getX(), this.getY(), 192 + u * 32, this.v * 16, this.width, this.height);
            // 自分の位置
            if (this.entry.train == RtmTrainControlScreen.this.player.getVehicle()) {
                g.blit(Tab.FORMATION.texture, this.getX() + 12, this.getY() - 16, 180, 0, 10, 16);
            }
            // 黒い文字に影は付けない
            Font font = RtmTrainControlScreen.this.font;
            g.drawString(font, this.getMessage(), this.getX() + (this.width - font.width(this.getMessage())) / 2, this.getY() + 2, 0xFF000000, false);
        }
    }

    private final class DoorButton extends Button {
        private final boolean left;

        DoorButton(int x, int y, boolean left) {
            super(x, y, 64, 80, Component.empty(),
                b -> RtmTrainControlScreen.this.send(left ? "toggle_door_left" : "toggle_door_right", 0), DEFAULT_NARRATION);
            this.left = left;
        }

        @Override
        public void playDownSound(SoundManager manager) {
            jp.ngt.rtm.RTMCore.proxy.playSound(RtmTrainControlScreen.this.player, "rtm:train.lever", 1.0F, 1.0F);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            EntityTrainBase train = RtmTrainControlScreen.this.train;
            int bit = this.left == ((train.getCabDirection() & 1) == 0) ? 1 : 2;
            boolean opened = (train.getTrainStateData(TrainStateType.State_Door.id) & bit) != 0;
            ResourceLocation texture = Tab.INVENTORY.texture;
            g.blit(texture, this.getX() + 25, this.getY() + (opened ? -10 : -4), 242, 80, 14, 100);
            g.blit(texture, this.getX(), this.getY(), 192, 0, 64, 80);
            g.blit(texture, this.getX() + 44, this.getY() + 48, 224, opened ? 80 : 88, 8, 8);
        }
    }

    /** 枠はプレイヤーの持ち物そのもの */
    public static final class PanelMenu extends AbstractContainerMenu {
        private final AbstractContainerMenu inventory;
        private Tab tab = Tab.INVENTORY;

        PanelMenu(Player player) {
            super(null, player.inventoryMenu.containerId);
            this.inventory = player.inventoryMenu;
            for (Slot slot : this.inventory.slots) {
                this.addSlot(new PanelSlot(slot));
            }
        }

        @Override
        public ItemStack getCarried() {
            return this.inventory.getCarried();
        }

        @Override
        public void setCarried(ItemStack stack) {
            this.inventory.setCarried(stack);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return this.inventory.quickMoveStack(player, index);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void removed(Player player) {
            this.inventory.removed(player);
        }

        private final class PanelSlot extends Slot {
            private final Slot target;

            PanelSlot(Slot target) {
                super(target.container, target.getContainerSlot(), x(target), y(target));
                this.target = target;
            }

            /** クラフト欄だけ 1.7.10 の位置 */
            private static int x(Slot slot) {
                return slot.index == 0 ? 144 : slot.index <= 4 ? 88 + (slot.index - 1) % 2 * 18 : slot.x;
            }

            private static int y(Slot slot) {
                return slot.index == 0 ? 36 : slot.index <= 4 ? 26 + (slot.index - 1) / 2 * 18 : slot.y;
            }

            /** 他のタブではホットバーだけ */
            @Override
            public boolean isActive() {
                return this.index >= 36 && this.index < 45 || PanelMenu.this.tab == Tab.INVENTORY && this.index < 36;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return this.target.mayPlace(stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return this.target.mayPickup(player);
            }

            @Override
            public int getMaxStackSize() {
                return this.target.getMaxStackSize();
            }

            @Override
            public com.mojang.datafixers.util.Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return this.target.getNoItemIcon();
            }
        }
    }
}
