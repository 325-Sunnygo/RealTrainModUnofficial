package jp.ngt.ngtlib.io;

import jp.ngt.mccompat.ResourceLocation;

/** 大文字を残す場所の名前 (1.12.2) */
public final class ResourceLocationCustom extends ResourceLocation implements Comparable<ResourceLocation> {
    public ResourceLocationCustom(String name) {
        super(name);
    }

    public ResourceLocationCustom(String domain, String path) {
        super(domain, path);
    }

    @Override
    public int compareTo(ResourceLocation other) {
        int order = this.getResourceDomain().compareTo(other.getResourceDomain());
        return order == 0 ? this.getResourcePath().compareTo(other.getResourcePath()) : order;
    }
}
