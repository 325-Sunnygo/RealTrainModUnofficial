package com.portofino.realtrainmodunofficial.mixin;

import jp.ngt.rtm.entity.util.CollisionHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/** JSON の collisionParts に人が当たる */
@Mixin(Entity.class)
public abstract class ModelCollisionMixin {
    /** 他の mod が書き換えていたら諦める */
    @ModifyVariable(method = "collide", at = @At("STORE"), ordinal = 0, require = 0)
    private List<VoxelShape> rtmu$parts(List<VoxelShape> shapes, Vec3 move) {
        Entity self = (Entity) (Object) this;
        return CollisionHelper.isUsed() ? CollisionHelper.INSTANCE.shapes(self, self.getBoundingBox().expandTowards(move), shapes) : shapes;
    }
}
