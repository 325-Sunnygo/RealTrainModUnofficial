package jp.ngt.ngtlib.protection;

import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.ngtlib.NGTCore;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.item.ItemProtectionKey;
import jp.ngt.ngtlib.network.PacketProtection;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;

/** 鍵で設置物や車両を守る */
public final class ProtectionManager {
    public static final ProtectionManager INSTANCE = new ProtectionManager();
    public static final String DATA_NAME = "ProtectedObjects";
    public static final String KEY_ID = "ID";
    public static final String KEY_UNBREAKABLE = "Unbreakable";
    public static final String KEY_UNEDITABLE = "Uneditable";

    private ProtectionData lockObjs;

    private ProtectionManager() {
    }

    public ProtectionData getLockObj() {
        if (this.lockObjs == null) {
            this.lockObjs = new ProtectionData();
        }
        return this.lockObjs;
    }

    public boolean leftClickBlock(Player player, int x, int y, int z) {
        return this.isLocked(player, getTarget(player.level(), x, y, z), KEY_UNBREAKABLE);
    }

    public boolean rightClickBlock(Player player, int x, int y, int z) {
        return this.rightClickObject(player, getTarget(player.level(), x, y, z));
    }

    public boolean leftClickEntity(Player player, Entity entity) {
        return this.isLocked(player, getTarget(entity), KEY_UNBREAKABLE);
    }

    public boolean rightClickEntity(Player player, Entity entity) {
        return this.rightClickObject(player, getTarget(entity));
    }

    /** true なら操作させない */
    public boolean rightClickObject(Player player, Object target) {
        String key = ItemProtectionKey.getCode(player.getMainHandItem());
        if (target instanceof TileEntityLargeRailBase && player.getMainHandItem().getItem() instanceof TrainItem) {
            return false;
        }
        return key == null ? this.isLocked(player, target, KEY_UNEDITABLE) : this.useKey(player, key, target);
    }

    private boolean useKey(Player player, String code, Object target) {
        if (player.level().isClientSide) {
            return true;
        }
        String name = getObjectName(target);
        if (this.getLockObj().hasObject(name)) {
            if (!this.getLockObj().getObject(name).getString(KEY_ID).equals(code)) {
                NGTLog.sendChatMessage(player, "Invalid key.");
            } else if (!(target instanceof Lockable lockable) || lockable.unlock(player, code)) {
                this.unlockObject(player, name);
                return true;
            }
        } else if (!(target instanceof Lockable lockable) || lockable.lock(player, code)) {
            this.lockObject(player, name, code);
            return true;
        } else {
            NGTLog.sendChatMessage(player, "Unable to lock this object.");
        }
        return false;
    }

    private boolean isLocked(Player player, Object target, String state) {
        String name = getObjectName(target);
        if (!this.getLockObj().hasObject(name) || !this.getLockObj().getObject(name).getBoolean(state)) {
            return false;
        }
        if (!player.level().isClientSide) {
            NGTLog.sendChatMessage(player, "This object is locked. -> %s", name);
        }
        return true;
    }

    private static Object getTarget(Level level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockEntity tile = level.getBlockEntity(pos);
        Object target = tile != null ? tile : level.getBlockState(pos).getBlock();
        if (target instanceof Lockable lockable) {
            target = lockable.getTarget(level, x, y, z);
        }
        return target instanceof BlockEntity || target instanceof Entity ? target : new int[]{x, y, z};
    }

    private static Object getTarget(Entity entity) {
        return entity instanceof Lockable lockable ? lockable.getTarget(entity.level(), 0, -1, 0) : entity;
    }

    private static String getObjectName(Object object) {
        if (object instanceof int[] pos) {
            return "Block:" + pos[0] + "," + pos[1] + "," + pos[2];
        }
        if (object instanceof BlockEntity tile) {
            BlockPos pos = tile.getBlockPos();
            return "TileEntity:" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
        }
        return object instanceof Entity entity ? "Entity:" + entity.getUUID() : "";
    }

    private void lockObject(Player player, String name, String code) {
        CompoundTag nbt = new CompoundTag();
        nbt.putString(KEY_ID, code);
        nbt.putBoolean(KEY_UNBREAKABLE, true);
        nbt.putBoolean(KEY_UNEDITABLE, true);
        this.getLockObj().setObject(name, nbt);
        NGTCore.NETWORK_WRAPPER.sendToAll(new PacketProtection(name, nbt));
        NGTLog.sendChatMessage(player, "Object locked. -> %s", name);
    }

    private void unlockObject(Player player, String name) {
        this.getLockObj().removeObject(name);
        NGTCore.NETWORK_WRAPPER.sendToAll(new PacketProtection(name, new NBTTagCompound()));
        NGTLog.sendChatMessage(player, "Object unlocked. -> %s", name);
    }

    public void loadData(MinecraftServer server) {
        this.lockObjs = server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(ProtectionData::new, ProtectionData::load, DataFixTypes.LEVEL), DATA_NAME);
    }

    /** 前のワールドの物を残さない */
    public void clear() {
        this.lockObjs = null;
    }

    /** 入った人に全部送る */
    public void sendDataToClient() {
        this.getLockObj().getDatas().forEach((name, data) -> NGTCore.NETWORK_WRAPPER.sendToAll(new PacketProtection(name, data)));
    }

    public void receivePacket(String name, NBTTagCompound data) {
        if (data.hasKey(KEY_ID)) {
            this.getLockObj().setObject(name, data);
        } else {
            this.getLockObj().removeObject(name);
        }
    }
}
