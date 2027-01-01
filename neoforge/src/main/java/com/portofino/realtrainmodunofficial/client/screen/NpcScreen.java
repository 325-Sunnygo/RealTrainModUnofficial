package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.menu.NpcMenu;
import com.portofino.realtrainmodunofficial.network.NpcTradePayload;
import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import com.portofino.realtrainmodunofficial.npc.NpcRegistry;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.entity.npc.Role;
import jp.ngt.rtm.entity.npc.Menu;
import jp.ngt.rtm.entity.npc.MenuEntry;
import jp.ngt.rtm.item.ItemMoney;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** NPC・販売員 */
public class NpcScreen extends RtmContainerScreen<NpcMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/npc.png");
    private static final int ROWS = 7;

    /** ID が届くまで null */
    private EntityNPC npc;

    /** 販売員・買取員だけ */
    private Menu tradeMenu;
    private boolean owner;
    private MenuEntry selected;
    private int selectedCount = 1;
    private int amountMoney;
    private String message = "";
    private boolean showMenu;
    private int page;
    private int selectedRow;
    private final int[] counts = new int[ROWS];
    private final List<Button[]> rows = new ArrayList<>();

    public NpcScreen(NpcMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 224);
    }

    public NpcScreen(Object player, EntityNPC npc) {
        this(new NpcMenu(RtmGuis.NO_MENU, RtmGuis.inventory()), RtmGuis.inventory(), npc.getName());
        this.attach(npc);
    }

    private boolean isTrader() {
        return this.tradeMenu != null;
    }

    private boolean isBuyer() {
        return this.npc.getRole() == Role.BUYER;
    }

    @Override
    protected void init() {
        super.init();
        this.rows.clear();
        if (this.npc == null) {
            return;
        }
        if (this.showMenu) {
            this.initMenuPage();
            return;
        }
        this.addRenderableWidget(new ModelButton(this.leftPos + 68, this.topPos + 63, 0));
        this.addRenderableWidget(new ModelButton(this.leftPos + 26, this.topPos + 63, 1));
        if (this.isTrader()) {
            this.addRenderableWidget(new ItemButton(this.leftPos + 90, this.topPos + 26));
            this.button(85, 49, 40, this.isBuyer() ? "gui.npc.sell" : "gui.npc.buy", true, this::trade);
            this.button(130, 49, 40, "gui.npc.register", this.owner, this::register);
        }
    }

    private Button button(int x, int y, int width, String key, boolean active, Runnable action) {
        Button button = Button.builder(Component.translatable(key), b -> action.run())
            .bounds(this.leftPos + x, this.topPos + y, width, 20).build();
        button.active = active;
        return this.addRenderableWidget(button);
    }

    @Override
    protected void containerTick() {
        if (this.npc != null) {
            return;
        }
        EntityNPC found = this.menu.findNpc(this.minecraft.level);
        if (found == null) {
            return;
        }
        this.attach(found);
        this.rebuildWidgets();
    }

    private void attach(EntityNPC npc) {
        this.npc = npc;
        Role role = Role.getRole(this.npc.getDefinition() == null ? "" : this.npc.getDefinition().getRole());
        if (role == Role.SALESPERSON || role == Role.BUYER) {
            this.tradeMenu = new Menu(this.npc.getMenu(), role, this.npc.registryAccess());
            this.selected = this.tradeMenu.get(0);
            this.owner = this.npc.isOwnedBy(net.minecraft.client.Minecraft.getInstance().player);
            this.updateMoney();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (this.showMenu) {
            this.renderMenuPage(g, mouseX, mouseY, partialTick);
            return;
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        if (this.npc != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, this.leftPos + 26, this.topPos + 8,
                this.leftPos + 75, this.topPos + 78, 30, 0.0625F, mouseX, mouseY, this.npc);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        if (this.npc == null) {
            return;
        }
        this.text(g, this.npc.getModelName(), 90, 8, 0x000000);
        this.text(g, "HP:" + this.npc.getHealth(), 90, 16, 0x000000);
        if (!this.isTrader()) {
            return;
        }
        int price = this.selected == null ? 0 : this.selected.price * this.selectedCount;
        String label;
        if (!this.isBuyer()) {
            label = String.format("￥%d", price - this.amountMoney);
        } else if (this.amountMoney > 0 && price > 0) {
            label = String.format("￥%dx%d=￥%d", price, this.amountMoney / price, this.amountMoney);
        } else {
            label = String.format("￥%d", this.amountMoney);
        }
        this.text(g, label, 115, 32, 0x000000);
        this.text(g, I18n.get(this.message), 83, 72, 0xFF0000);
    }

    private void text(GuiGraphics g, String text, int x, int y, int color) {
        g.drawString(this.font, text, x, y, color, false);
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int button, ClickType type) {
        super.slotClicked(slot, slotId, button, type);
        if (this.isTrader()) {
            this.updateMoney();
        }
    }

    private void updateMoney() {
        if (this.isBuyer()) {
            this.amountMoney = this.menu.countSalePayment(this.tradeMenu);
            this.message = this.amountMoney > 0 ? "gui.npc.push_sell"
                : this.amountMoney == 0 ? "gui.npc.put_item" : "gui.npc.can_not_sell";
        } else {
            this.amountMoney = this.menu.countMoney();
            this.message = this.amountMoney > 0 ? "gui.npc.push_buy" : "gui.npc.put_money";
        }
    }

    private void trade() {
        if (this.isBuyer()) {
            if (this.menu.countSalePayment(this.tradeMenu) <= 0) {
                this.message = "gui.npc.can_not_sell";
                return;
            }
        } else if (this.selected == null || this.menu.countMoney() < this.selected.price * this.selectedCount) {
            this.message = "gui.npc.can_not_buy";
            return;
        }
        PacketDistributor.sendToServer(new NpcTradePayload(NpcTradePayload.TRADE,
            this.tradeMenu.getList().indexOf(this.selected), this.selectedCount, ""));
        this.amountMoney = 0;
    }

    /** 先頭の品物を、入っているお金の額で登録 */
    private void register() {
        ItemStack item = this.menu.getSlot(NpcMenu.NPC_SLOT).getItem();
        int price = this.menu.countMoney();
        if (item.isEmpty() || item.getItem() instanceof ItemMoney) {
            this.message = "gui.npc.reg_no_item";
        } else if (price <= 0) {
            this.message = "gui.npc.reg_no_money";
        } else if (this.isBuyer() && item.getCount() > 1) {
            this.message = "gui.npc.reg_invalid_size";
        } else if (this.tradeMenu.add(new MenuEntry(item.copy(), price))) {
            this.message = "gui.npc.reg_successful";
            this.saveMenu();
        } else {
            this.message = "gui.npc.reg_failed";
        }
    }

    private void saveMenu() {
        PacketDistributor.sendToServer(new NpcTradePayload(NpcTradePayload.SET_MENU, 0, 0,
            this.tradeMenu.toNbtString(this.minecraft.level.registryAccess())));
        if (!this.tradeMenu.getList().contains(this.selected)) {
            this.selected = this.tradeMenu.get(0);
            this.selectedCount = 1;
        }
    }

    private int maxPage() {
        return Math.max(0, (this.tradeMenu.getList().size() - 1) / ROWS);
    }

    private void openPage(int page) {
        this.showMenu = page >= 0;
        this.page = Math.max(0, page);
        this.rebuildWidgets();
    }

    private void initMenuPage() {
        this.button(this.imageWidth / 2 - 20, this.imageHeight - 25, 40, "gui.npc.close", true, () -> {
            MenuEntry entry = this.tradeMenu.get(this.page * ROWS + this.selectedRow);
            if (entry != null && this.counts[this.selectedRow] > 0) {
                this.selected = entry;
                this.selectedCount = this.counts[this.selectedRow];
            }
            this.openPage(-1);
            this.updateMoney();
        });
        this.button(this.imageWidth - 70, 5, 20, "<", true, () -> {
            if (this.page > 0) {
                this.openPage(this.page - 1);
            }
        });
        this.button(this.imageWidth - 25, 5, 20, ">", true, () -> {
            if (this.page < this.maxPage()) {
                this.openPage(this.page + 1);
            }
        });
        this.button(5, 5, 40, "gui.npc.import", this.owner, this::importMenu);
        this.button(50, 5, 40, "gui.npc.export", this.owner, this::exportMenu);

        List<MenuEntry> list = this.tradeMenu.getList();
        for (int i = 0; i < ROWS; i++) {
            this.counts[i] = 0;
            int index = this.page * ROWS + i;
            if (index >= list.size()) {
                continue;
            }
            int row = i;
            int y = 30 + i * 24;
            this.rows.add(new Button[]{
                this.button(5, y, 20, "X", this.owner, () -> {
                    this.tradeMenu.remove(index);
                    this.saveMenu();
                    this.openPage(Math.min(this.page, this.maxPage()));
                }),
                this.button(this.imageWidth - 60, y, 20, "-", true, () -> this.changeCount(row, -1)),
                this.button(this.imageWidth - 25, y, 20, "+", true, () -> this.changeCount(row, 1))
            });
        }
        this.selectRow(0);
    }

    private void changeCount(int row, int step) {
        this.counts[row] += step;
        this.selectRow(row);
    }

    /** 個数を決められるのは 1 品だけ */
    private void selectRow(int row) {
        this.selectedRow = row;
        for (int i = 0; i < this.rows.size(); i++) {
            boolean usable = i == row || this.counts[row] <= 0;
            this.rows.get(i)[1].active = usable && this.counts[i] > 0;
            this.rows.get(i)[2].active = usable && this.counts[i] < this.tradeMenu.get(this.page * ROWS + i).maxCount;
        }
    }

    private void renderMenuPage(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        g.pose().pushPose();
        g.pose().translate(this.leftPos, this.topPos, 0.0F);
        g.fill(0, 0, this.imageWidth, this.imageHeight, 0xFFE0E0E0);
        this.text(g, this.page + "/" + this.maxPage(), this.imageWidth - 45, 10, 0x000000);
        for (int i = 0; i < this.rows.size(); i++) {
            int y = 35 + i * 24;
            MenuEntry entry = this.tradeMenu.get(this.page * ROWS + i);
            g.renderItem(entry.item, 27, y - 3);
            g.renderItemDecorations(this.font, entry.item, 27, y - 3);
            this.text(g, entry.item.getHoverName().getString(), 50, y - 5, 0x000000);
            this.text(g, String.format("￥%d", entry.price), 50, y + 5, 0x000000);
            this.text(g, String.valueOf(this.counts[i]), this.imageWidth - 35, y, 0x000000);
        }
        g.pose().popPose();
        for (Renderable widget : this.renderables) {
            widget.render(g, mouseX, mouseY, partialTick);
        }
    }

    /** 隠れている枠は触れない */
    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return !this.showMenu && super.isHovering(x, y, width, height, mouseX, mouseY);
    }

    private static String chooseFile(boolean save) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer filter = stack.mallocPointer(1);
            filter.put(stack.UTF8("*.json")).flip();
            return save ? TinyFileDialogs.tinyfd_saveFileDialog("Export", "menu.json", filter, "JSON")
                : TinyFileDialogs.tinyfd_openFileDialog("Import", "", filter, "JSON", false);
        }
    }

    private void importMenu() {
        String path = chooseFile(false);
        if (path == null) {
            return;
        }
        try {
            this.tradeMenu.init(Files.readString(Path.of(path)), this.npc.getRole(), this.minecraft.level.registryAccess());
            this.saveMenu();
            this.openPage(0);
        } catch (IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NPC] menu import failed: " + e);
        }
    }

    private void exportMenu() {
        String path = chooseFile(true);
        if (path == null) {
            return;
        }
        try {
            Files.writeString(Path.of(path), this.tradeMenu.toNbtString(this.minecraft.level.registryAccess()));
        } catch (IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NPC] menu export failed: " + e);
        }
    }

    /** モデルの切り替え */
    private final class ModelButton extends Button {
        private final int type;

        ModelButton(int x, int y, int type) {
            super(x, y, 10, 15, Component.empty(), b -> NpcScreen.this.changeModel(type == 0 ? 1 : -1), DEFAULT_NARRATION);
            this.type = type;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            g.blit(TEXTURE, this.getX(), this.getY(), this.isHovered() ? 192 : 176, this.type * 16, 10, 15);
        }
    }

    private void changeModel(int step) {
        List<NpcDefinition> models = NpcRegistry.getAll();
        if (!models.isEmpty()) {
            int index = Math.max(0, models.indexOf(this.npc.getDefinition())) + step;
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, Math.floorMod(index, models.size()));
        }
    }

    /** 選んでいる品物 */
    private final class ItemButton extends Button {
        ItemButton(int x, int y) {
            super(x, y, 20, 20, Component.empty(), b -> NpcScreen.this.openPage(0), DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(g, mouseX, mouseY, partialTick);
            MenuEntry entry = NpcScreen.this.selected;
            if (entry != null) {
                ItemStack stack = entry.item.copyWithCount(entry.item.getCount() * NpcScreen.this.selectedCount);
                g.renderItem(stack, this.getX() + 2, this.getY() + 2);
                g.renderItemDecorations(NpcScreen.this.font, stack, this.getX() + 2, this.getY() + 2);
            }
        }
    }
}
