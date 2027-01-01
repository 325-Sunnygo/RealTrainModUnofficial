package jp.ngt.rtm.gui;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.menu.CargoContainerMenu;
import com.portofino.realtrainmodunofficial.menu.NpcMenu;
import com.portofino.realtrainmodunofficial.menu.RailItemMenu;
import com.portofino.realtrainmodunofficial.menu.TicketVendorMenu;
import com.portofino.realtrainmodunofficial.menu.WorkBenchMenu;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.block.BlockTrainWorkBench;
import jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.parts.EntityContainer;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.network.PacketNotice;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 番号から画面を開く */
public class RTMGuiHandler {
    public static final RTMGuiHandler INSTANCE = new RTMGuiHandler();

    /** player.openGui。サーバーでは入れ物のある画面だけ */
    public void open(int id, Player player, Level level, int x, int y, int z) {
        if (level.isClientSide()) {
            Client.open(id, player, level, x, y, z);
            return;
        }
        MenuProvider menu = this.getServerGuiElement(id, player, level, x, y, z);
        if (menu != null) {
            player.openMenu(menu);
        } else if (id == RTMCore.guiIdTrainControlPanel && level.getEntity(x) instanceof EntityTrainBase && player.getVehicle() == level.getEntity(x)) {
            RTMCore.NETWORK_WRAPPER.sendTo(new PacketNotice(PacketNotice.Side_CLIENT, "openGui," + id + "," + x + "," + y + "," + z), player);
        }
    }

    /** サーバー側の入れ物。無ければ null */
    public MenuProvider getServerGuiElement(int id, Object player, Object world, int x, int y, int z) {
        Level level = BlockUtil.toLevel(world);
        if (id == RTMCore.guiIdFreightCar) {
            return level.getEntity(x) instanceof EntityTrain train && train.isFreightCar()
                ? menu((menuId, inventory, user) -> new HopperMenu(menuId, inventory, train.cargo), Component.literal("Inventory_FreightCar")) : null;
        }
        if (id == RTMCore.guiIdItemContainer) {
            return level.getEntity(x) instanceof EntityContainer container
                ? menu((menuId, inventory, user) -> new CargoContainerMenu(menuId, inventory, container),
                    Component.translatable("entity.realtrainmodunofficial.rtm_container")) : null;
        }
        if (id == RTMCore.guiIdNPC) {
            return level.getEntity(x) instanceof EntityNPC npc
                ? menu((menuId, inventory, user) -> new NpcMenu(menuId, inventory, npc), npc.getName()) : null;
        }
        if (id == RTMCore.guiIdRailItemSettings) {
            return menu((menuId, inventory, user) -> new RailItemMenu(menuId, inventory), Component.empty());
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockEntity tile = level.getBlockEntity(pos);
        if (id == RTMCore.guiIdTrainWorkBench) {
            return tile instanceof TileEntityTrainWorkBench bench && tile.getBlockState().getBlock() instanceof BlockTrainWorkBench block
                ? menu((menuId, inventory, user) -> new WorkBenchMenu(menuId, inventory, bench, block.railType), block.getName()) : null;
        }
        if (id == RTMCore.guiIdTicketVendor) {
            return tile instanceof InstalledObjectBlockEntity vendor && vendor.getCategory() == InstalledObjectCategory.TICKET_VENDOR
                ? menu((menuId, inventory, user) -> new TicketVendorMenu(menuId, inventory, ContainerLevelAccess.create(level, pos)), Component.empty()) : null;
        }
        return null;
    }

    private static MenuProvider menu(MenuConstructor menu, Component title) {
        return new SimpleMenuProvider(menu, title);
    }

    /** 画面。無ければ null */
    public Object getClientGuiElement(int id, Object player, Object world, int x, int y, int z) {
        return Client.create(id, PlayerCompat.unwrap(player), BlockUtil.toLevel(world), x, y, z);
    }

    /** アイテムの選択画面 */
    public Object newItemScreen(ItemStack stack, IModelSelector selector) {
        return Client.item(stack, selector);
    }

    /** サーバーで読まないように分ける */
    private static final class Client {
        static void open(int id, Player player, Level level, int x, int y, int z) {
            com.portofino.realtrainmodunofficial.client.screen.RtmGuis.open(id, player, level, x, y, z);
        }

        static Object item(ItemStack stack, IModelSelector selector) {
            return com.portofino.realtrainmodunofficial.client.screen.RtmGuis.item(stack, selector);
        }

        static Object create(int id, Player player, Level level, int x, int y, int z) {
            return com.portofino.realtrainmodunofficial.client.screen.RtmGuis.create(id, player, level, x, y, z);
        }
    }
}
