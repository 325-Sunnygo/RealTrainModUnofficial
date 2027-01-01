package jp.ngt.ngtlib.protection;

import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** 鍵の一覧。保存の形は本家と同じ */
public class ProtectionData extends SavedData {
    private final Map<String, NBTTagCompound> protectedObjs = new HashMap<>();

    public ProtectionData() {
    }

    public ProtectionData(String name) {
    }

    static ProtectionData load(CompoundTag nbt, HolderLookup.Provider registries) {
        ProtectionData data = new ProtectionData();
        for (Tag element : nbt.getList("Objects", Tag.TAG_COMPOUND)) {
            CompoundTag object = (CompoundTag) element;
            data.protectedObjs.put(object.getString("ObjName"), new NBTTagCompound(object));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.protectedObjs.forEach((name, object) -> {
            CompoundTag tag = object.tag.copy();
            tag.putString("ObjName", name);
            list.add(tag);
        });
        nbt.put("Objects", list);
        return nbt;
    }

    public boolean hasObject(String id) {
        return this.protectedObjs.containsKey(id);
    }

    public NBTTagCompound getObject(String id) {
        return this.protectedObjs.get(id);
    }

    public void setObject(String id, Object data) {
        this.protectedObjs.put(id, new NBTTagCompound(NBTTagCompound.unwrap(data)));
        this.setDirty();
    }

    public void removeObject(String id) {
        this.protectedObjs.remove(id);
        this.setDirty();
    }

    public Map<String, NBTTagCompound> getDatas() {
        return this.protectedObjs;
    }
}
