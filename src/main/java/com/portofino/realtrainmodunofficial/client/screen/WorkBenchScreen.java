package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.portofino.realtrainmodunofficial.client.PackButtonTextureCache;
import com.portofino.realtrainmodunofficial.menu.WorkBenchMenu;
import com.portofino.realtrainmodunofficial.network.WorkBenchRailPayload;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import com.portofino.realtrainmodunofficial.recipe.RealTrainModUnofficialRecipes;
import com.portofino.realtrainmodunofficial.recipe.WorkBenchRecipe;
import jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** 本家 GuiRTMWorkBench + ContainerRecipe */
public class WorkBenchScreen extends RtmContainerScreen<WorkBenchMenu> {
    private static final int LIST_ROWS = 9;
    private static final int LIST_COLUMNS = 9;

    private enum Page {CRAFT, ITEM_LIST, RECIPE}

    private Page page = Page.CRAFT;
    private int scroll;
    private WorkBenchRecipe recipe;
    private final List<WorkBenchRecipe> recipes = new ArrayList<>();
    private EditBox heightField;
    private String height = "0.0625";
    private RailDefinition rail;

    public WorkBenchScreen(WorkBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 188);
        this.rail = RailRegistry.getById("1067mm_Wood");
        if (this.rail == null) {
            this.rail = RailRegistry.getSelected();
        }
    }

    private static ResourceLocation texture(int id) {
        return ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/workbench_" + id + ".png");
    }

    @Override
    protected void init() {
        super.init();
        if (this.recipes.isEmpty()) {
            for (RecipeHolder<WorkBenchRecipe> holder : this.minecraft.level.getRecipeManager()
                    .getAllRecipesFor(RealTrainModUnofficialRecipes.WORK_BENCH_TYPE.get())) {
                this.recipes.add(holder.value());
            }
        }
        this.menu.slotsVisible = this.page == Page.CRAFT;
        this.heightField = null;
        if (this.page != Page.CRAFT) {
            this.addRenderableWidget(new BackButton(this.leftPos + 151, this.topPos + 171));
            return;
        }
        this.addRenderableWidget(Button.builder(Component.literal("Crafting"), b -> {
            this.sendRail();
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, WorkBenchMenu.BUTTON_CRAFT);
        }).bounds(this.leftPos + 100, this.topPos + 72, 48, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("?"), b -> this.setPage(Page.ITEM_LIST))
            .bounds(this.leftPos + 150, this.topPos + 72, 20, 20).build());
        if (this.menu.isRailType()) {
            this.heightField = this.addRenderableWidget(
                new EditBox(this.font, this.leftPos + 100, this.topPos + 100, 70, 20, Component.empty()));
            this.heightField.setValue(this.height);
            this.heightField.setResponder(text -> {
                this.height = text;
                this.sendRail();
            });
            this.addRenderableWidget(new RailButton(this.leftPos + 8, this.topPos + 126));
            this.sendRail();
        }
    }

    private void setPage(Page page) {
        this.page = page;
        this.rebuildWidgets();
    }

    private void sendRail() {
        if (!this.menu.isRailType() || this.rail == null) {
            return;
        }
        float value;
        try {
            value = Float.parseFloat(this.height);
        } catch (NumberFormatException e) {
            value = 0.0625F;
        }
        PacketDistributor.sendToServer(new WorkBenchRailPayload(this.rail.getId(), value));
    }

    private void selectRail() {
        this.minecraft.setScreen(new ModelSelectScreen(Component.translatable("screen.realtrainmodunofficial.select_rail"),
            RailRegistry.getAll().stream().map(ModelSelectScreen.ModelInfo::of).toList(),
            selection -> this.rail = RailRegistry.getById(selection.modelId()),
            this.rail == null ? "" : this.rail.getId(), "").withReturnScreen(() -> this));
    }

    // ---- 描画

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int id = switch (this.page) {
            case CRAFT -> this.menu.isRailType() ? 3 : 0;
            case ITEM_LIST -> 1;
            case RECIPE -> 2;
        };
        g.blit(texture(id), this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        int time = this.menu.getCraftingTime();
        if (this.page == Page.CRAFT && time > 0) {
            g.blit(texture(0), this.leftPos + 104, this.topPos + 38, 176, 0,
                22 * time / TileEntityTrainWorkBench.MAX_CRAFTING_TIME, 15);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (this.page == Page.CRAFT) {
            return;
        }
        ItemStack hovered = ItemStack.EMPTY;
        for (Sample sample : this.samples()) {
            int x = this.leftPos + sample.x;
            int y = this.topPos + sample.y;
            g.renderItem(sample.stack, x, y);
            g.renderItemDecorations(this.font, sample.stack, x, y);
            if (this.isHovering(sample.x, sample.y, 16, 16, mouseX, mouseY)) {
                renderSlotHighlight(g, x, y, 0);
                hovered = sample.stack;
            }
        }
        if (!hovered.isEmpty()) {
            g.renderTooltip(this.font, hovered, mouseX, mouseY);
        }
    }

    private record Sample(ItemStack stack, int x, int y) {
    }

    /** 本家 SlotSample: 今のページに並ぶ品物 */
    private List<Sample> samples() {
        List<Sample> list = new ArrayList<>();
        if (this.page == Page.ITEM_LIST) {
            for (int i = 0; i < LIST_ROWS * LIST_COLUMNS; i++) {
                int index = this.scroll * LIST_COLUMNS + i;
                if (index >= this.recipes.size()) {
                    break;
                }
                list.add(new Sample(this.recipes.get(index).result().copyWithCount(1),
                    8 + i % LIST_COLUMNS * 18, 8 + i / LIST_COLUMNS * 18));
            }
        } else if (this.page == Page.RECIPE) {
            list.add(new Sample(this.recipe.result(), 138, 80));
            List<Ingredient> ingredients = this.recipe.getIngredients();
            for (int i = 0; i < ingredients.size(); i++) {
                ItemStack[] stacks = ingredients.get(i).getItems();
                if (stacks.length > 0) {
                    int width = this.recipe.patternWidth();
                    list.add(new Sample(stacks[0], 8 + i % width * 18, 44 + i / width * 18));
                }
            }
        }
        return list;
    }

    // ---- 入力

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button) && this.page == Page.CRAFT) {
            return true;
        }
        if (this.page != Page.CRAFT) {
            for (Sample sample : this.samples()) {
                if (this.isHovering(sample.x, sample.y, 16, 16, mouseX, mouseY)) {
                    this.showRecipe(sample.stack);
                    break;
                }
            }
        }
        return true;
    }

    /** 材料を押したときは、その材料のレシピへ進む。無ければ一覧へ戻る。 */
    private void showRecipe(ItemStack stack) {
        for (WorkBenchRecipe candidate : this.recipes) {
            if (ItemStack.isSameItem(candidate.result(), stack)) {
                this.recipe = candidate;
                this.setPage(Page.RECIPE);
                return;
            }
        }
        this.setPage(Page.ITEM_LIST);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.page == Page.ITEM_LIST) {
            int max = Math.max(0, Mth.positiveCeilDiv(this.recipes.size(), LIST_COLUMNS) - LIST_ROWS);
            this.scroll = Mth.clamp(this.scroll - (int) Math.signum(scrollY), 0, max);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        // 入力中にインベントリキーで閉じない
        if (this.heightField != null && this.heightField.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            return this.heightField.keyPressed(key, scanCode, modifiers) || this.heightField.canConsumeInput();
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    // ---- 部品

    /** 本家 GuiButtonBack */
    private final class BackButton extends Button {
        BackButton(int x, int y) {
            super(x, y, 18, 12, Component.empty(),
                b -> WorkBenchScreen.this.setPage(WorkBenchScreen.this.page == Page.RECIPE ? Page.ITEM_LIST : Page.CRAFT),
                DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            g.blit(texture(0), this.getX(), this.getY(), 176, 30 + (this.isHovered() ? 12 : 0), this.width, this.height);
        }
    }

    /** 本家 GuiButtonSelectModel */
    private final class RailButton extends Button {
        RailButton(int x, int y) {
            super(x, y, 160, 32, Component.empty(), b -> WorkBenchScreen.this.selectRail(), DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            RailDefinition rail = WorkBenchScreen.this.rail;
            PackButtonTextureCache.ButtonTextureInfo texture =
                rail == null ? null : PackButtonTextureCache.request(rail.getButtonTexture());
            if (texture == null) {
                super.renderWidget(g, mouseX, mouseY, partialTick);
                PlainText.centered(g, WorkBenchScreen.this.font, rail == null ? "" : rail.getDisplayName(),
                    this.getX() + this.width / 2, this.getY() + 12, 0xFFFFFF);
            } else {
                g.blit(texture.location(), this.getX(), this.getY(), this.width, this.height, 0.0F, 0.0F, 1, 1, 1, 1);
            }
        }
    }
}
