package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.network.PacketCustom;
import jp.ngt.ngtlib.util.PermissionManager;
import jp.ngt.rtm.modelpack.DataFormProvider;
import jp.ngt.rtm.modelpack.cfg.DataFormConfig;
import jp.ngt.rtm.modelpack.cfg.DataFormValidator;
import jp.ngt.rtm.modelpack.state.DataEntry;
import jp.ngt.rtm.modelpack.state.DataMap;
import net.minecraft.nbt.CompoundTag;

import java.util.LinkedHashMap;
import java.util.Map;

/** 入力画面の値 */
public class PacketDataForm extends PacketCustom implements IMessageHandler<PacketDataForm, IMessage> {
    private static final double REACH = 8.0D;
    private static final int FLAGS = DataMap.SYNC_FLAG | DataMap.SAVE_FLAG;

    public PacketDataForm() {
    }

    public PacketDataForm(DataFormProvider provider, Map<String, DataEntry<?>> values) {
        super(provider);
        CompoundTag tags = new CompoundTag();
        values.forEach((key, value) -> {
            CompoundTag tag = new CompoundTag();
            value.writeToNBT(tag);
            tags.put(key, tag);
        });
        this.data.put("Values", tags);
    }

    @Override
    public IMessage onMessage(PacketDataForm message, MessageContext ctx) {
        Object target = message.getTarget(ctx.level());
        if (!(target instanceof DataFormProvider provider) || !ctx.canReach(target, REACH)
                || !PermissionManager.INSTANCE.hasPermission(ctx.getServerHandler().player, provider.getDataFormPermission())) {
            return null;
        }
        Map<String, DataEntry<?>> values = new LinkedHashMap<>();
        CompoundTag tags = message.data.getCompound("Values");
        if (tags.size() > DataFormConfig.MAX_FIELDS) {
            return null;
        }
        for (String key : tags.getAllKeys()) {
            CompoundTag tag = tags.getCompound(key);
            DataEntry<?> entry = DataEntry.getEntry(tag.getString("Type"), "", FLAGS);
            if (entry != null) {
                entry.readFromNBT(tag);
                values.put(key, entry);
            }
        }
        var result = DataFormValidator.validate(provider.getDataFormConfig(), values);
        if (!result.isValid()) {
            NGTLog.debug("[RTM] Rejected data form update: " + result.getError());
            return null;
        }
        DataMap map = DataMap.of(target);
        result.getValues().forEach(value -> map.setEntry(value.getKey(), value.getEntry(), FLAGS));
        return null;
    }
}
