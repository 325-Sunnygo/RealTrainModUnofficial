package jp.ngt.ngtlib.network;

import jp.ngt.mccompat.forge.NbtMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Entity か TileEntity に向けた通信 */
public abstract class PacketCustom extends NbtMessage {
    public PacketCustom() {
    }

    /** target: Entity か TileEntity */
    public PacketCustom(Object target) {
        if (jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(target) instanceof Entity entity) {
            this.data.putInt("EntityId", entity.getId());
        } else if (target instanceof BlockEntity tile) {
            this.data.putInt("PosX", tile.getBlockPos().getX());
            this.data.putInt("PosY", tile.getBlockPos().getY());
            this.data.putInt("PosZ", tile.getBlockPos().getZ());
        } else {
            throw new IllegalArgumentException("Expected Entity or TileEntity");
        }
    }

    public Entity getEntity(Level world) {
        return world == null || !this.forEntity() ? null : world.getEntity(this.data.getInt("EntityId"));
    }

    public BlockEntity getTileEntity(Level world) {
        BlockPos pos = new BlockPos(this.data.getInt("PosX"), this.data.getInt("PosY"), this.data.getInt("PosZ"));
        return world == null || this.forEntity() || !world.isLoaded(pos) ? null : world.getBlockEntity(pos);
    }

    public boolean forEntity() {
        return this.data.contains("EntityId");
    }

    protected Object getTarget(Level world) {
        return this.forEntity() ? this.getEntity(world) : this.getTileEntity(world);
    }
}
