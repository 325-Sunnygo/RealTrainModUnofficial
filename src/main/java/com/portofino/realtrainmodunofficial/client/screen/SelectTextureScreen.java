package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.PackButtonTextureCache;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/** 本家 GuiSelectTexture: 看板・標識・旗の画像選択 */
public class SelectTextureScreen extends RtmScreen {
    private static final int SPACING_TEXT_Y = 64;

    private record Tile(InstalledObjectDefinition definition, String texture, int x, int y, int width, int height, int frames) {
    }

    private final List<InstalledObjectDefinition> definitions;
    private final Consumer<String> onSelect;
    private final int cell;
    private final List<Tile> tiles = new ArrayList<>();
    private int rows;
    private int rowStep;
    private int scroll;

    public SelectTextureScreen(Component title, InstalledObjectCategory category, List<InstalledObjectDefinition> definitions,
                               Consumer<String> onSelect) {
        super(title);
        this.definitions = definitions.stream()
            .sorted(Comparator.comparing(InstalledObjectDefinition::getDisplayName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(InstalledObjectDefinition::getId))
            .toList();
        this.onSelect = onSelect;
        this.cell = category == InstalledObjectCategory.RAILROAD_SIGN ? 50 : 100;
    }

    @Override
    protected void init() {
        this.tiles.clear();
        int columns = Math.max(this.width / this.cell, 1);
        this.rows = Mth.positiveCeilDiv(this.definitions.size(), columns);
        this.rowStep = this.height / Math.max(this.height / (this.cell + SPACING_TEXT_Y), 1);
        this.scroll = Mth.clamp(this.scroll, 0, Math.max(0, this.rows - 1));
        int left = (this.width - this.cell * columns) / 2;
        for (int i = 0; i < this.definitions.size(); i++) {
            InstalledObjectDefinition definition = this.definitions.get(i);
            InstalledObjectDefinition.FlagParams flag = definition.getFlagParams();
            float textureWidth = positive(flag != null ? flag.width() : definition.getWidth());
            float textureHeight = positive(flag != null ? flag.height() : definition.getHeight());
            float scale = this.cell / Math.max(textureWidth, textureHeight);
            int w = (int) (textureWidth * scale);
            int h = (int) (textureHeight * scale);
            this.tiles.add(new Tile(definition, flag != null ? flag.texture() : definition.getButtonTexture(),
                this.cell * (i % columns) + (this.cell - w) / 2 + left,
                (this.cell + SPACING_TEXT_Y) * (i / columns) + (this.cell - h) / 2,
                w, h, Math.max(1, definition.getSignFrame())));
        }
    }

    private static float positive(float value) {
        return value > 0.0F ? value : 1.0F;
    }

    private int offset() {
        return this.scroll * this.rowStep;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        for (Tile tile : this.tiles) {
            int y = tile.y - this.offset();
            if (y > this.height || y + tile.height + SPACING_TEXT_Y < 0) {
                continue;
            }
            PackButtonTextureCache.ButtonTextureInfo texture = PackButtonTextureCache.request(tile.texture);
            if (texture != null) {
                g.blit(texture.location(), tile.x, y, tile.width, tile.height, 0.0F, 0.0F, 1, 1, 1, tile.frames);
            }
            this.drawName(g, tile, y + tile.height + 16);
        }
    }

    /** 本家と同じく、幅を 'A' の幅で数えて折り返す */
    private void drawName(GuiGraphics g, Tile tile, int y) {
        String name = tile.definition.getDisplayName();
        int perLine = this.font.width(name) > tile.width ? Math.max(1, tile.width / this.font.width("A")) : name.length();
        for (int start = 0; start < name.length(); start += perLine) {
            g.drawString(this.font, name.substring(start, Math.min(name.length(), start + perLine)), tile.x, y, 0xFFFFFF, false);
            y += this.font.lineHeight;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double y = mouseY + this.offset();
            for (Tile tile : this.tiles) {
                if (mouseX >= tile.x && mouseX < tile.x + tile.width && y >= tile.y && y < tile.y + tile.height) {
                    this.onSelect.accept(tile.definition.getId());
                    this.onClose();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.scroll = Mth.clamp(this.scroll - (int) Math.signum(scrollY), 0, Math.max(0, this.rows - 1));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
