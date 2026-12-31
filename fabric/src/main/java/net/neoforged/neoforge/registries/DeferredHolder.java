package net.neoforged.neoforge.registries;

import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/** 登録済みの物 */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final ResourceLocation id;
    private final T value;

    protected DeferredHolder(ResourceLocation id, T value) {
        this.id = id;
        this.value = value;
    }

    public static <R, T extends R> DeferredHolder<R, T> of(ResourceLocation id, T value) {
        return new DeferredHolder<>(id, value);
    }

    @Override
    public T get() {
        return value;
    }

    public T value() {
        return value;
    }

    public ResourceLocation getId() {
        return id;
    }

    /** 常に true */
    public boolean isBound() {
        return true;
    }

    public net.minecraft.resources.ResourceLocation getKey() {
        return getId();
    }
}
