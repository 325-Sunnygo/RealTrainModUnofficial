package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** 駅の値 */
public class TileEntityStation extends BlockEntity implements jp.ngt.mccompat.tileentity.LegacyTile {
    private String stationName;
    public int width = 8;
    public int height = 3;
    public int depth = 8;
    public int maxHeight;

    /** 先に作って後から置く */
    public TileEntityStation() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.STATION_CORE.get().defaultBlockState());
    }

    public TileEntityStation(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.STATION.get(), pos, state);
        this.stationName = String.format("default_%d", System.currentTimeMillis());
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        String name = nbt.getString("station_name");
        if (!name.isEmpty()) {
            this.stationName = name;
        }
        if (nbt.contains("Width")) {
            this.width = nbt.getInt("Width");
            this.height = nbt.getInt("Height");
            this.depth = nbt.getInt("Depth");
        }
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putString("station_name", this.stationName);
        nbt.putInt("Width", this.width);
        nbt.putInt("Height", this.height);
        nbt.putInt("Depth", this.depth);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public String getStationName() {
        return this.stationName;
    }

    public void setStationName(String par1) {
        this.stationName = par1 == null ? "" : par1;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public void setData(Object nbt) {
        CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        this.width = tag.getInt("Width");
        this.height = tag.getInt("Height");
        this.depth = tag.getInt("Depth");
        this.setStationName(tag.getString(tag.contains("StationName") ? "StationName" : "station_name"));
    }

    public void checkHeight() {
        if (this.level == null) {
            return;
        }
        BlockPos pos = this.getBlockPos();
        this.maxHeight = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - pos.getY();
    }

    public String getName() {
        return this.getStationName();
    }

    public void setName(String par1) {
        this.setStationName(par1);
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return INFINITE;
    }

    @Override
    public double func_145833_n() {
        return Double.POSITIVE_INFINITY;
    }
}
