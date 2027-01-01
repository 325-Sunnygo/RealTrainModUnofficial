package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge;
import com.portofino.realtrainmodunofficial.item.InstalledObjectItem;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.ngtlib.item.ItemArgHolderBase.ItemArgHolder;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.modelpack.IModelSelectorWithType;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** モデルを選べるアイテム。引数の無い物は、画面側で手に持っている物 */
public abstract class ItemWithModel extends Item implements IModelSelectorWithType {
    protected ItemWithModel(Properties properties) {
        super(properties);
    }

    /** ModelTrain など。選べない物は空 */
    public String getModelType(Object stack) {
        return "";
    }

    public String getDefaultModelName(Object stack) {
        return "";
    }

    public String getSubType(Object stack) {
        return "";
    }

    /** パック名を除いた名前 */
    public String getModelName(Object stack) {
        String id = LegacyItemStackBridge.getSelectedModelId(ItemStackCompat.unwrap(stack));
        return id.isEmpty() ? this.getDefaultModelName(stack) : id.substring(id.lastIndexOf(':') + 1);
    }

    public void setModelName(Object stack, String name) {
        ItemStack item = ItemStackCompat.unwrap(stack);
        LegacyItemStackBridge.setSelectedModelData(item, this.modelId(item, name), LegacyItemStackBridge.getSelectedDataMap(item));
    }

    /** 名前から保存する ID */
    protected String modelId(ItemStack stack, String name) {
        return name;
    }

    public ResourceState getModelState(Object stack) {
        ResourceState state = new ResourceState(() -> this.getModelName(stack));
        CustomData data = ItemStackCompat.unwrap(stack).get(DataComponents.CUSTOM_DATA);
        if (data != null && data.contains("State")) {
            state.readFromNBT(data.copyTag().getCompound("State"));
        }
        return state;
    }

    public void setModelState(Object stack, Object state) {
        CompoundTag tag = state instanceof ResourceState resource ? resource.writeToNBT() : NBTTagCompound.unwrap(state);
        CustomData.update(DataComponents.CUSTOM_DATA, ItemStackCompat.unwrap(stack), data -> data.put("State", tag));
    }

    /** 置き方や DataMap を持つ物は光る */
    public boolean hasEffect(Object stack, int pass) {
        return hasOffset(stack) || !this.getModelState(stack).getDataMap().getEntries().isEmpty();
    }

    /** customIconTexture。無ければ null */
    public jp.ngt.mccompat.ResourceLocation getCustomIconTexture(Object stack) {
        ModelSetBase<?> set = ModelPackManager.INSTANCE.getModelSet(this.getModelType(stack), this.getModelName(stack));
        return set != null && !set.isDummy() && set.getConfig() instanceof ModelConfig config
            && config.customIconTexture != null && !config.customIconTexture.isEmpty() ? ModelPackManager.INSTANCE.getResource(config.customIconTexture) : null;
    }

    public int getGuiId(Object stack) {
        return RTMCore.guiIdSelectItemModel;
    }

    /** 選択画面 */
    public Object newGuiScreen(ItemArgHolder holder) {
        return jp.ngt.rtm.gui.RTMGuiHandler.INSTANCE.newItemScreen(holder.getItemStack(), new ResourceSelector(holder));
    }

    private ResourceSelector held() {
        return new ResourceSelector(new ItemArgHolder().setPlayer(NGTUtil.getClientPlayer()));
    }

    @Override
    public String getModelType() {
        return this.held().getModelType();
    }

    @Override
    public String getSubType() {
        return this.held().getSubType();
    }

    @Override
    public String getModelName() {
        return this.held().getModelName();
    }

    @Override
    public void setModelName(String name) {
        this.held().setModelName(name);
    }

    @Override
    public ModelSetBase<?> getModelSet() {
        return this.held().getModelSet();
    }

    @Override
    public ResourceState getResourceState() {
        return this.held().getResourceState();
    }

    @Override
    public boolean closeGui(String name, Object state) {
        return this.held().closeGui(name, state);
    }

    /** 1 つのアイテムのモデルを選ぶ */
    public class ResourceSelector implements IModelSelectorWithType {
        private final ItemStack stack;
        private final Player player;

        public ResourceSelector(ItemArgHolder holder) {
            this.stack = holder.getItemStack();
            this.player = holder.getPlayer();
        }

        @Override
        public String getModelType() {
            return ItemWithModel.this.getModelType(this.stack);
        }

        @Override
        public String getSubType() {
            return ItemWithModel.this.getSubType(this.stack);
        }

        @Override
        public String getModelName() {
            return ItemWithModel.this.getModelName(this.stack);
        }

        @Override
        public void setModelName(String name) {
            ItemWithModel.this.setModelName(this.stack, name);
            NGTUtil.sendPacketToServer(this.player, this.stack);
        }

        @Override
        public ModelSetBase<?> getModelSet() {
            return ModelPackManager.INSTANCE.getModelSet(this.getModelType(), this.getModelName());
        }

        @Override
        public ResourceState getResourceState() {
            return ItemWithModel.this.getModelState(this.stack);
        }

        @Override
        public void updateResourceState() {
        }

        /** name: 空なら今のまま */
        @Override
        public boolean closeGui(String name, Object state) {
            if (name != null && !name.isEmpty()) {
                ItemWithModel.this.setModelName(this.stack, name);
            }
            if (state instanceof ResourceState value) {
                LegacyItemStackBridge.setSelectedModelData(this.stack, LegacyItemStackBridge.getSelectedModelId(this.stack),
                    value.getArg(), value.getName(), value.color);
                ItemWithModel.this.setModelState(this.stack, value);
            }
            NGTUtil.sendPacketToServer(this.player, this.stack);
            return true;
        }
    }

    public static boolean hasOffset(Object stack) {
        return InstalledObjectItem.hasOffset(ItemStackCompat.unwrap(stack));
    }

    public static void applyOffsetToTileEntity(Object stack, Object tile) {
        if (tile instanceof InstalledObjectBlockEntity object) {
            InstalledObjectItem.applyOffset(ItemStackCompat.unwrap(stack), object);
        }
    }

    public static void copyOffsetToItemStack(Object tile, Object stack) {
        if (tile instanceof InstalledObjectBlockEntity object) {
            InstalledObjectItem.copyOffset(object, ItemStackCompat.unwrap(stack));
        }
    }
}
