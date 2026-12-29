package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegistryAliases;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** NeoForge の Registry#addAlias。セーブデータは ResourceLocation で引かれる。 */
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin {
    @ModifyVariable(method = {
            "get(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;",
            "getHolder(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
            "containsKey(Lnet/minecraft/resources/ResourceLocation;)Z"
    }, at = @At("HEAD"), argsOnly = true)
    private ResourceLocation rtmu$resolveAlias(ResourceLocation id) {
        return RegistryAliases.resolve(this, id);
    }
}
