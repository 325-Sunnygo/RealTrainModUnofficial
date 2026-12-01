package jp.ngt.rtm.modelpack.state;

import java.util.Collections;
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
    private final Supplier<String> nameSupplier;

    /** ResourceState.getResourceSet return ModelSet */
    private final Supplier<? extends jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> resourceSetSupplier;

    /** ResourceState.exclusionParts: name */
    private final Set<String> exclusionParts = ConcurrentHashMap.newKeySet();

    public ResourceState(Supplier<String> nameSupplier) {
        this(nameSupplier, () -> null);
    }

    public ResourceState(Supplier<String> nameSupplier,
                         Supplier<? extends jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> resourceSetSupplier) {
        this.nameSupplier = nameSupplier;
        this.resourceSetSupplier = resourceSetSupplier == null ? () -> null : resourceSetSupplier;
    }

    /** DataMap outer from (CarEntity existing save scriptData… */
    public ResourceState(Supplier<String> nameSupplier,
                         Supplier<? extends jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> resourceSetSupplier,
                         DataMap dataMap) {
        this(nameSupplier, resourceSetSupplier);
        if (dataMap != null) {
            this.dataMap = dataMap;
        }
    }

    public net.minecraft.nbt.CompoundTag writeToNBT() {
        return this.dataMap.writeToNBT();
    }

    public void readFromNBT(net.minecraft.nbt.CompoundTag tag) {
        if (tag != null && !tag.isEmpty()) {
            this.dataMap.readFromNBT(tag);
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
        return this.exclusionParts.isEmpty() ? Set.of() : Collections.unmodifiableSet(this.exclusionParts);
    }

    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
