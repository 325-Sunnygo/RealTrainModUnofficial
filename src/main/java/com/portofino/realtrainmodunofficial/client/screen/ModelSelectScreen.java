package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.mojang.blaze3d.systems.RenderSystem;
import com.portofino.realtrainmodunofficial.client.PackButtonTextureCache;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** 本家 RTM (KaizPatchX GuiSelectModel) と同じ挙動のモデル選択画面。 */
@OnlyIn(Dist.CLIENT)
public class ModelSelectScreen extends RtmScreen {
    /** 選択結果。旧呼び出し互換のため (modelId, dataMapValue) のコンストラクタも… */
    public record SelectionResult(String modelId, String dataMapValue, String customName, int color,boolean autoSplit) {
        public SelectionResult(String modelId,String dataMapValue,String customName,int color) {this(modelId,dataMapValue,customName,color,true);}
        public SelectionResult(String modelId, String dataMapValue) {
            this(modelId, dataMapValue, "", 0xFFFFFF);
        }
    }

    /** 一覧の 1 項目。definition はプレビューに使うモデル定義。 */
    public record ModelInfo(String id, String displayName, String buttonTexture, String tags, Object definition) {
        public static ModelInfo of(VehicleDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(com.portofino.realtrainmodunofficial.rail.RailDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(com.portofino.realtrainmodunofficial.cargo.CargoDefinition d) {
            return new ModelInfo(d.getId(), d.getDisplayName(), d.getButtonTexture(), d.getTags(), d);
        }

        public static ModelInfo of(com.portofino.realtrainmodunofficial.npc.NpcDefinition d) {
            return new ModelInfo(d.getId(), d.getId(), d.getButtonTexture(), d.getTags(), d);
        }
    }

    // 本家 GuiSelectModel / GuiButtonSelectModel の数値そのまま。
    /** 本家 GuiButtonSelectModel: ボタンは 160×32。 */
    private static final int BTN_W = 160;
    private static final int BTN_H = 32;
    /** 本家 resetModelList: ボタン x=10。 */
    private static final int LIST_LEFT = 10;
    /** 本家 drawScrollBar: つまみは 16×16 (右端 16px がクリック域)。 */
    private static final int SCROLLBAR_W = 16;
    private static final int FIELD_H = 20;
    /** 本家 ButtonBlue (rtm:textures/gui/button_blue.png)。 */
    private static final net.minecraft.resources.ResourceLocation BUTTON_BLUE =
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/button_blue.png");

    private final List<ModelInfo> allModels;
    private final Consumer<SelectionResult> onSelected;
    private final String initialSelectedId;
    private final String initialDataMapValue;
    private final String initialName;
    private final int initialColor;

    /** 検索で絞り込んだ後の表示対象 (フラット)。 */
    private List<ModelInfo> filtered = new ArrayList<>();
    /** 縦中央に来る項目の index。 */
    private int currentScroll = 0;
    private String selectedId = null;

    private EditBox searchField;
    private EditBox nameField;
    private EditBox colorField;
    private EditBox dataMapField;
    private String lastSearch = "";

    private Boolean railAutoSplit;
    public ModelSelectScreen withRailOptions(boolean enabled) {railAutoSplit=enabled;return this;}
    private boolean draggingScrollbar = false;
    private final ModelPreview preview = new ModelPreview();

    /** 選択画面を開いている間は F1 相当で HUD を隠す。閉じたら戻す退避値。 */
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

    private static String safe(String v) { return v == null ? "" : v; }

    // ---- レイアウト ----
    /** 本家: スクロールバーのクリック域は右端 16px (width-16 〜 width)。 */
    private int scrollbarX() { return width - SCROLLBAR_W; }
    /** 本家 resetModelList: i0 = height/2 - 16 (=BTN_H/2)。 */
    private int centerY() { return height / 2 - BTN_H / 2; }

    @Override
    protected void init() {
        // 選択画面を開いている間は HUD (ホットバー/手/照準など) を全て隠す (F1相当)。
        this.prevHideGui = minecraft != null && minecraft.options.hideGui;
        if (minecraft != null) minecraft.options.hideGui = true;

        // 本家 initGui の座標そのまま: nameField (width-205, 5, 120x…
        nameField = addBox(width - 205, 5, 120, "Custom Name", initialName);
        searchField = addBox(width - 80, 5, 60, "Search", "");
        dataMapField = addBox(width - 205, 30, 100, "DataMap", initialDataMapValue);
        colorField = addBox(width - 80, 30, 40, "Color", String.format("0x%06X", initialColor & 0xFFFFFF));

        if(railAutoSplit!=null)addRenderableWidget(net.minecraft.client.gui.components.Checkbox.builder(Component.literal("Disable Auto Split"),font)
            .pos(width-205,55).selected(!railAutoSplit).onValueChange((box,disabled)->railAutoSplit=!disabled).build());
        // 再オープン時は現在のモデルを選択済みに (これは正しい既定選択)。
        this.selectedId = initialSelectedId;
        rebuildFiltered();
    }

    private EditBox addBox(int x, int y, int w, String hint, String value) {
        EditBox box = new EditBox(font, x, y, w, FIELD_H, Component.literal(hint));
        box.setMaxLength(96);
        box.setValue(value == null ? "" : value);
        box.setHint(Component.literal(hint));
        addRenderableWidget(box);
        return box;
    }

    /** 検索でフィルタし、選択中を中央スクロール位置へ合わせる。 */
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
        // 表示位置だけ選択中に合わせる。選択(selectedId)はここでは変えない (スクロール/検索で…
        int idx = indexOf(selectedId);
        currentScroll = idx >= 0 ? idx : 0;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
        // ここには黒を描かない。 もう一度呼ぶため、ここに黒を置くと「ボタンを描いた後」にもう一枚黒が重なり…
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        // 本家 drawDefaultBackground と同じ暗いグラデーションを一番下に一度だけ敷く。
        g.fillGradient(0, 0, width, height, 0xC0101010, 0xD0101010);

        // 見えている項目だけを描く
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

        // 本家 drawColorPalet: (width-40,30)-(width-20,50) に選…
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

    /** 本家 renderSelectButton: ボタン画像の左上 160×32 (256 基準) と、選択・カーソルの青い重ね。 */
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

    /** 本家 drawScrollBar: 白い 2px の軌道 (width-9〜width-7, 8〜… */
    private void drawScrollbar(GuiGraphics g) {
        if (filtered.isEmpty()) {
            return;
        }
        g.fill(width - 9, 8, width - 7, height - 8, 0xFFFFFFFF);
        int thumbY;
        if (draggingScrollbar) {
            // 本家: クリック中はマウス位置そのまま (8〜height-8 に丸めて -8)
            double my = lastDragY;
            thumbY = (int) (my < 8 ? 8 : (my >= height - 8 ? height - 8 : my)) - 8;
        } else if (filtered.size() > 1) {
            thumbY = currentScroll * (height - 16) / (filtered.size() - 1);
        } else {
            thumbY = 0;
        }
        // 本家: button_blue の右端 16×16 (UV 0.9375〜1.0, 0〜0.062…
        g.blit(BUTTON_BLUE, width - 16, thumbY, 16, 16, 480.0F, 0.0F, 32, 32, 512, 512);
    }

    /** ドラッグ中のつまみ描画用に最後のマウス Y を覚える。 */
    private double lastDragY;

    // ---- 入力 ----
    private int itemIndexAt(double mx, double my) {
        if (mx < LIST_LEFT || mx >= LIST_LEFT + BTN_W) return -1;
        int index = currentScroll + Mth.floor((my - centerY()) / BTN_H);
        return index >= 0 && index < filtered.size() ? index : -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            // 本家 drawScreen: クリック域は「右端 16px」全高
            if (mx >= scrollbarX() && mx < width) {
                draggingScrollbar = true;
                lastDragY = my;
                scrollTo(scrollbarValue(my));
                return true;
            }
            int idx = itemIndexAt(mx, my);
            if (idx >= 0) {
                // 本家: 押した項目でそのまま決定する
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

    /** 本家: i1 = floor(mouseY * (size+1) / (height-16))。 */
    private int scrollbarValue(double my) {
        double y = my < 8 ? 8 : (my >= height ? height : my);
        return (int) Math.floor(y * (filtered.size() + 1) / (double) Math.max(1, height - 16));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        // 一覧側 (入力群より左) はホイールでスクロール。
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

    /** 表示位置(currentScroll)だけ動かす。 */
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

    /** 決定/キャンセルの後に戻る画面。null なら従来どおりプレイ画面へ戻る。 */
    private java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> returnScreen;

    /** 決定/キャンセルの後にこの画面へ戻る (編成の編集画面などから使う)。 */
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
        onSelected.accept(new SelectionResult(
            selectedId,
            dataMapField == null ? "" : dataMapField.getValue(),
            nameField == null ? "" : nameField.getValue(),
            color,railAutoSplit==null || railAutoSplit));
        onClose();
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
        // 画面を閉じたら HUD 表示 / ミニマップを元に戻す。
        if (minecraft != null) minecraft.options.hideGui = prevHideGui;
        super.removed();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
