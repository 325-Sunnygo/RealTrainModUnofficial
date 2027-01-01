package jp.ngt.rtm.world.station;

import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.ngtlib.math.AABBInt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/** 駅と、その範囲 */
public class Station {
    protected String name;
    protected final List<AABBInt> partsList = new ArrayList<>();

    public Station() {
        this("");
    }

    public Station(Object world, String name) {
        this(name);
    }

    private Station(String name) {
        this.name = name;
    }

    public void readFromNBT(Object tag) {
        CompoundTag nbt = NBTTagCompound.unwrap(tag);
        this.name = nbt.getString("Name");
        for (Tag entry : nbt.getList("Parts", Tag.TAG_COMPOUND)) {
            CompoundTag part = (CompoundTag) entry;
            this.partsList.add(new AABBInt(part.getInt("MinX"), part.getInt("MinY"), part.getInt("MinZ"),
                part.getInt("MaxX"), part.getInt("MaxY"), part.getInt("MaxZ")));
        }
    }

    public void writeToNBT(Object tag) {
        CompoundTag nbt = NBTTagCompound.unwrap(tag);
        nbt.putString("Name", this.name);
        ListTag parts = new ListTag();
        for (AABBInt box : this.partsList) {
            CompoundTag part = new CompoundTag();
            part.putInt("MinX", box.minX);
            part.putInt("MinY", box.minY);
            part.putInt("MinZ", box.minZ);
            part.putInt("MaxX", box.maxX);
            part.putInt("MaxY", box.maxY);
            part.putInt("MaxZ", box.maxZ);
            parts.add(part);
        }
        nbt.put("Parts", parts);
    }

    public void add(AABBInt aabb) {
        this.partsList.add(aabb);
    }
}
