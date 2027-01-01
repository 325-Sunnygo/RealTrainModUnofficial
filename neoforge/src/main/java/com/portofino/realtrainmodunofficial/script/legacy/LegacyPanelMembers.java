package com.portofino.realtrainmodunofficial.script.legacy;

import com.mojang.blaze3d.platform.DisplayData;
import com.portofino.realtrainmodunofficial.mixin.SelectionListAccessor;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.screens.recipebook.GhostRecipe;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.RecipeShownListener;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.multipart.Condition;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.VisibilitySet;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.debug.NeighborsUpdateRenderer;
import net.minecraft.client.renderer.debug.PathfindingRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.language.LanguageMetadataSection;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.WeightedBakedModel;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.server.LanServer;
import net.minecraft.client.server.LanServerDetection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.stats.RecipeBook;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.Path;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** 一覧・レシピ本・進捗・ブロックの形・画像と音の情報の旧メンバー */
@SuppressWarnings("unused")
public final class LegacyPanelMembers {
    private LegacyPanelMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(AbstractSelectionList.class, OfList.class, null);
        registry.add(ObjectSelectionList.Entry.class, OfEntry.class, null);
        registry.add(ContainerObjectSelectionList.Entry.class, OfEntry.class, null);
        registry.add(WorldSelectionList.class, OfWorlds.class, null);
        registry.add(WorldSelectionList.WorldListEntry.class, OfWorld.class, null);
        registry.add(ServerSelectionList.class, OfServers.class, null);
        registry.add(ServerSelectionList.OnlineServerEntry.class, OfServer.class, null);
        registry.add(ServerSelectionList.NetworkServerEntry.class, OfLanEntry.class, null);
        registry.add(CreativeModeInventoryScreen.ItemPickerMenu.class, OfPicker.class, null);
        registry.add(Button.class, OfButton.class, null);
        registry.add(ComponentRenderUtils.class, null, TextStatics.class);
        registry.add(TutorialToast.Icons.class, OfIcon.class, null);
        registry.add(ChatListener.class, OfChat.class, null);
        registry.add(GameNarrator.class, OfNarrator.class, NarratorStatics.class);
        registry.add(LanServerDetection.LanServerList.class, OfLan.class, null);
        registry.add(DisplayData.class, OfDisplay.class, null);
        registry.add(AdvancementTab.class, OfTab.class, TabStatics.class);
        registry.add(AdvancementWidget.class, OfWidget.class, null);
        registry.add(RecipeUpdateListener.class, OfRecipeUpdate.class, null);
        registry.add(RecipeShownListener.class, OfRecipeShown.class, null);
        registry.add(OverlayRecipeComponent.class, OfOverlay.class, null);
        registry.add(GhostRecipe.class, OfGhost.class, null);
        registry.add(GhostRecipe.GhostIngredient.class, OfGhostItem.class, null);
        registry.add(RecipeCollection.class, OfCollection.class, null);
        registry.add(RecipeBookComponent.class, OfBook.class, null);
        registry.add(RecipeBookTabButton.class, OfBookTab.class, null);
        registry.add(RecipeBookPage.class, OfPage.class, null);
        registry.add(RecipeButton.class, OfRecipeButton.class, null);
        registry.add(Sound.class, OfSound.class, null);
        registry.add(Sound.Type.class, null, SoundTypeStatics.class);
        registry.add(AnimationFrame.class, OfFrame.class, null);
        registry.add(AnimationMetadataSection.class, OfAnimation.class, null);
        registry.add(LanguageMetadataSection.class, OfLanguages.class, null);
        registry.add(PackMetadataSection.class, OfPackInfo.class, null);
        registry.add(MultiPartBakedModel.Builder.class, OfMultiBuilder.class, null);
        registry.add(SimpleBakedModel.Builder.class, OfSimpleBuilder.class, null);
        registry.add(WeightedBakedModel.Builder.class, OfWeightedBuilder.class, null);
        registry.add(BlockModel.class, OfBlockModel.class, BlockModelStatics.class);
        registry.add(BlockModelDefinition.class, OfDefinition.class, DefinitionStatics.class);
        registry.add(MultiVariant.class, OfVariants.class, null);
        registry.add(MultiPart.class, OfMultiPart.class, null);
        registry.add(Condition.class, OfCondition.class, ConditionStatics.class);
        registry.add(BlockElement.class, OfElement.class, null);
        registry.add(BlockElementRotation.class, OfRotation.class, null);
        registry.add(BlockElementFace.class, OfFace.class, FaceStatics.class);
        registry.add(DebugRenderer.SimpleDebugRenderer.class, OfDebug.class, null);
        registry.add(PathfindingRenderer.class, OfPaths.class, null);
        registry.add(NeighborsUpdateRenderer.class, OfUpdates.class, null);
        registry.add(SectionRenderDispatcher.class, OfSections.class, null);
        registry.add(SectionRenderDispatcher.CompiledSection.class, OfCompiled.class, CompiledStatics.class);
        registry.add(org.joml.Vector3d.class, OfVector.class, null);
        registry.add(VisibilitySet.class, OfVisibility.class, null);
        registry.add(TerrainParticle.class, OfDigging.class, null);
    }

    /** 画面の中身を描く */
    private static void draw(Consumer<GuiGraphics> body) {
        GuiGraphics graphics = new GuiGraphics(Minecraft.getInstance(), Minecraft.getInstance().renderBuffers().bufferSource());
        body.accept(graphics);
        graphics.flush();
    }

    public static final class OfList {
        /** mouseClicked, mouseReleased, getListEntry */
        public static boolean func_148179_a(AbstractSelectionList<?> l, int x, int y, int button) { return l.mouseClicked(x, y, button); }
        public static boolean func_148181_b(AbstractSelectionList<?> l, int x, int y, int button) { return l.mouseReleased(x, y, button); }
        public static Object func_148180_b(AbstractSelectionList<?> l, int index) { return l.children().get(index); }
        /** getSize, isSelected, getSelected, setSelectedSlotIndex */
        public static int func_148127_b(AbstractSelectionList<?> l) { return l.children().size(); }
        public static boolean func_148131_a(AbstractSelectionList<?> l, int index) { return func_148193_k(l) == index; }
        public static int func_148193_k(AbstractSelectionList<?> l) { return l.children().indexOf(l.getSelected()); }
        public static void func_148192_c(AbstractSelectionList<?> l, int index) { l.setFocused(index < 0 ? null : l.children().get(index)); }
        /** drawScreen, getAmountScrolled, scrollBy, setSlotXBoundsFromLeft */
        public static void func_148128_a(AbstractSelectionList<?> l, int mouseX, int mouseY, float partialTicks) { draw(g -> l.render(g, mouseX, mouseY, partialTicks)); }
        public static int func_148148_g(AbstractSelectionList<?> l) { return (int) l.getScrollAmount(); }
        public static void func_148145_f(AbstractSelectionList<?> l, int amount) { l.setScrollAmount(l.getScrollAmount() + amount); }
        public static void func_148140_g(AbstractSelectionList<?> l, int x) { l.setX(x); }
        /** getMaxScroll, getSlotHeight, getListWidth, setDimensions */
        public static int func_148135_f(AbstractSelectionList<?> l) { return l.getMaxScroll(); }
        public static int func_148146_j(AbstractSelectionList<?> l) { return ((SelectionListAccessor) l).rtmu$itemHeight(); }
        public static int func_148139_c(AbstractSelectionList<?> l) { return l.getRowWidth(); }
        public static void func_148122_a(AbstractSelectionList<?> l, int width, int height, int top, int bottom) { l.updateSizeAndPosition(width, bottom - top, top); }
        /** getList */
        public static List<?> func_148201_l(AbstractSelectionList<?> l) { return l.children(); }
    }

    public static final class OfEntry {
        /** drawEntry */
        public static void func_192634_a(GuiEventListener e, int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean selected, float partialTicks) {
            draw(g -> {
                if (e instanceof ObjectSelectionList.Entry<?> entry) entry.render(g, index, y, x, width, height, mouseX, mouseY, selected, partialTicks);
                else ((ContainerObjectSelectionList.Entry<?>) e).render(g, index, y, x, width, height, mouseX, mouseY, selected, partialTicks);
            });
        }
        public static void func_148279_a(GuiEventListener e, int index, int x, int y, int width, int height, Object tessellator, int mouseX, int mouseY, boolean selected) {
            func_192634_a(e, index, x, y, width, height, mouseX, mouseY, selected, 1.0F);
        }
        /** mousePressed, mouseReleased, updatePosition */
        public static boolean func_148278_a(GuiEventListener e, int index, int x, int y, int button, int inX, int inY) { return e.mouseClicked(x, y, button); }
        public static void func_148277_b(GuiEventListener e, int index, int x, int y, int button, int inX, int inY) { e.mouseReleased(x, y, button); }
        public static void func_192633_a(GuiEventListener e, int index, int x, int y, float partialTicks) { }
        /** getResourcePackEntry */
        public static Object func_148318_i(GuiEventListener e) { return e; }
        public static boolean func_186768_j(GuiEventListener e) { return false; }
    }

    public static final class OfWorlds {
        /** refreshList, selectWorld, getSelectedWorld, getGuiWorldSelection */
        public static void func_186795_e(WorldSelectionList l) { l.updateFilter(""); }
        public static void func_186792_d(WorldSelectionList l, int index) { l.setSelected(index < 0 ? null : l.children().get(index)); }
        public static Object func_186794_f(WorldSelectionList l) { return l.getSelectedOpt().orElse(null); }
        public static Object func_186796_g(WorldSelectionList l) { return l.getScreen(); }
    }

    public static final class OfWorld {
        /** joinWorld, deleteWorld, editWorld, recreateWorld */
        public static void func_186774_a(WorldSelectionList.WorldListEntry e) { e.joinWorld(); }
        public static void func_186776_b(WorldSelectionList.WorldListEntry e) { e.deleteWorld(); }
        public static void func_186778_c(WorldSelectionList.WorldListEntry e) { e.editWorld(); }
        public static void func_186779_d(WorldSelectionList.WorldListEntry e) { e.recreateWorld(); }
    }

    public static final class OfServers {
        /** updateOnlineServers, updateNetworkServers */
        public static void func_148195_a(ServerSelectionList l, ServerList servers) { l.updateOnlineServers(servers); }
        public static void func_148194_a(ServerSelectionList l, List<LanServer> servers) { l.updateNetworkServers(servers); }
    }

    public static final class OfServer {
        public static ServerData func_148296_a(ServerSelectionList.OnlineServerEntry e) { return e.getServerData(); }
    }

    public static final class OfLanEntry {
        public static LanServer func_148289_a(ServerSelectionList.NetworkServerEntry e) { return e.getServerData(); }
        public static LanServer func_189995_a(ServerSelectionList.NetworkServerEntry e) { return e.getServerData(); }
    }

    public static final class OfPicker {
        /** itemList, scrollTo, canScroll */
        public static List<ItemStack> field_148330_a(CreativeModeInventoryScreen.ItemPickerMenu m) { return m.items; }
        public static void func_148329_a(CreativeModeInventoryScreen.ItemPickerMenu m, float at) { m.scrollTo(at); }
        public static boolean func_148328_e(CreativeModeInventoryScreen.ItemPickerMenu m) { return m.canScroll(); }
    }

    /** GuiOptionButton, GuiListButton, GuiButtonRealmsProxy */
    public static final class OfButton {
        public static Object func_146136_c(Button b) { return null; }
        public static void func_175212_b(Button b, boolean on) { b.setMessage(net.minecraft.network.chat.CommonComponents.optionStatus(on)); }
        public static int func_154314_d(Button b) { return GuiButtons.id(b); }
        public static boolean func_154315_e(Button b) { return b.active; }
        public static void func_154313_b(Button b, boolean on) { b.active = on; }
        public static void func_154311_a(Button b, String text) { b.setMessage(Component.literal(text)); }
        public static int func_154316_f(Button b) { return b.getY(); }
        public static int func_175232_g(Button b) { return b.getHeight(); }
        public static Object func_154317_g(Button b) { return b; }
        public static int func_154312_c(Button b, boolean over) { return !b.active ? 0 : over ? 2 : 1; }
    }

    private static final class GuiButtons {
        /** 画面の中で何番目か */
        static int id(Button button) {
            var screen = Minecraft.getInstance().screen;
            return screen == null ? -1 : screen.children().indexOf(button);
        }
    }

    public static final class TextStatics {
        /** removeTextColorsIfConfigured, splitText */
        public static String func_178909_a(String text, boolean keep) { return keep || Minecraft.getInstance().options.chatColors().get() ? text : net.minecraft.ChatFormatting.stripFormatting(text); }
        public static List<Component> func_178908_a(Component text, int width, Object font, boolean trim, boolean keepColor) {
            List<Component> lines = new ArrayList<>();
            for (var line : Minecraft.getInstance().font.getSplitter().splitLines(text, width, net.minecraft.network.chat.Style.EMPTY)) {
                var made = Component.empty();
                line.visit((style, part) -> {
                    made.append(Component.literal(part).setStyle(style));
                    return java.util.Optional.empty();
                }, net.minecraft.network.chat.Style.EMPTY);
                lines.add(made);
            }
            return lines;
        }
    }

    public static final class OfIcon {
        public static void func_193697_a(TutorialToast.Icons i, Object gui, int x, int y) { draw(g -> i.render(g, x, y)); }
    }

    public static final class OfChat {
        /** say */
        public static void func_192576_a(ChatListener c, Object type, Component text) { c.handleSystemMessage(text, String.valueOf(type).equals("GAME_INFO")); }
    }

    public static final class OfNarrator {
        /** say, announceMode, isActive, clear */
        public static void func_192576_a(GameNarrator n, Object type, Component text) { n.sayChat(text); }
        public static void func_193641_a(GameNarrator n, int mode) { n.updateNarratorStatus(net.minecraft.client.NarratorStatus.byId(mode)); }
        public static boolean func_193640_a(GameNarrator n) { return n.isActive(); }
        public static void func_193642_b(GameNarrator n) { n.clear(); }
    }

    public static final class NarratorStatics {
        public static GameNarrator field_193643_a() { return Minecraft.getInstance().getNarrator(); }
    }

    /** 今は「変わった分」だけが取れるので、取った物を覚えておく */
    public static final class OfLan {
        private static final Map<LanServerDetection.LanServerList, List<LanServer>> SEEN = new java.util.WeakHashMap<>();

        /** getWasUpdated, setWasNotUpdated, getLanServers */
        public static boolean func_77553_a(LanServerDetection.LanServerList l) {
            List<LanServer> changed = l.takeDirtyServers();
            if (changed != null) SEEN.put(l, changed);
            return changed != null;
        }
        public static void func_77552_b(LanServerDetection.LanServerList l) { func_77553_a(l); }
        public static List<LanServer> func_77554_c(LanServerDetection.LanServerList l) {
            func_77553_a(l);
            return SEEN.getOrDefault(l, List.of());
        }
    }

    public static final class OfDisplay {
        /** width, height, fullscreen, checkGlErrors */
        public static int field_178764_a(DisplayData d) { return d.width; }
        public static int field_178762_b(DisplayData d) { return d.height; }
        public static boolean field_178763_c(DisplayData d) { return d.isFullscreen; }
        public static boolean field_178761_d(DisplayData d) { return false; }
    }

    public static final class OfTab {
        public static AdvancementNode func_193935_c(AdvancementTab t) { return t.getRootNode(); }
        public static String func_191795_d(AdvancementTab t) { return t.getTitle().getString(); }
        public static AdvancementsScreen func_193934_g(AdvancementTab t) { return t.getScreen(); }
        /** drawTab, drawIcon, drawContents, drawToolTips */
        public static void func_191798_a(AdvancementTab t, int x, int y, boolean selected) { draw(g -> t.drawTab(g, x, y, selected)); }
        public static void func_191796_a(AdvancementTab t, int x, int y, Object renderer) { draw(g -> t.drawIcon(g, x, y)); }
        public static void func_191799_a(AdvancementTab t) { draw(g -> t.drawContents(g, 0, 0)); }
        public static void func_192991_a(AdvancementTab t, int mouseX, int mouseY, int x, int y) { draw(g -> t.drawTooltips(g, mouseX, mouseY, x, y)); }
        public static boolean func_191793_c(AdvancementTab t, int x, int y, int mouseX, int mouseY) { return t.isMouseOver(x, y, mouseX, mouseY); }
        /** scroll, addAdvancement, getAdvancementGui */
        public static void func_191797_b(AdvancementTab t, int x, int y) { t.scroll(x, y); }
        public static void func_191800_a(AdvancementTab t, AdvancementNode node) { t.addAdvancement(node); }
        public static AdvancementWidget func_191794_b(AdvancementTab t, Object advancement) { return t.getWidget(advancement instanceof AdvancementNode node ? node.holder() : (AdvancementHolder) advancement); }
    }

    public static final class TabStatics {
        public static AdvancementTab func_193936_a(Minecraft mc, AdvancementsScreen screen, int index, AdvancementNode node) { return AdvancementTab.create(mc, screen, index, node); }
    }

    public static final class OfWidget {
        /** drawConnectivity, draw, drawHover */
        public static void func_191819_a(AdvancementWidget w, int x, int y, boolean shadow) { draw(g -> w.drawConnectivity(g, x, y, shadow)); }
        public static void func_191817_b(AdvancementWidget w, int x, int y) { draw(g -> w.draw(g, x, y)); }
        public static void func_191821_a(AdvancementWidget w, int x, int y, float fade, int width, int height) { draw(g -> w.drawHover(g, x, y, fade, width, height)); }
        public static void func_191824_a(AdvancementWidget w, AdvancementProgress progress) { w.setProgress(progress); }
        public static void func_191822_a(AdvancementWidget w, AdvancementWidget child) { w.addChild(child); }
        public static boolean func_191816_c(AdvancementWidget w, int x, int y, int mouseX, int mouseY) { return w.isMouseOver(x, y, mouseX, mouseY); }
        public static void func_191825_b(AdvancementWidget w) { w.attachToParent(); }
        public static int func_191820_c(AdvancementWidget w) { return w.getY(); }
        public static int func_191823_d(AdvancementWidget w) { return w.getX(); }
    }

    public static final class OfRecipeUpdate {
        public static void func_192043_J_(RecipeUpdateListener l) { l.recipesUpdated(); }
        public static RecipeBookComponent func_194310_f(RecipeUpdateListener l) { return l.getRecipeBookComponent(); }
    }

    public static final class OfRecipeShown {
        public static void func_193001_a(RecipeShownListener l, List<RecipeHolder<?>> recipes) { l.recipesShown(recipes); }
    }

    public static final class OfOverlay {
        public static void func_191845_a(OverlayRecipeComponent o, Minecraft mc, RecipeCollection list, int x, int y, int left, int top, float width, Object book) { o.init(mc, list, x, y, left, top, width); }
        public static RecipeCollection func_193971_a(OverlayRecipeComponent o) { return o.getRecipeCollection(); }
        public static RecipeHolder<?> func_193967_b(OverlayRecipeComponent o) { return o.getLastRecipeClicked(); }
        public static boolean func_193968_a(OverlayRecipeComponent o, int x, int y, int button) { return o.mouseClicked(x, y, button); }
        public static void func_191842_a(OverlayRecipeComponent o, int x, int y, float partialTicks) { draw(g -> o.render(g, x, y, partialTicks)); }
        public static void func_192999_a(OverlayRecipeComponent o, boolean on) { o.setVisible(on); }
        public static boolean func_191839_a(OverlayRecipeComponent o) { return o.isVisible(); }
    }

    public static final class OfGhost {
        public static void func_192682_a(GhostRecipe r) { r.clear(); }
        public static void func_194187_a(GhostRecipe r, Ingredient item, int x, int y) { r.addIngredient(item, x, y); }
        public static Object func_192681_a(GhostRecipe r, int index) { return r.get(index); }
        public static int func_192684_b(GhostRecipe r) { return r.size(); }
        public static RecipeHolder<?> func_192686_c(GhostRecipe r) { return r.getRecipe(); }
        public static void func_192685_a(GhostRecipe r, RecipeHolder<?> recipe) { r.setRecipe(recipe); }
        public static void func_194188_a(GhostRecipe r, Minecraft mc, int x, int y, boolean large, float partialTicks) { draw(g -> r.render(g, mc, x, y, large, partialTicks)); }
    }

    public static final class OfGhostItem {
        public static int func_193713_b(GhostRecipe.GhostIngredient i) { return i.getX(); }
        public static int func_193712_c(GhostRecipe.GhostIngredient i) { return i.getY(); }
        public static ItemStack func_194184_c(GhostRecipe.GhostIngredient i) { return i.getItem(); }
    }

    public static final class OfCollection {
        public static boolean func_194209_a(RecipeCollection c) { return c.hasKnownRecipes(); }
        public static void func_194214_a(RecipeCollection c, RecipeBook book) { c.updateKnownRecipes(book); }
        public static void func_194210_a(RecipeCollection c, StackedContents have, int width, int height, RecipeBook book) { c.canCraft(have, width, height, book); }
        public static boolean func_194213_a(RecipeCollection c, RecipeHolder<?> recipe) { return c.isCraftable(recipe); }
        public static boolean func_192708_c(RecipeCollection c) { return c.hasCraftable(); }
        public static boolean func_194212_c(RecipeCollection c) { return c.hasFitting(); }
        public static List<?> func_192711_b(RecipeCollection c) { return c.getRecipes(); }
        public static List<?> func_194208_a(RecipeCollection c, boolean craftable) { return c.getRecipes(craftable); }
        public static List<?> func_194207_b(RecipeCollection c, boolean craftable) { return c.getDisplayRecipes(craftable); }
        public static void func_192709_a(RecipeCollection c, RecipeHolder<?> recipe) { c.getRecipes().add(recipe); }
        public static boolean func_194211_e(RecipeCollection c) { return c.hasSingleResultItem(); }
    }

    public static final class OfBook {
        /** initVisuals, updateScreenPosition, toggleVisibility, isVisible */
        public static void func_193014_a(RecipeBookComponent b, boolean narrow, Object crafting) { b.initVisuals(); }
        public static int func_193011_a(RecipeBookComponent b, boolean narrow, int width, int imageWidth) { return b.updateScreenPosition(width, imageWidth); }
        public static void func_191866_a(RecipeBookComponent b) { b.toggleVisibility(); }
        public static boolean func_191878_b(RecipeBookComponent b) { return b.isVisible(); }
        public static void func_191871_c(RecipeBookComponent b) { }
        public static void func_191874_a(RecipeBookComponent b, Slot slot) { b.slotClicked(slot); }
        public static void func_193957_d(RecipeBookComponent b) { b.tick(); }
        /** render, renderTooltip, renderGhostRecipe */
        public static void func_191861_a(RecipeBookComponent b, int x, int y, float partialTicks) { draw(g -> b.render(g, x, y, partialTicks)); }
        public static void func_191876_c(RecipeBookComponent b, int left, int top, int x, int y) { draw(g -> b.renderTooltip(g, left, top, x, y)); }
        public static void func_191864_a(RecipeBookComponent b, int left, int top, boolean large, float partialTicks) { draw(g -> b.renderGhostRecipe(g, left, top, large, partialTicks)); }
        /** mouseClicked, hasClickedOutside, keyPressed */
        public static boolean func_191862_a(RecipeBookComponent b, int x, int y, int button) { return b.mouseClicked(x, y, button); }
        public static boolean func_193955_c(RecipeBookComponent b, int x, int y, int left, int top, int width, int height) { return b.hasClickedOutside(x, y, left, top, width, height, 0); }
        public static boolean func_191859_a(RecipeBookComponent b, char typed, int key) { return b.charTyped(typed, 0) || b.keyPressed(jp.ngt.mccompat.input.Keyboard.toGlfw(key), 0, 0); }
        public static void func_193948_e(RecipeBookComponent b) { b.recipesUpdated(); }
        public static void func_193951_a(RecipeBookComponent b, RecipeHolder<?> recipe, List<Slot> slots) { b.setupGhostRecipe(recipe, slots); }
    }

    public static final class OfBookTab {
        public static void func_193918_a(RecipeBookTabButton t, Minecraft mc) { t.startAnimation(mc); }
        public static Object func_191764_e(RecipeBookTabButton t) { return t.getCategory(); }
        public static boolean func_193919_e(RecipeBookTabButton t) { return t.updateVisibility(Minecraft.getInstance().player.getRecipeBook()); }
    }

    public static final class OfPage {
        public static void func_194194_a(RecipeBookPage p, Minecraft mc, int x, int y) { p.init(mc, x, y); }
        public static void func_193732_a(RecipeBookPage p, RecipeBookComponent book) { p.addListener(book); }
        public static void func_194192_a(RecipeBookPage p, List<RecipeCollection> lists, boolean first) { p.updateCollections(lists, first); }
        public static void func_194191_a(RecipeBookPage p, int left, int top, int x, int y, float partialTicks) { draw(g -> p.render(g, left, top, x, y, partialTicks)); }
        public static void func_193721_a(RecipeBookPage p, int x, int y) { draw(g -> p.renderTooltip(g, x, y)); }
        public static RecipeHolder<?> func_194193_a(RecipeBookPage p) { return p.getLastClickedRecipe(); }
        public static RecipeCollection func_194199_b(RecipeBookPage p) { return p.getLastClickedRecipeCollection(); }
        public static void func_194200_c(RecipeBookPage p) { p.setInvisible(); }
        public static boolean func_194196_a(RecipeBookPage p, int x, int y, int button, int left, int top, int width, int height) { return p.mouseClicked(x, y, button, left, top, width, height); }
        public static void func_194195_a(RecipeBookPage p, List<RecipeHolder<?>> recipes) { p.recipesShown(recipes); }
    }

    public static final class OfRecipeButton {
        public static void func_193928_a(RecipeButton b, RecipeCollection list, RecipeBookPage page, Object book) { b.init(list, page); }
        public static RecipeCollection func_191771_c(RecipeButton b) { return b.getCollection(); }
        public static void func_191770_c(RecipeButton b, int x, int y) { b.setPosition(x, y); }
        public static boolean func_193929_d(RecipeButton b) { return b.isOnlyOption(); }
        public static RecipeHolder<?> func_193760_e(RecipeButton b) { return b.getRecipe(); }
        public static List<String> func_191772_a(RecipeButton b, Object screen) { return b.getTooltipText().stream().map(Component::getString).collect(Collectors.toList()); }
    }

    /** SoundList.SoundEntry, SoundPoolEntry */
    public static final class OfSound {
        public static String func_148556_a(Sound s) { return s.getLocation().toString(); }
        public static float func_148558_b(Sound s) { return s.getVolume().sample(RandomSource.create()); }
        public static float func_148560_c(Sound s) { return s.getPitch().sample(RandomSource.create()); }
        public static int func_148555_d(Sound s) { return s.getWeight(); }
        public static Sound.Type func_148563_e(Sound s) { return s.getType(); }
        public static boolean func_148552_f(Sound s) { return s.shouldStream(); }
        public static ResourceLocation func_148652_a(Sound s) { return s.getPath(); }
        public static double func_148650_b(Sound s) { return func_148560_c(s); }
        public static double func_148649_c(Sound s) { return func_148558_b(s); }
        public static boolean func_148648_d(Sound s) { return s.shouldStream(); }
    }

    public static final class SoundTypeStatics {
        public static Sound.Type func_148580_a(String name) { return Sound.Type.getByName(name.equals("event") ? "event" : "file"); }
    }

    public static final class OfFrame {
        /** hasNoTime, getFrameTime */
        public static boolean func_110495_a(AnimationFrame f) { return f.getTime(-1) == -1; }
        public static int func_110497_b(AnimationFrame f) { return f.getTime(-1); }
    }

    public static final class OfAnimation {
        private static int[][] frames(AnimationMetadataSection a) {
            List<int[]> out = new ArrayList<>();
            a.forEachFrame((index, time) -> out.add(new int[]{index, time}));
            return out.toArray(new int[0][]);
        }

        /** getFrameHeight, getFrameWidth, getFrameCount, getFrameTimeSingle, frameHasTime, getFrameIndex, getFrameIndexSet */
        public static int func_110471_a(AnimationMetadataSection a) { return a.calculateFrameSize(-1, -1).height(); }
        public static int func_110474_b(AnimationMetadataSection a) { return a.calculateFrameSize(-1, -1).width(); }
        public static int func_110473_c(AnimationMetadataSection a) { return frames(a).length; }
        public static int func_110472_a(AnimationMetadataSection a, int frame) { return frames(a)[frame][1]; }
        public static boolean func_110470_b(AnimationMetadataSection a, int frame) { return frames(a)[frame][1] != a.getDefaultFrameTime(); }
        public static int func_110468_c(AnimationMetadataSection a, int frame) { return frames(a)[frame][0]; }
        public static Set<Integer> func_130073_e(AnimationMetadataSection a) {
            Set<Integer> out = new HashSet<>();
            for (int[] frame : frames(a)) out.add(frame[0]);
            return out;
        }
    }

    public static final class OfLanguages {
        public static Collection<?> func_135018_a(LanguageMetadataSection l) { return l.languages().values(); }
    }

    public static final class OfPackInfo {
        public static Component func_152805_a(PackMetadataSection p) { return p.description(); }
        public static int func_110462_b(PackMetadataSection p) { return p.packFormat(); }
    }

    public static final class OfMultiBuilder {
        public static void func_188648_a(MultiPartBakedModel.Builder b, Predicate<BlockState> test, BakedModel model) { b.add(test, model); }
        public static BakedModel func_188647_a(MultiPartBakedModel.Builder b) { return b.build(); }
    }

    public static final class OfSimpleBuilder {
        public static Object func_177650_a(SimpleBakedModel.Builder b, Direction side, BakedQuad quad) { return b.addCulledFace(side, quad); }
        public static Object func_177648_a(SimpleBakedModel.Builder b, BakedQuad quad) { return b.addUnculledFace(quad); }
        public static Object func_177646_a(SimpleBakedModel.Builder b, TextureAtlasSprite sprite) { return b.particle(sprite); }
        public static BakedModel func_177645_b(SimpleBakedModel.Builder b) { return b.build(); }
    }

    public static final class OfWeightedBuilder {
        public static Object func_177677_a(WeightedBakedModel.Builder b, BakedModel model, int weight) { return b.add(model, weight); }
        public static BakedModel func_177676_a(WeightedBakedModel.Builder b) { return b.build(); }
        public static BakedModel func_177675_b(WeightedBakedModel.Builder b) { return b.build(); }
    }

    public static final class OfBlockModel {
        /** name, getElements, isAmbientOcclusion, isGui3d, isResolved */
        public static String field_178317_b(BlockModel m) { return m.name; }
        public static List<BlockElement> func_178298_a(BlockModel m) { return m.getElements(); }
        public static boolean func_178309_b(BlockModel m) { return m.hasAmbientOcclusion(); }
        public static boolean func_178311_c(BlockModel m) { return m.getGuiLight().lightLikeBlock(); }
        public static boolean func_178303_d(BlockModel m) { return m.isResolved(); }
        public static void func_178299_a(BlockModel m, Map<ResourceLocation, BlockModel> all) { m.resolveParents(all::get); }
        public static Collection<ResourceLocation> func_187965_e(BlockModel m) { return m.getOverrides().stream().map(ItemOverride::getModel).collect(Collectors.toSet()); }
        public static Object func_187967_g(BlockModel m) { return net.minecraft.client.renderer.block.model.ItemOverrides.EMPTY; }
        /** isTexturePresent, resolveTextureName, getParentLocation, getRootModel, getAllTransforms */
        public static boolean func_178300_b(BlockModel m, String name) { return m.hasTexture(name); }
        public static String func_178308_c(BlockModel m, String name) { return m.getMaterial(name).texture().toString(); }
        public static ResourceLocation func_178305_e(BlockModel m) { return m.getDependencies().stream().findFirst().orElse(null); }
        public static BlockModel func_178310_f(BlockModel m) { return m.getRootModel(); }
        public static ItemTransforms func_181682_g(BlockModel m) { return m.getTransforms(); }
    }

    public static final class BlockModelStatics {
        public static BlockModel func_178307_a(java.io.Reader json) { return BlockModel.fromStream(json); }
        public static BlockModel func_178294_a(String json) { return BlockModel.fromString(json); }
        /** checkModelHierarchy */
        public static void func_178312_b(Map<ResourceLocation, BlockModel> all) { all.values().forEach(m -> m.resolveParents(all::get)); }
    }

    public static final class OfDefinition {
        public static boolean func_188000_b(BlockModelDefinition d, String name) { return d.hasVariant(name); }
        public static MultiVariant func_188004_c(BlockModelDefinition d, String name) { return d.getVariant(name); }
        public static Set<MultiVariant> func_188003_a(BlockModelDefinition d) { return d.getMultiVariants(); }
        public static boolean func_188002_b(BlockModelDefinition d) { return d.isMultiPart(); }
        public static MultiPart func_188001_c(BlockModelDefinition d) { return d.getMultiPart(); }
    }

    public static final class DefinitionStatics {
        public static BlockModelDefinition func_178331_a(java.io.Reader json) { return BlockModelDefinition.fromStream(new BlockModelDefinition.Context(), json); }
    }

    public static final class OfVariants {
        public static List<?> func_188114_a(MultiVariant v) { return v.getVariants(); }
    }

    public static final class OfMultiPart {
        public static List<?> func_188136_a(MultiPart p) { return p.getSelectors(); }
        public static Set<MultiVariant> func_188137_b(MultiPart p) { return p.getMultiVariants(); }
    }

    public static final class OfCondition {
        public static Predicate<BlockState> func_188118_a(Condition c, StateDefinition<Block, BlockState> states) { return c.getPredicate(states); }
    }

    public static final class ConditionStatics {
        public static Condition field_188119_a() { return Condition.TRUE; }
        public static Condition field_188120_b() { return Condition.FALSE; }
    }

    public static final class OfElement {
        /** positionFrom, positionTo, mapFaces, partRotation, shade */
        public static Vector3f field_178241_a(BlockElement e) { return e.from; }
        public static Vector3f field_178239_b(BlockElement e) { return e.to; }
        public static Map<Direction, BlockElementFace> field_178240_c(BlockElement e) { return e.faces; }
        public static BlockElementRotation field_178237_d(BlockElement e) { return e.rotation; }
        public static boolean field_178238_e(BlockElement e) { return e.shade; }
    }

    public static final class OfRotation {
        /** origin, axis, angle, rescale */
        public static Vector3f field_178344_a(BlockElementRotation r) { return r.origin(); }
        public static Direction.Axis field_178342_b(BlockElementRotation r) { return r.axis(); }
        public static float field_178343_c(BlockElementRotation r) { return r.angle(); }
        public static boolean field_178341_d(BlockElementRotation r) { return r.rescale(); }
    }

    public static final class OfFace {
        /** cullFace, tintIndex, texture, blockFaceUV */
        public static Direction field_178244_b(BlockElementFace f) { return f.cullForDirection(); }
        public static int field_178245_c(BlockElementFace f) { return f.tintIndex(); }
        public static String field_178242_d(BlockElementFace f) { return f.texture(); }
        public static BlockFaceUV field_178243_e(BlockElementFace f) { return f.uv(); }
    }

    public static final class FaceStatics {
        public static Direction field_178246_a() { return null; }
    }

    public static final class OfDebug {
        /** render */
        public static void func_190060_a(DebugRenderer.SimpleDebugRenderer r, float partialTicks, long until) {
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> {
                var eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                r.render(pose, buffer, eye.x, eye.y, eye.z);
            });
        }
    }

    public static final class OfPaths {
        /** addPath, renderPathLine */
        public static void func_188289_a(PathfindingRenderer r, int id, Path path, float distance) { r.addPath(id, path, distance); }
        public static void func_190067_a(PathfindingRenderer r, float partialTicks, Path path) {
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> {
                var eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                PathfindingRenderer.renderPathLine(pose, buffer.getBuffer(RenderType.debugLineStrip(6.0D)), path, eye.x, eye.y, eye.z);
            });
        }
    }

    public static final class OfUpdates {
        public static void func_191553_a(NeighborsUpdateRenderer r, long time, BlockPos pos) { r.addUpdate(time, pos); }
    }

    public static final class OfSections {
        /** getDebugInfo, runChunkUploads, updateChunkLater, updateChunkNow */
        public static String func_178504_a(SectionRenderDispatcher d) { return d.getStats(); }
        public static boolean func_178516_a(SectionRenderDispatcher d, long until) {
            boolean any = d.getToUpload() > 0;
            d.uploadAllPendingUploads();
            return any;
        }
        public static boolean func_178507_a(SectionRenderDispatcher d, SectionRenderDispatcher.RenderSection section) {
            section.setDirty(false);
            return true;
        }
        public static boolean func_178505_b(SectionRenderDispatcher d, SectionRenderDispatcher.RenderSection section) {
            section.setDirty(true);
            return true;
        }
        public static boolean func_178509_c(SectionRenderDispatcher d, SectionRenderDispatcher.RenderSection section) { return section.resortTransparency(RenderType.translucent(), d); }
        /** stopChunkUpdates, clearChunkUpdates, hasNoChunkUpdates, hasNoFreeRenderBuilders, stopWorkerThreads */
        public static void func_178514_b(SectionRenderDispatcher d) { d.blockUntilClear(); }
        public static void func_178513_e(SectionRenderDispatcher d) { d.blockUntilClear(); }
        public static boolean func_188247_f(SectionRenderDispatcher d) { return d.isQueueEmpty(); }
        public static boolean func_188248_h(SectionRenderDispatcher d) { return d.getFreeBufferCount() == 0; }
        public static void func_188244_g(SectionRenderDispatcher d) { d.dispose(); }
        public static void func_188264_a(SectionRenderDispatcher d) { d.dispose(); }
    }

    public static final class OfCompiled {
        /** isEmpty, isLayerEmpty, isLayerStarted, getTileEntities, isVisible */
        public static boolean func_178489_a(SectionRenderDispatcher.CompiledSection s) { return s.hasNoRenderableLayers(); }
        public static boolean func_178491_b(SectionRenderDispatcher.CompiledSection s, jp.ngt.mccompat.BlockRenderLayer layer) { return s.isEmpty(type(layer)); }
        public static boolean func_178492_d(SectionRenderDispatcher.CompiledSection s, jp.ngt.mccompat.BlockRenderLayer layer) { return !s.isEmpty(type(layer)); }
        public static List<BlockEntity> func_178485_b(SectionRenderDispatcher.CompiledSection s) { return s.getRenderableBlockEntities(); }
        public static void func_178490_a(SectionRenderDispatcher.CompiledSection s, BlockEntity tile) { s.getRenderableBlockEntities().add(tile); }
        public static boolean func_178495_a(SectionRenderDispatcher.CompiledSection s, Direction from, Direction to) { return s.facesCanSeeEachother(from, to); }

        private static RenderType type(jp.ngt.mccompat.BlockRenderLayer layer) {
            return switch (layer) {
                case SOLID -> RenderType.solid();
                case CUTOUT_MIPPED -> RenderType.cutoutMipped();
                case CUTOUT -> RenderType.cutout();
                case TRANSLUCENT -> RenderType.translucent();
            };
        }
    }

    public static final class CompiledStatics {
        public static Object field_178502_a() { return SectionRenderDispatcher.CompiledSection.UNCOMPILED; }
    }

    public static final class OfVisibility {
        /** setManyVisible, setVisible, setAllVisible, isVisible */
        public static void func_178620_a(VisibilitySet v, Set<Direction> sides) { v.add(sides); }
        public static void func_178619_a(VisibilitySet v, Direction from, Direction to, boolean on) { v.set(from, to, on); }
        public static void func_178618_a(VisibilitySet v, boolean on) { v.setAll(on); }
        public static boolean func_178621_a(VisibilitySet v, Direction from, Direction to) { return v.visibilityBetween(from, to); }
    }

    public static final class OfDigging {
        /** applyColourMultiplier, applyRenderColor */
        public static Object func_70596_a(TerrainParticle p, int x, int y, int z) {
            BlockPos at = new BlockPos(x, y, z);
            return tint(p, Minecraft.getInstance().level.getBlockState(at), at);
        }
        public static Object func_90019_g(TerrainParticle p, int meta) { return p; }

        private static Object tint(TerrainParticle p, BlockState state, BlockPos at) {
            int color = Minecraft.getInstance().getBlockColors().getColor(state, Minecraft.getInstance().level, at, 0);
            if (color != -1) p.setColor(0.6F * (color >> 16 & 255) / 255.0F, 0.6F * (color >> 8 & 255) / 255.0F, 0.6F * (color & 255) / 255.0F);
            return p;
        }
    }

    public static final class OfVector {
        public static double field_181059_a(org.joml.Vector3d v) { return v.x; }
        public static void field_181059_a(org.joml.Vector3d v, double x) { v.x = x; }
        public static double field_181060_b(org.joml.Vector3d v) { return v.y; }
        public static void field_181060_b(org.joml.Vector3d v, double y) { v.y = y; }
        public static double field_181061_c(org.joml.Vector3d v) { return v.z; }
        public static void field_181061_c(org.joml.Vector3d v, double z) { v.z = z; }
    }
}
