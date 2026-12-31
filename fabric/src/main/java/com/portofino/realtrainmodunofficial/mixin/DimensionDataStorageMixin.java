package com.portofino.realtrainmodunofficial.mixin;

import com.mojang.datafixers.DataFixer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** DataFixTypes が null の保存データを読む */
@Mixin(DimensionDataStorage.class)
public class DimensionDataStorageMixin {

    // 呼ぶのは 4 引数の update
    @Redirect(
        method = "readTagFromDisk",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/datafix/DataFixTypes;update("
                + "Lcom/mojang/datafixers/DataFixer;Lnet/minecraft/nbt/CompoundTag;II)"
                + "Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag rtmu$allowNullDataFixTypes(DataFixTypes type, DataFixer fixer,
                                                   CompoundTag tag, int version, int newVersion) {
        return type == null ? tag : type.update(fixer, tag, version, newVersion);
    }
}
