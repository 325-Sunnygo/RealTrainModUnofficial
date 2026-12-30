package jp.ngt.rtm.modelpack.state;

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/** jp.ngt.rtm.modelpack.state.ResourceState */
public class ResourceState {
    /** ResourceState.color value 16777215 (0xFFFFFF = */
    public int color = 16777215;

    /** public script state.dataMap directly */
    public DataMap dataMap = new DataMap();
    private Supplier<String> nameSupplier;

    /** ResourceState.getResourceSet return ModelSet */
    private final Supplier<? extends jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> resourceSetSupplier;

    /** ResourceState.exclusionParts: name */
    public final Set<String> exclusionParts = ConcurrentHashMap.newKeySet();

    public ResourceState(Supplier<String> nameSupplier) {
        this(nameSupplier, () -> null);
    }

    public ResourceState(Supplier<String> nameSupplier,
                         Supplier<? extends jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> resourceSetSupplier) {
        this.nameSupplier = nameSupplier;
        this.resourceSetSupplier = resourceSetSupplier == null ? () -> null : resourceSetSupplier;
    }

    /** owner: 値の同期先になるエンティティかブロック */
    public ResourceState(Object owner, Supplier<String> nameSupplier,
                         Supplier<? extends jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> resourceSetSupplier) {
        this(nameSupplier, resourceSetSupplier);
        this.dataMap.setEntity(owner);
    }

    public net.minecraft.nbt.CompoundTag writeToNBT() {
        return this.writeToNBT(false);
    }

    /** all: 保存しない値も含める */
    public net.minecraft.nbt.CompoundTag writeToNBT(boolean all) {
        net.minecraft.nbt.CompoundTag tag = this.dataMap.writeToNBT(all);
        tag.putInt("Color", this.color);
        if (this.customName != null && !this.customName.isEmpty()) {
            tag.putString("CustomName", this.customName);
        }
        if (!this.exclusionParts.isEmpty()) {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            for (String part : this.exclusionParts) {
                list.add(net.minecraft.nbt.StringTag.valueOf(part));
            }
            tag.put("ExclusionParts", list);
        }
        return tag;
    }

    public void writeToNBT(Object nbtObj) {
        net.minecraft.nbt.CompoundTag target = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbtObj);
        if (target != null) {
            target.merge(this.writeToNBT());
        }
    }

    public void readFromNBT(net.minecraft.nbt.CompoundTag tag) {
        if (tag != null && !tag.isEmpty()) {
            this.dataMap.readFromNBT(tag.contains("DataMap") ? tag.getCompound("DataMap") : tag);
            if (tag.contains("Color")) {
                this.color = tag.getInt("Color");
            }
            if (tag.contains("CustomName")) {
                this.customName = tag.getString("CustomName");
            }
            if (tag.contains("ExclusionParts", net.minecraft.nbt.Tag.TAG_LIST)) {
                this.exclusionParts.clear();
                net.minecraft.nbt.ListTag list = tag.getList("ExclusionParts", net.minecraft.nbt.Tag.TAG_STRING);
                for (int i = 0; i < list.size(); i++) {
                    this.exclusionParts.add(normalize(list.getString(i)));
                }
            }
        }
    }

    public void readFromNBT(Object nbtObj) {
        net.minecraft.nbt.CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbtObj);
        if (tag != null) {
            this.readFromNBT(tag);
        }
    }

    public DataMap getDataMap() {
        return this.dataMap;
    }

    /** getArg: DataMap key=(Type)value,... */
    public String getArg() {
        return this.dataMap.getArg();
    }

    /** setArg: string DataMap */
    public void setArg(String arg, boolean overwrite) {
        this.dataMap.setArg(arg, overwrite);
    }

    /** ResourceState.getResourceSet compatibility */
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getResourceSet() {
        return this.resourceSetSupplier.get();
    }

    public String getResourceName() {
        return this.nameSupplier.get();
    }

    /** ResourceState.name (model ) */
    private String customName;

    /** getName: model */
    public String getName() {
        if (this.customName != null && !this.customName.isEmpty()) {
            return this.customName;
        }
        return this.getResourceName();
    }

    /** setName: "no_name" */
    public void setName(String name) {
        this.customName = (name == null || name.isEmpty()) ? "no_name" : name;
    }

    /** ResourceState.addExclusionParts */
    public void addExclusionParts(String... names) {
        if (names == null) {
            return;
        }
        for (String name : names) {
            if (name != null && !name.isBlank()) {
                this.exclusionParts.add(normalize(name));
            }
        }
    }

    /** ResourceState.removeExclusionParts */
    public void removeExclusionParts(String... names) {
        if (names == null) {
            return;
        }
        for (String name : names) {
            if (name != null && !name.isBlank()) {
                this.exclusionParts.remove(normalize(name));
            }
        }
    }

    public void clearExclusionParts() {
        this.exclusionParts.clear();
    }

    
    public Set<String> getExclusionParts() {
        return this.exclusionParts;
    }

    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    /** (1.12.2) */
    public int version = jp.ngt.rtm.RTMCore.BUILD_NO;

    /** (1.12.2) モデル名を差し替える。持ち主側が決めている名前より優先する */
    public void setResourceName(String name) {
        if (name == null || name.isEmpty()) {
            return;
        }
        if (this.dataMap.getEntity() instanceof jp.ngt.rtm.modelpack.IModelSelector selector) {
            selector.setModelName(name);
        } else {
            this.nameSupplier = () -> name;
        }
    }
}
