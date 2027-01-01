package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.mojang.blaze3d.systems.RenderSystem;
import com.portofino.realtrainmodunofficial.client.PackButtonTextureCache;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import com.portofino.realtrainmodunofficial.client.render.ModelSetGui;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import jp.ngt.rtm.gui.DataMapEditor;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.modelpack.IModelSelectorWithType;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.cfg.IConfigWithType;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.state.ResourceState;
import jp.ngt.rtm.network.PacketSelectModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** モデルの選択 (本家 GuiSelectModel) */
@OnlyIn(Dist.CLIENT)
public class ModelSelectScreen extends RtmScreen {
    public record SelectionResult(String modelId, String dataMapValue, String customName, int color,boolean autoSplit) {
        public SelectionResult(String modelId,String dataMapValue,String customName,int color) {this(modelId,dataMapValue,customName,color,true);}
        public SelectionResult(String modelId, String dataMapValue) {
            this(modelId, dataMapValue, "", 0xFFFFFF);
        }
    }

    /** 一覧の 1 項目 */
    public record ModelInfo(String id, String displayName, String buttonTexture, String tags, Object definition) {
        public static ModelInfo of(VehicleDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(RailDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(InstalledObjectDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(CargoDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(NpcDefinition d) {
            return new ModelInfo(d.getId(), d.getId(), d.getButtonTexture(), d.getTags(), d);
        }
    }

    /** ボタンは 160x32 */
    private static final int BTN_W = 160;
    private static final int BTN_H = 32;
    private static final int LIST_LEFT = 10;
    /** つまみは 16x16 */
    private static final int SCROLLBAR_W = 16;
    private static final int FIELD_H = 20;
    public static final jp.ngt.mccompat.ResourceLocation ButtonBlue = new jp.ngt.mccompat.ResourceLocation("rtm", "textures/gui/button_blue.png");
    private static final net.minecraft.resources.ResourceLocation BUTTON_BLUE = ButtonBlue.toReal();

    private final List<ModelInfo> allModels;
    private final Consumer<SelectionResult> onSelected;
    private final String initialSelectedId;
    private final String initialDataMapValue;
    private final String initialName;
    private final int initialColor;

    /** 検索で絞った一覧 */
    private List<ModelInfo> filtered = new ArrayList<>();
    /** 中央に来る項目 */
    private int currentScroll = 0;
    private String selectedId = null;

    private EditBox searchField;
    private EditBox nameField;
    private EditBox colorField;
    private EditBox dataMapField;
    private String lastSearch = "";

    /** 本家の書き方で開いた時の相手 */
    public IModelSelector selector;

    private Boolean railAutoSplit;
    public ModelSelectScreen withRailOptions(boolean enabled) {railAutoSplit=enabled;return this;}
    private boolean draggingScrollbar = false;
    private final ModelPreview preview = new ModelPreview();

    /** 開く前の HUD 表示 */
    private boolean prevHideGui;

    public ModelSelectScreen(Component title, List<ModelInfo> models, Consumer<SelectionResult> onSelected) {
        this(title, models, onSelected, null, "", "", 0xFFFFFF);
    }

    public ModelSelectScreen(Component title, List<ModelInfo> models, Consumer<SelectionResult> onSelected,
                             String initialSelectedId, String initialDataMapValue) {
        this(title, models, onSelected, initialSelectedId, initialDataMapValue, "", 0xFFFFFF);
    }

    public ModelSelectScreen(Component title, List<ModelInfo> models, Consumer<SelectionResult> onSelected,
                             String initialSelectedId, String initialDataMapValue,
                             String initialName, int initialColor) {
        super(title);
        this.allModels = models.stream().sorted(Comparator.comparing(i -> safe(i.displayName()))).toList();
        this.onSelected = onSelected;
        this.initialSelectedId = initialSelectedId;
        this.initialDataMapValue = initialDataMapValue == null ? "" : initialDataMapValue;
        this.initialName = initialName == null ? "" : initialName;
        this.initialColor = initialColor;
    }

    /** 本家の new GuiSelectModel */
    public ModelSelectScreen(Object world, IModelSelector selector) {
        this(Component.empty(), models(selector), null, selector.getModelName(), state(selector).getArg(), state(selector).getName(), state(selector).color);
        this.selector = selector;
        if (selector instanceof ItemRail rail) this.withRailOptions(rail.isSelectedItemAutoSplitEnabled());
    }

    private static ResourceState state(IModelSelector selector) {
        return selector.getResourceState() instanceof ResourceState state ? state : new ResourceState(selector::getModelName);
    }

    private static List<ModelInfo> models(IModelSelector selector) {
        String type = selector instanceof IModelSelectorWithType typed ? typed.getSubType()
            : selector.getModelSet() instanceof ModelSetBase<?> set ? subType(set.getConfig()) : "";
        List<ModelInfo> models = new ArrayList<>();
        ModelPackManager.INSTANCE.definitions(selector.getModelType()).forEach((name, definition) -> {
            ModelInfo info = switch (definition) {
                case VehicleDefinition d -> ModelInfo.of(d);
                case RailDefinition d -> ModelInfo.of(d);
                case InstalledObjectDefinition d -> ModelInfo.of(d);
                case CargoDefinition d -> ModelInfo.of(d);
                case NpcDefinition d -> ModelInfo.of(d);
                default -> null;
            };
            if (info != null && (type == null || type.isEmpty() || type.equals(subType(config(definition))))) {
                models.add(new ModelInfo(name, info.displayName(), info.buttonTexture(), info.tags(), definition));
            }
        });
        return models;
    }

    private static Object config(Object definition) {
        return definition instanceof InstalledObjectDefinition object ? object.getConfig()
            : definition instanceof VehicleDefinition vehicle ? vehicle.getTrainConfig() != null ? vehicle.getTrainConfig() : vehicle.getVehicleConfig() : null;
    }

    private static String subType(Object config) {
        return config instanceof IConfigWithType typed ? typed.getSubType() : "";
    }

    /** モデルだけを描く */
    public static void renderModel(Object modelSet, Object minecraft) {
        ModelSetGui.renderModel((ModelSetBase<?>) modelSet, minecraft);
    }

    /** 選択中のモデル。無ければ null */
    public ModelSetBase<?> getSelectedModelSet() {
        return this.allModels.stream().filter(model -> model.id().equals(this.selectedId)).findFirst()
            .<ModelSetBase<?>>map(model -> ModelPackManager.INSTANCE.modelSetOf(model.definition())).orElse(null);
    }

    public String getArgument() {
        return this.dataMapField.getValue();
    }

    public void setArgument(String argument) {
        this.dataMapField.setValue(argument);
    }

    private static String safe(String v) { return v == null ? "" : v; }

    /** 右端 16px */
    private int scrollbarX() { return width - SCROLLBAR_W; }
    private int centerY() { return height / 2 - BTN_H / 2; }

    @Override
    public void added() {
        super.added();
        // 開いている間は HUD を隠す
        Minecraft mc = Minecraft.getInstance();
        this.prevHideGui = mc.options.hideGui;
        mc.options.hideGui = true;
    }

    @Override
    protected void init() {
        // 開き直しても入れた値は残す
        boolean first = nameField == null;
        nameField = addBox(width - 205, 5, 120, "Custom Name", first ? initialName : nameField.getValue());
        searchField = addBox(width - 80, 5, 60, "Search", first ? "" : searchField.getValue());
        dataMapField = addBox(width - 205, 30, 100, "DataMap", first ? initialDataMapValue : dataMapField.getValue());
        colorField = addBox(width - 80, 30, 40, "Color", first ? String.format("0x%06X", initialColor & 0xFFFFFF) : colorField.getValue());
        net.minecraft.client.gui.components.Button editor = net.minecraft.client.gui.components.Button.builder(Component.empty(), b -> this.openDataMapEditor())
            .bounds(width - 105, 30, 20, 20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("DataMap"))).build();
        addRenderableWidget(editor);

        if(railAutoSplit!=null)addRenderableWidget(net.minecraft.client.gui.components.Checkbox.builder(Component.literal("Disable Auto Split"),font)
            .pos(width-205,55).selected(!railAutoSplit).onValueChange((box,disabled)->railAutoSplit=!disabled).build());
        // 今のモデルを選んでおく
        if (first) this.selectedId = initialSelectedId;
        rebuildFiltered();
    }

    private void openDataMapEditor() {
        if (this.getSelectedModelSet() != null) this.minecraft.setScreen(new DataMapEditor(this));
    }

    private EditBox addBox(int x, int y, int w, String hint, String value) {
        EditBox box = new EditBox(font, x, y, w, FIELD_H, Component.literal(hint));
        box.setMaxLength(32767);
        box.setValue(value == null ? "" : value);
        box.setHint(Component.literal(hint));
        addRenderableWidget(box);
        return box;
    }

    /** 検索で絞り、選択中を中央へ */
    private void rebuildFiltered() {
        String kw = searchField == null ? "" : searchField.getValue().toLowerCase(Locale.ROOT);
        List<ModelInfo> list = new ArrayList<>();
        for (ModelInfo m : allModels) {
            if (kw.isEmpty()
                || safe(m.displayName()).toLowerCase(Locale.ROOT).contains(kw)
                || safe(m.tags()).toLowerCase(Locale.ROOT).contains(kw)) {
                list.add(m);
            }
        }
        this.filtered = list;
        int idx = indexOf(selectedId);
        currentScroll = idx >= 0 ? idx : 0;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        // 背景は 1 度だけ暗くする
        g.fillGradient(0, 0, width, height, 0xC0101010, 0xD0101010);

        // 見える項目だけ
        int cy = centerY();
        int first = firstVisible();
        int last = Math.min(filtered.size() - 1, currentScroll + (height - cy) / BTN_H);
        ModelInfo hovered = null;
        for (int i = first; i <= last; i++) {
            ModelInfo info = filtered.get(i);
            int y = cy + BTN_H * (i - currentScroll);
            boolean over = mouseX >= LIST_LEFT && mouseX < LIST_LEFT + BTN_W && mouseY >= y && mouseY < y + BTN_H;
            if (over) {
                hovered = info;
            }
            drawItem(g, info, LIST_LEFT, y, info.id().equals(selectedId), over);
        }
        preview.render(g, hovered == null ? null : hovered.definition());

        drawScrollbar(g);

        // 選んだ色の見本
        if (colorField != null) {
            int c = parseColor(colorField.getValue(), initialColor);
            g.fill(width - 40, 30, width - 20, 50, 0xFF000000 | (c & 0xFFFFFF));
        }

        super.render(g, mouseX, mouseY, pt);

        if (filtered.isEmpty()) {
            PlainText.centered(g, font, Component.translatable("screen.realtrainmodunofficial.no_models"),
                LIST_LEFT + BTN_W / 2, cy + 12, 0xAAAAAA);
        }
    }

    private int firstVisible() {
        return Math.max(0, currentScroll - centerY() / BTN_H - 1);
    }

    private void drawItem(GuiGraphics g, ModelInfo m, int left, int top, boolean selected, boolean hovered) {
        PackButtonTextureCache.ButtonTextureInfo texture = PackButtonTextureCache.request(m.buttonTexture());
        if (texture != null) {
            g.blit(texture.location(), left, top, BTN_W, BTN_H, 0.0F, 0.0F, BTN_W, BTN_H, 256, 256);
        } else {
            g.fill(left, top, left + BTN_W, top + BTN_H, 0x60000000);
            g.drawString(font, font.plainSubstrByWidth(safe(m.displayName()), BTN_W - 8), left + 4, top + (BTN_H - 8) / 2, 0xFFFFFFFF, false);
        }
        if (selected || hovered) {
            RenderSystem.enableBlend();
            g.setColor(1.0F, 1.0F, 1.0F, 0.5F);
            g.blit(BUTTON_BLUE, left, top, BTN_W, BTN_H, 0.0F, hovered ? 0.0F : 32.0F, BTN_W, BTN_H, 256, 256);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
        }
    }

    private void drawScrollbar(GuiGraphics g) {
        if (filtered.isEmpty()) {
            return;
        }
        g.fill(width - 9, 8, width - 7, height - 8, 0xFFFFFFFF);
        int thumbY;
        if (draggingScrollbar) {
            // 8〜height-8 に丸める
            double my = lastDragY;
            thumbY = (int) (my < 8 ? 8 : (my >= height - 8 ? height - 8 : my)) - 8;
        } else if (filtered.size() > 1) {
            thumbY = currentScroll * (height - 16) / (filtered.size() - 1);
        } else {
            thumbY = 0;
        }
        // つまみ
        g.blit(BUTTON_BLUE, width - 16, thumbY, 16, 16, 480.0F, 0.0F, 32, 32, 512, 512);
    }

    /** 最後のマウス位置 */
    private double lastDragY;

    private int itemIndexAt(double mx, double my) {
        if (mx < LIST_LEFT || mx >= LIST_LEFT + BTN_W) return -1;
        int index = currentScroll + Mth.floor((my - centerY()) / BTN_H);
        return index >= 0 && index < filtered.size() ? index : -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            // 右端 16px
            if (mx >= scrollbarX() && mx < width) {
                draggingScrollbar = true;
                lastDragY = my;
                scrollTo(scrollbarValue(my));
                return true;
            }
            int idx = itemIndexAt(mx, my);
            if (idx >= 0) {
                // 押した項目で決まる
                selectedId = filtered.get(idx).id();
                playClick();
                onDone();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (draggingScrollbar && button == 0) {
            lastDragY = my;
            scrollTo(scrollbarValue(my));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0 && draggingScrollbar) { draggingScrollbar = false; return true; }
        return super.mouseReleased(mx, my, button);
    }

    private void playClick() {
        Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    /** 本家の式 */
    private int scrollbarValue(double my) {
        double y = my < 8 ? 8 : (my >= height ? height : my);
        return (int) Math.floor(y * (filtered.size() + 1) / (double) Math.max(1, height - 16));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (!filtered.isEmpty()) {
            scrollTo(currentScroll - (int) Math.signum(sy));
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (getFocused() instanceof EditBox) {
            boolean r = super.keyPressed(key, scan, mods);
            refreshSearch();
            return r;
        }
        switch (key) {
            case GLFW.GLFW_KEY_HOME -> { scrollTo(0); return true; }
            case GLFW.GLFW_KEY_END -> { scrollTo(filtered.size() - 1); return true; }
            case GLFW.GLFW_KEY_PAGE_UP -> { scrollTo(currentScroll - Math.max(1, (height - 16) / BTN_H)); return true; }
            case GLFW.GLFW_KEY_PAGE_DOWN -> { scrollTo(currentScroll + Math.max(1, (height - 16) / BTN_H)); return true; }
            case GLFW.GLFW_KEY_UP -> { scrollTo(currentScroll - 1); return true; }
            case GLFW.GLFW_KEY_DOWN -> { scrollTo(currentScroll + 1); return true; }
            default -> { }
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        boolean r = super.charTyped(c, mods);
        refreshSearch();
        return r;
    }

    private void refreshSearch() {
        if (searchField != null && !searchField.getValue().equals(lastSearch)) {
            lastSearch = searchField.getValue();
            rebuildFiltered();
        }
    }

    /** 選択は変えない */
    private void scrollTo(int idx) {
        if (filtered.isEmpty()) { currentScroll = 0; return; }
        currentScroll = Mth.clamp(idx, 0, filtered.size() - 1);
    }

    private int indexOf(String id) {
        if (id == null) return -1;
        for (int i = 0; i < filtered.size(); i++) {
            if (filtered.get(i).id().equals(id)) return i;
        }
        return -1;
    }

    /** 閉じた後に戻る画面 */
    private java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> returnScreen;

    public ModelSelectScreen withReturnScreen(
            java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> factory) {
        this.returnScreen = factory;
        return this;
    }

    @Override
    public void onClose() {
        java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> factory = this.returnScreen;
        this.returnScreen = null;
        if (factory != null && this.minecraft != null) {
            net.minecraft.client.gui.screens.Screen next = factory.get();
            if (next != null) {
                this.minecraft.setScreen(next);
                return;
            }
        }
        super.onClose();
    }

    private void onDone() {
        if (selectedId == null) {
            onClose();
            return;
        }
        int color = parseColor(colorField.getValue(), initialColor);
        if (selector != null) {
            if (selectFor(color) || this.minecraft.screen == this) onClose();
            return;
        }
        onSelected.accept(new SelectionResult(
            selectedId,
            dataMapField == null ? "" : dataMapField.getValue(),
            nameField == null ? "" : nameField.getValue(),
            color,railAutoSplit==null || railAutoSplit));
        onClose();
    }

    /** 相手の state に入れて送る */
    private boolean selectFor(int color) {
        ResourceState state = state(selector);
        state.color = color;
        state.setName(nameField.getValue());
        state.setArg(dataMapField.getValue(), true);
        if (selector instanceof ItemRail rail) rail.setSelectedItemAutoSplitEnabled(railAutoSplit);
        if (!selector.closeGui(selectedId, state)) return false;
        if (selector instanceof Entity || selector instanceof BlockEntity) {
            jp.ngt.rtm.RTMCore.NETWORK_WRAPPER.sendToServer(new PacketSelectModel(selector, selectedId));
        }
        return true;
    }

    private static int parseColor(String s, int fallback) {
        if (s == null) return fallback;
        s = s.trim();
        if (s.isEmpty()) return fallback;
        try {
            if (s.startsWith("0x") || s.startsWith("0X")) return Integer.parseInt(s.substring(2), 16) & 0xFFFFFF;
            if (s.startsWith("#")) return Integer.parseInt(s.substring(1), 16) & 0xFFFFFF;
            return Integer.parseInt(s, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void removed() {
        // HUD を元に戻す
        if (minecraft != null) minecraft.options.hideGui = prevHideGui;
        super.removed();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
