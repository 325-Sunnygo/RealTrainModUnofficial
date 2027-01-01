package jp.ngt.rtm.entity.train.util;

import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** 編成の一覧の読み書き。ワールドの保存は車両ごとに持つ */
public class FormationData {
    public final String name;

    public FormationData(String name) {
        this.name = name;
    }

    /** 読んだ編成は FormationManager に入る */
    public void readFromNBT(Object nbt) {
        for (Tag tag : NBTTagCompound.unwrap(nbt).getList("Formations", Tag.TAG_COMPOUND)) {
            Formation.readFromNBT(tag, false);
        }
    }

    public void writeToNBT(Object nbt) {
        ListTag list = new ListTag();
        for (Formation formation : FormationManager.getInstance().getFormations().values()) {
            CompoundTag tag = new CompoundTag();
            formation.writeToNBT(tag, false);
            list.add(tag);
        }
        NBTTagCompound.unwrap(nbt).put("Formations", list);
    }
}
