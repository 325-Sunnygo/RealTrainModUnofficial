package jp.ngt.rtm.world.station;

import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.ngtlib.math.AABBInt;
import jp.ngt.rtm.block.tileentity.TileEntityStation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** ワールドの駅の一覧 */
public class StationCollection extends SavedData {
    protected Level worldObj;
    protected final Map<String, Station> stations = new HashMap<>();

    public void setWorld(Object world) {
        this.worldObj = BlockUtil.toLevel(world);
    }

    static StationCollection load(CompoundTag nbt, HolderLookup.Provider registries) {
        StationCollection data = new StationCollection();
        for (Tag entry : nbt.getList("Stations", Tag.TAG_COMPOUND)) {
            Station station = new Station();
            station.readFromNBT(entry);
            data.stations.put(station.name, station);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Station station : this.stations.values()) {
            CompoundTag entry = new CompoundTag();
            station.writeToNBT(entry);
            list.add(entry);
        }
        nbt.put("Stations", list);
        return nbt;
    }

    /** もう駅の中なら false */
    public boolean add(int x, int y, int z) {
        if (this.getStation(x, y, z) != null) {
            return false;
        }
        if (this.worldObj.getBlockEntity(new BlockPos(x, y, z)) instanceof TileEntityStation tile) {
            tile.setName(StationManager.INSTANCE.getNewName());
            Station station = new Station(this.worldObj, tile.getName());
            station.add(new AABBInt(x, y, z, x + tile.width, y + tile.height, z + tile.depth));
            this.stations.put(station.name, station);
            this.setDirty();
        }
        return true;
    }

    public void remove(int x, int y, int z) {
        Object[] found = this.getStation(x, y, z);
        if (found != null) {
            Station station = (Station) found[0];
            station.partsList.remove((AABBInt) found[1]);
            if (station.partsList.isEmpty()) {
                this.stations.remove(station.name);
            }
            this.setDirty();
        }
    }

    /** {Station, AABBInt}。無ければ null */
    public Object[] getStation(int x, int y, int z) {
        AABBInt block = new AABBInt(x, y, z, x + 1, y + 1, z + 1);
        for (Station station : this.stations.values()) {
            for (AABBInt box : station.partsList) {
                if (block.isCollided(box)) {
                    return new Object[]{station, box};
                }
            }
        }
        return null;
    }
}
