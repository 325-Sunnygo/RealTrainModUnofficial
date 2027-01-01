package jp.ngt.mccompat.entity;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;

/** 旧 EnumCreatureAttribute */
public enum EnumCreatureAttribute {
    UNDEFINED, UNDEAD, ARTHROPOD, ILLAGER;

    public static EnumCreatureAttribute of(LivingEntity entity) {
        return entity.getType().is(EntityTypeTags.UNDEAD) ? UNDEAD : entity.getType().is(EntityTypeTags.ARTHROPOD) ? ARTHROPOD : entity.getType().is(EntityTypeTags.ILLAGER) ? ILLAGER : UNDEFINED;
    }
}
