package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.menu.CargoContainerMenu;
import com.portofino.realtrainmodunofficial.network.SelectModelPayload;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.block.tileentity.TileEntityMovingMachine;
import jp.ngt.rtm.block.tileentity.TileEntityStation;
import jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench;
import jp.ngt.rtm.electric.TileEntitySignalConverter;
import jp.ngt.rtm.entity.EntityInstalledObject;
import jp.ngt.rtm.entity.npc.EntityMotorman;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.gui.GuiConvertModel;
import jp.ngt.rtm.gui.GuiPaintTool;
import jp.ngt.rtm.item.ItemInstalledObject.IstlObjType;
import jp.ngt.rtm.item.ItemRailroadSign;
import jp.ngt.rtm.item.ItemInstalledObject;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.item.ItemWithModel;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.modelpack.texture.TextureManager.TexturePropertyType;
import jp.ngt.rtm.rail.TileEntityMarker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/** openGui の番号ごとの画面 (本家 RTMGuiHandler) */
public final class RtmGuis {
    /** サーバーに無い入れ物。触っても何も起きない */
    static final int NO_MENU = -1;

    private RtmGuis() {
    }

    public static void open(int id, Player player, Level level, int x, int y, int z) {
        // 入れ物のある画面はサーバーが開く
        if (id == RTMCore.guiIdFreightCar || id == RTMCore.guiIdItemContainer || id == RTMCore.guiIdNPC || id == RTMCore.guiIdRailItemSettings
                || id == RTMCore.guiIdTrainWorkBench || id == RTMCore.guiIdTicketVendor) {
            return;
        }
        Screen screen = create(id, player, level, x, y, z);
        if (screen != null) {
            Minecraft.getInstance().setScreen(screen);
        }
    }

    /** 相手が違えば null */
    public static Screen create(int id, Player player, Level level, int x, int y, int z) {
        Entity entity = level.getEntity(x);
        BlockPos pos = new BlockPos(x, y, z);
        BlockEntity tile = level.getBlockEntity(pos);
        if (id == RTMCore.guiIdSelectEntityModel) {
            return entity instanceof IModelSelector selector ? new ModelSelectScreen(level, selector) : null;
        } else if (id == RTMCore.guiIdSelectTileEntityModel) {
            return tile instanceof IModelSelector selector ? new ModelSelectScreen(level, selector) : null;
        } else if (id == RTMCore.guiIdSelectItemModel || id == RTMCore.guiIdSelectItemTexture) {
            ItemStack stack = player.getMainHandItem();
            return stack.getItem() instanceof ItemWithModel item ? item(stack, item) : null;
        } else if (id == RTMCore.guiIdRailItemSettings) {
            return player.getMainHandItem().getItem() instanceof ItemRail ? new RailItemScreen(player) : null;
        } else if (id == RTMCore.guiIdMarkerItemSettings) {
            return new MarkerItemScreen();
        } else if (id == RTMCore.guiIdFreightCar) {
            return new HopperScreen(new HopperMenu(NO_MENU, inventory()), inventory(), Component.literal("Inventory_FreightCar"));
        } else if (id == RTMCore.guiIdItemContainer) {
            return new ContainerScreen(new CargoContainerMenu(NO_MENU, inventory()), inventory(),
                Component.translatable("entity.realtrainmodunofficial.rtm_container"));
        } else if (id == RTMCore.guiIdSelectTexture || id == RTMCore.guiIdSelectTileEntityTexture) {
            return tile instanceof InstalledObjectBlockEntity object && TexturePropertyType.of(object.getCategory()) != null ? new SelectTextureScreen(object) : null;
        } else if (id == RTMCore.guiIdTrainControlPanel) {
            return entity instanceof EntityTrainBase train && player.getVehicle() == train ? new RtmTrainControlScreen(train) : null;
        } else if (id == RTMCore.guiIdTrainWorkBench) {
            return tile instanceof TileEntityTrainWorkBench bench ? new WorkBenchScreen(inventory(), level, bench, player.getAbilities().instabuild) : null;
        } else if (id == RTMCore.guiIdSignalConverter) {
            return tile instanceof TileEntitySignalConverter converter ? new SignalConverterScreen(converter) : null;
        } else if (id == RTMCore.guiIdTicketVendor) {
            return new TicketVendorScreen(inventory(), tile);
        } else if (id == RTMCore.guiIdStation) {
            return tile instanceof TileEntityStation station ? new StationCoreScreen(station) : null;
        } else if (id == RTMCore.guiIdPaintTool) {
            return entity instanceof Player painter ? new GuiPaintTool(painter) : null;
        } else if (id == RTMCore.guiIdMovingMachine) {
            return tile instanceof TileEntityMovingMachine machine ? new MovingMachineScreen(machine) : null;
        } else if (id == RTMCore.guiIdNPC) {
            return entity instanceof EntityNPC npc ? new NpcScreen(player, npc) : null;
        } else if (id == RTMCore.guiIdMotorman) {
            return entity instanceof EntityMotorman motorman ? MotormanScreen.getGui(motorman) : null;
        } else if (id == RTMCore.guiIdRailMarker) {
            return tile instanceof TileEntityMarker marker ? new RailMarkerScreen(marker) : null;
        } else if (id == RTMCore.guiIdSpeaker) {
            return new SpeakerScreen(pos);
        } else if (id == RTMCore.guiIdCamera) {
            return new CameraScreen();
        } else if (id == RTMCore.guiIdChangeOffset) {
            return tile instanceof InstalledObjectBlockEntity object ? new ChangeOffsetScreen(object) : null;
        } else if (id == RTMCore.guiIdDataForm) {
            return y >= 0 ? tile instanceof InstalledObjectBlockEntity object && object.getDataFormConfig() != null ? new MachineConfigScreen(object) : null
                : entity instanceof EntityInstalledObject object && form(object.getModelId()) ? new MachineConfigScreen(object) : null;
        } else if (id == RTMCore.guiIdSignboard) {
            return tile instanceof InstalledObjectBlockEntity object ? new SignboardScreen(object) : null;
        } else if (id == RTMCore.guiIdConvertModel) {
            return new GuiConvertModel(player);
        } else if (id == RTMCore.guiIdDecoration) {
            return new DecorationEditScreen(player);
        }
        return null;
    }

    /** アイテムの選択画面。画像の物は画像の一覧 */
    public static Screen item(ItemStack stack, IModelSelector selector) {
        InstalledObjectCategory category = stack.getItem() instanceof ItemRailroadSign ? InstalledObjectCategory.RAILROAD_SIGN
            : stack.getItem() instanceof ItemInstalledObject ? IstlObjType.getType(LegacyItemForms.damage(stack)).category : null;
        return category != null && TexturePropertyType.of(category) != null
            ? new SelectTextureScreen(Component.empty(), category, InstalledObjectRegistry.getByCategory(category),
                id -> PacketDistributor.sendToServer(new SelectModelPayload(id)))
            : new ModelSelectScreen(Minecraft.getInstance().level, selector);
    }

    private static boolean form(String model) {
        var definition = InstalledObjectRegistry.getById(model);
        return definition != null && definition.getCustomForm() != null;
    }

    static Inventory inventory() {
        return Minecraft.getInstance().player.getInventory();
    }
}
