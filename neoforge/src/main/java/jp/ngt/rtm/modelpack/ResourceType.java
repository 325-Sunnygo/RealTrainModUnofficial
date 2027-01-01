package jp.ngt.rtm.modelpack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** モデルの種類 (1.12.2)。文字列にすると種類の名前 */
public class ResourceType implements Cloneable, Comparable<ResourceType> {
    private static final Map<String, ResourceType> TYPES = new ConcurrentHashMap<>();

    public final String name;
    public final Class<?> cfgClass;
    public final Class<?> setClass;
    public final boolean hasSubType;
    public ResourceType parent;
    public String subType;
    public String defaultName;
    public boolean useCustomLoading;

    public ResourceType(String name, Class<?> cfgClass, Class<?> setClass, boolean hasSubType) {
        this.name = name;
        this.cfgClass = cfgClass;
        this.setClass = setClass;
        this.hasSubType = hasSubType;
        TYPES.putIfAbsent(name, this);
    }

    /** 無ければ null */
    public static ResourceType find(String name) {
        // 一覧は RTMResource が作る
        return jp.ngt.rtm.RTMResource.TRAIN == null ? null : TYPES.get(name);
    }

    /** 本家の種類を全部 */
    public static java.util.List<ResourceType> all() {
        return jp.ngt.rtm.RTMResource.TRAIN == null ? java.util.List.of() : TYPES.values().stream().sorted().toList();
    }

    public ResourceType setDefault(String name) {
        this.defaultName = name;
        return this;
    }

    public ResourceType setCustomLoading(boolean custom) {
        this.useCustomLoading = custom;
        return this;
    }

    public ResourceType getSubType(String name) {
        ResourceType type = this.clone();
        type.parent = this;
        type.subType = name;
        return type;
    }

    @Override
    public ResourceType clone() {
        try {
            return (ResourceType) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public int compareTo(ResourceType other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return this.name;
    }
}
