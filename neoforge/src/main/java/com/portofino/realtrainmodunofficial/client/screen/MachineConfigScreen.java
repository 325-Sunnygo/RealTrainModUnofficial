package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.screen.widget.DropdownButton;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition.CustomForm;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition.DefaultValue;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition.FormField;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.network.SetBlockDataMapPayload;
import com.portofino.realtrainmodunofficial.network.SetEntityDataMapPayload;
import jp.ngt.rtm.entity.EntityInstalledObject;
import jp.ngt.rtm.modelpack.state.DataMap;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** customForm の入力 (本家 GuiDataForm) */
public class MachineConfigScreen extends RtmScreen {
    private static final int PADDING = 8;
    private static final int LIST_TOP = 24;
    private static final int FOOTER = 34;
    private static final int ROW_HEIGHT = 40;
    private static final int LABEL_HEIGHT = 11;
    private static final int MARGIN = 4;
    private static final int ITEM_HEIGHT = 22;
    private static final int TEXT_COLOR = 0x303030;
    private static final int MUTED_COLOR = 0x666666;

    private final CustomForm form;
    private final Consumer<Map<String, String>> sender;
    private final String formTitle;
    private final List<Entry> entries = new ArrayList<>();
    /** はみ出しは切り取る */
    private final List<AbstractWidget> controls = new ArrayList<>();
    private int left;
    private int top;
    private int xSize;
    private int ySize;
    private int scroll;
    private int contentHeight;
    private String error;
    private DropdownButton.ListBox listBox;

    /** 1 項目。リストなら値は複数 */
    private static final class Entry {
        final FormField field;
        final DefaultValue definition;
        final boolean isList;
        final String type;
        final List<String> values;

        Entry(FormField field, DefaultValue definition, String current) {
            this.field = field;
            this.definition = definition;
            this.isList = definition != null && "List".equalsIgnoreCase(definition.type());
            this.type = definition == null ? "Text" : this.isList ? definition.elementType() : definition.type();
            if (this.isList) {
                List<String> initial = current == null ? definition.values()
                    : fromJson(current);
                this.values = new ArrayList<>(initial);
            } else {
                String initial = current != null || definition == null ? current : definition.value();
                this.values = new ArrayList<>(List.of(initial == null ? "" : initial));
            }
        }

        private static List<String> fromJson(String text) {
            List<String> values = new ArrayList<>();
            com.google.gson.JsonParser.parseString(text).getAsJsonArray().forEach(value -> values.add(value.getAsString()));
            return values;
        }

        static String toJson(List<String> values) {
            com.google.gson.JsonArray array = new com.google.gson.JsonArray();
            values.forEach(array::add);
            return array.toString();
        }

        boolean is(String name) {
            return name.equalsIgnoreCase(this.type);
        }

        String label() {
            String label = this.field.label() == null || this.field.label().isEmpty() ? this.field.key() : this.field.label();
            String axes = this.is("Vec") ? " (X / Y / Z)" : "";
            return label + axes + (this.isList ? " (" + this.values.size() + ")" : "");
        }

        String newElement() {
            return !this.definition.suggestions().isEmpty() ? this.definition.suggestions().getFirst()
                : this.is("Vec") ? "0 0 0" : this.is("Boolean") ? "false" : this.is("Int") || this.is("Double") ? "0"
                : this.is("Hex") ? "0x0" : "";
        }

        /** おかしければ理由を返す */
        String validate() {
            if (this.definition == null) {
                return null;
            }
            for (String value : this.values) {
                try {
                    double[] numbers = this.is("Int") ? new double[]{Integer.parseInt(value.trim())}
                        : this.is("Hex") ? new double[]{Integer.decode(value.trim())}
                        : this.is("Double") ? new double[]{Double.parseDouble(value.trim())} : new double[0];
                    double[] range = this.definition.minmax();
                    for (double number : numbers) {
                        if (range.length >= 2 && (number < range[0] || number > range[1])) {
                            return "Value is out of range: " + this.field.key();
                        }
                    }
                    if (this.is("Vec")) {
                        String[] parts = value.trim().split("\\s+");
                        if (parts.length != 3) {
                            return "Invalid value: " + this.field.key();
                        }
                        for (String part : parts) {
                            Double.parseDouble(part);
                        }
                    }
                } catch (NumberFormatException e) {
                    return "Invalid value: " + this.field.key();
                }
                List<String> pattern = this.definition.pattern();
                if (this.is("String") && pattern.size() >= 3 && !(value.startsWith(pattern.get(0))
                        && value.contains(pattern.get(1)) && value.endsWith(pattern.get(2)))) {
                    return "String value does not match the configured pattern: " + this.field.key();
                }
            }
            return null;
        }
    }

    public MachineConfigScreen(InstalledObjectBlockEntity tile) {
        this(tile.getDefinition(), tile.getResourceState().getDataMap(),
            values -> PacketDistributor.sendToServer(new SetBlockDataMapPayload(tile.getBlockPos(), values)));
    }

    public MachineConfigScreen(EntityInstalledObject entity) {
        this(InstalledObjectRegistry.getById(entity.getModelId()), entity.getResourceState().getDataMap(),
            values -> PacketDistributor.sendToServer(new SetEntityDataMapPayload(entity.getId(), values)));
    }

    private MachineConfigScreen(InstalledObjectDefinition definition, DataMap values, Consumer<Map<String, String>> sender) {
        this(definition.getCustomForm(), definition.getDisplayName(), definition.getDefaultValues(), values, sender);
    }

    protected MachineConfigScreen(CustomForm form, String name, List<DefaultValue> definitions, DataMap values,
                                  Consumer<Map<String, String>> sender) {
        super(Component.empty());
        this.form = form;
        this.sender = sender;
        String title = form.title();
        this.formTitle = title == null || title.isEmpty() ? name : title;
        for (FormField field : form.fields()) {
            DefaultValue value = definitions.stream()
                .filter(candidate -> candidate.key().equals(field.key())).findFirst().orElse(null);
            this.entries.add(new Entry(field, value, values.getValueText(field.key())));
        }
    }

    private int cellWidth() {
        return (this.xSize - PADDING * 2) / this.form.columns();
    }

    private int controlWidth(FormField field) {
        return Math.max(20, this.cellWidth() * field.columnSpan() - MARGIN * 2);
    }

    private int viewHeight() {
        return Math.max(1, this.ySize - FOOTER - LIST_TOP);
    }

    private int maxScroll() {
        return Math.max(0, this.contentHeight - this.viewHeight());
    }

    private List<FormattedCharSequence> lines(FormField field) {
        return this.font.split(Component.literal(field.text()), this.controlWidth(field));
    }

    private int measure(Entry entry) {
        if (entry.field.isText()) {
            return Math.max(20, MARGIN * 2 + this.lines(entry.field).size() * 10);
        }
        return entry.isList ? Math.max(ROW_HEIGHT, LABEL_HEIGHT + Math.max(1, entry.values.size()) * ITEM_HEIGHT + MARGIN)
            : ROW_HEIGHT;
    }

    /** 各行の上端。最後は全体の高さ */
    private int[] rowOffsets() {
        int rows = this.entries.stream().mapToInt(e -> e.field.row() + e.field.rowSpan()).max().orElse(0);
        int[] heights = new int[rows];
        for (Entry entry : this.entries) {
            if (entry.field.rowSpan() == 1) {
                heights[entry.field.row()] = Math.max(heights[entry.field.row()], this.measure(entry));
            }
        }
        for (int i = 0; i < rows; i++) {
            heights[i] = heights[i] == 0 ? ROW_HEIGHT : heights[i];
        }
        for (Entry entry : this.entries) {
            int span = entry.field.rowSpan();
            if (span > 1) {
                int missing = this.measure(entry);
                for (int i = 0; i < span; i++) {
                    missing -= heights[entry.field.row() + i];
                }
                for (int i = 0; i < span && missing > 0; i++) {
                    heights[entry.field.row() + i] += missing / span + (i < missing % span ? 1 : 0);
                }
            }
        }
        int[] offsets = new int[rows + 1];
        for (int i = 0; i < rows; i++) {
            offsets[i + 1] = offsets[i] + heights[i];
        }
        return offsets;
    }

    @Override
    protected void init() {
        this.xSize = Math.min(this.width - 20, Math.max(220, PADDING * 2 + this.form.columns() * 130));
        this.ySize = Math.min(this.height - 20, 240);
        this.left = (this.width - this.xSize) / 2;
        this.top = (this.height - this.ySize) / 2;
        this.rebuild();
    }

    private void rebuild() {
        this.clearWidgets();
        this.controls.clear();
        this.listBox = null;
        int half = (this.xSize - PADDING * 3) / 2;
        int footer = this.top + this.ySize - 25;
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.apply())
            .bounds(this.left + PADDING, footer, half, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(this.left + PADDING * 2 + half, footer, half, 20).build());

        int[] rows = this.rowOffsets();
        this.contentHeight = rows[rows.length - 1];
        this.scroll = Mth.clamp(this.scroll, 0, this.maxScroll());
        for (Entry entry : this.entries) {
            if (entry.field.isText()) {
                continue;
            }
            int x = this.left + PADDING + entry.field.column() * this.cellWidth() + MARGIN;
            int y = this.top + LIST_TOP + rows[entry.field.row()] - this.scroll + LABEL_HEIGHT;
            int controlWidth = this.controlWidth(entry.field);
            if (!entry.isList) {
                this.addValue(entry, 0, x, y, controlWidth);
                continue;
            }
            int elementWidth = Math.max(1, controlWidth - 18 - 20 * 2 - 3 * 2);
            boolean canAdd = entry.values.size() < entry.definition.maxItems();
            for (int i = 0; i < entry.values.size(); i++) {
                int index = i;
                int rowY = y + i * ITEM_HEIGHT;
                this.addValue(entry, i, x + 18, rowY, elementWidth);
                Button remove = this.control(Button.builder(Component.literal("-"), b -> {
                    entry.values.remove(index);
                    this.rebuild();
                }).bounds(x + 18 + elementWidth + 3, rowY, 20, 20).build());
                remove.active = entry.values.size() > entry.definition.minItems();
                this.addButton(entry, index + 1, x + 18 + elementWidth + 26, rowY, canAdd);
            }
            if (entry.values.isEmpty()) {
                this.addButton(entry, 0, x + controlWidth - 20, y, canAdd);
            }
        }
    }

    private void addButton(Entry entry, int index, int x, int y, boolean active) {
        Button add = this.control(Button.builder(Component.literal("+"), b -> {
            entry.values.add(index, entry.newElement());
            this.scroll += ITEM_HEIGHT;
            this.rebuild();
        }).bounds(x, y, 20, 20).build());
        add.active = active;
    }

    private void addValue(Entry entry, int index, int x, int y, int width) {
        if (entry.is("Boolean")) {
            this.control(Button.builder(Component.literal(entry.values.get(index)), b -> {
                entry.values.set(index, String.valueOf(!Boolean.parseBoolean(entry.values.get(index))));
                b.setMessage(Component.literal(entry.values.get(index)));
            }).bounds(x, y, width, 20).build());
        } else if (entry.definition != null && !entry.definition.suggestions().isEmpty() && !entry.is("Vec")) {
            List<String> suggestions = entry.definition.suggestions();
            this.control(new DropdownButton(x, y, width, 20, () -> suggestions.indexOf(entry.values.get(index)), suggestions,
                value -> value, i -> entry.values.set(index, suggestions.get(i)),
                button -> this.listBox = new DropdownButton.ListBox(button, this.height)));
        } else if (entry.is("Vec")) {
            this.addVector(entry, index, x, y, width);
        } else {
            this.textField(x, y, width, entry.values.get(index), text -> entry.values.set(index, text));
        }
    }

    /** 3 つの欄と貼り付けボタン */
    private void addVector(Entry entry, int index, int x, int y, int width) {
        String[] parts = Arrays.copyOf(entry.values.get(index).trim().split("\\s+"), 3);
        EditBox[] fields = new EditBox[3];
        int fieldWidth = (width - 18 - 3 * 3) / 3;
        for (int i = 0; i < 3; i++) {
            fields[i] = this.textField(x + i * (fieldWidth + 3), y, fieldWidth, parts[i] == null || parts[i].isEmpty() ? "0" : parts[i],
                text -> {
                    if (fields[2] != null) {
                        entry.values.set(index, String.join(" ", fields[0].getValue().trim(), fields[1].getValue().trim(),
                            fields[2].getValue().trim()));
                    }
                });
        }
        this.control(Button.builder(Component.literal("v"), b -> {
            String[] pasted = this.minecraft.keyboardHandler.getClipboard().trim().split("\\s+");
            if (pasted.length == 3) {
                for (int i = 0; i < 3; i++) {
                    fields[i].setValue(pasted[i]);
                }
            }
        }).bounds(x + width - 18, y, 18, 18).build());
    }

    private EditBox textField(int x, int y, int width, String value, Consumer<String> responder) {
        EditBox field = new EditBox(this.font, x, y, Math.max(1, width), 18, Component.empty());
        field.setMaxLength(1024);
        field.setValue(value);
        field.setResponder(text -> {
            this.error = null;
            responder.accept(text);
        });
        return this.control(field);
    }

    private <T extends AbstractWidget> T control(T widget) {
        this.controls.add(widget);
        return this.addWidget(widget);
    }

    private void apply() {
        Map<String, String> values = new LinkedHashMap<>();
        for (Entry entry : this.entries) {
            if (entry.field.isText()) {
                continue;
            }
            this.error = entry.validate();
            if (this.error != null) {
                return;
            }
            values.put(entry.field.key(), entry.isList ? Entry.toJson(entry.values) : entry.values.getFirst());
        }
        this.sender.accept(values);
        this.onClose();
    }

    private boolean inView(double x, double y) {
        return x >= this.left + PADDING && x < this.left + this.xSize - PADDING
            && y >= this.top + LIST_TOP && y < this.top + this.ySize - FOOTER;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.listBox != null) {
            if (this.listBox.contains(mouseX, mouseY)) {
                this.listBox.click(mouseX, mouseY);
            } else {
                this.listBox.close();
                this.listBox = null;
            }
            return true;
        }
        // 見えない部品は押せない
        boolean footer = mouseY >= this.top + this.ySize - FOOTER;
        if (!footer && !this.inView(mouseX, mouseY)) {
            this.setFocused(null);
            return true;
        }
        if (footer) {
            for (AbstractWidget widget : this.controls) {
                widget.visible = false;
            }
        }
        try {
            boolean handled = super.mouseClicked(mouseX, mouseY, button);
            if (!handled) {
                this.setFocused(null);
            }
            return handled;
        } finally {
            for (AbstractWidget widget : this.controls) {
                widget.visible = true;
            }
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.listBox != null) {
            this.listBox.release();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.listBox != null) {
            this.listBox.drag(dragY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.listBox != null) {
            this.listBox.scroll(Math.signum(scrollY));
        } else if (this.maxScroll() > 0) {
            this.scroll -= (int) Math.signum(scrollY) * 20;
            this.rebuild();
        }
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        int right = this.left + this.xSize;
        int bottom = this.top + this.ySize;
        g.fill(this.left, this.top, right, bottom, 0xFFD0D0D0);
        g.fill(this.left + PADDING - 1, this.top + LIST_TOP - 1, right - PADDING + 1, bottom - FOOTER + 1, 0xFF555555);
        g.fill(this.left + PADDING, this.top + LIST_TOP, right - PADDING, bottom - FOOTER, 0xFFF2F2F2);
        if (this.maxScroll() > 0) {
            int view = this.viewHeight();
            int bar = Math.max(12, view * view / this.contentHeight);
            int barTop = this.top + LIST_TOP + (view - bar) * this.scroll / this.maxScroll();
            g.fill(right - PADDING - 3, this.top + LIST_TOP, right - PADDING, this.top + LIST_TOP + view, 0xFFB8B8B8);
            g.fill(right - PADDING - 3, barTop, right - PADDING, barTop + bar, 0xFF666666);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawString(this.font, this.formTitle, this.left + PADDING, this.top + 8, TEXT_COLOR, false);
        int right = this.left + this.xSize - PADDING;
        g.enableScissor(this.left + PADDING, this.top + LIST_TOP, right, this.top + this.ySize - FOOTER);
        if (this.entries.isEmpty()) {
            g.drawString(this.font, "No configurable fields", this.left + PADDING + 4, this.top + LIST_TOP + 6, MUTED_COLOR, false);
        }
        int[] rows = this.rowOffsets();
        for (Entry entry : this.entries) {
            int x = this.left + PADDING + entry.field.column() * this.cellWidth() + MARGIN;
            int y = this.top + LIST_TOP + rows[entry.field.row()] - this.scroll;
            if (entry.field.isText()) {
                for (FormattedCharSequence line : this.lines(entry.field)) {
                    g.drawString(this.font, line, x, y + MARGIN, TEXT_COLOR, false);
                    y += 10;
                }
                continue;
            }
            g.drawString(this.font, this.font.plainSubstrByWidth(entry.label(), this.controlWidth(entry.field)), x, y, TEXT_COLOR, false);
            for (int i = 0; entry.isList && i < entry.values.size(); i++) {
                g.drawString(this.font, i + ".", x, y + LABEL_HEIGHT + i * ITEM_HEIGHT + 5, MUTED_COLOR, false);
            }
        }
        boolean hover = this.listBox == null && this.inView(mouseX, mouseY);
        for (AbstractWidget widget : this.controls) {
            widget.render(g, hover ? mouseX : -1, hover ? mouseY : -1, partialTick);
        }
        g.disableScissor();
        if (this.error != null) {
            g.drawString(this.font, this.font.plainSubstrByWidth(this.error, this.xSize - PADDING * 2),
                this.left + PADDING, this.top + this.ySize - FOOTER + 2, 0xAA2020, false);
        }
        if (this.listBox != null) {
            this.listBox.render(g, this.font);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
