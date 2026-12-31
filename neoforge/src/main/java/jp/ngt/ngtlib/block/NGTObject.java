package jp.ngt.ngtlib.block;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/** ブロックのかたまり (.ngto) */
public class NGTObject {
    public long objId;
    public List<BlockSet> blockList = new ArrayList<>();
    public int xSize;
    public int ySize;
    public int zSize;
    public int origX;
    public int origY;
    public int origZ;

    private BlockSet[] grid;

    protected NGTObject() {
    }

    public static NGTObject createNGTO(Object blocks, int w, int h, int d, int x, int y, int z) {
        NGTObject obj = new NGTObject();
        obj.objId = jp.ngt.ngtlib.util.NGTUtil.getUniqueId();
        obj.xSize = Math.max(w, 1);
        obj.ySize = Math.max(h, 1);
        obj.zSize = Math.max(d, 1);
        obj.origX = x;
        obj.origY = y;
        obj.origZ = z;
        obj.grid = new BlockSet[obj.xSize * obj.ySize * obj.zSize];
        for (Object o : coerceList(blocks)) {
            if (o instanceof BlockSet set) {
                obj.blockList.add(set);
                obj.put(set);
            }
        }
        return obj;
    }

    private static List<Object> coerceList(Object blocks) {
        List<Object> out = new ArrayList<>();
        if (blocks instanceof List<?> l) {
            out.addAll(l);
        } else if (blocks instanceof Object[] arr) {
            java.util.Collections.addAll(out, arr);
        } else if (blocks != null) {
            out.add(blocks);
        }
        return out;
    }

    private void put(BlockSet set) {
        int x = set.x;
        int y = Math.max(set.y, 0);
        int z = set.z;
        if (x >= 0 && x < xSize && y < ySize && z >= 0 && z < zSize) {
            grid[x + z * xSize + y * xSize * zSize] = set;
        }
    }

    public BlockSet getBlockSet(int x, int y, int z) {
        if (x >= 0 && y >= 0 && z >= 0 && x < xSize && y < ySize && z < zSize) {
            BlockSet set = grid[x + z * xSize + y * xSize * zSize];
            return set != null ? set : BlockSet.AIR;
        }
        return BlockSet.AIR;
    }

    public boolean setBlockSet(int x, int y, int z, net.minecraft.world.level.block.Block block, int meta) {
        if (x < 0 || y < 0 || z < 0 || x >= this.xSize || y >= this.ySize || z >= this.zSize) {
            return false;
        }
        BlockSet old = this.getBlockSet(x, y, z);
        if (old != null && old.block == block && old.metadata == (byte) meta) {
            return false;
        }
        BlockSet set = new BlockSet(x, y, z, block, meta);
        this.grid[x + z * this.xSize + y * this.xSize * this.zSize] = set;
        this.blockList.removeIf(b -> b.x == x && b.y == y && b.z == z);
        this.blockList.add(set);
        this.lightValue = -1;
        return true;
    }

    public java.util.List<Object> getEntityList() {
        return java.util.List.of();
    }

    public int getLightValue() {
        if (this.lightValue < 0) {
            int brightness = 0;
            for (BlockSet set : this.blockList) {
                if (set == null) {
                    continue;
                }
                brightness = Math.max(brightness, set.getState().getLightEmission());
            }
            this.lightValue = brightness;
        }
        return this.lightValue;
    }

    private int lightValue = -1;

    public void exportToFile(java.io.File file) {
        try {
            net.minecraft.nbt.NbtIo.writeCompressed(this.writeToNBT(), file.toPath());
        } catch (java.io.IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NGTObject] export failed: " + e);
        }
    }

    public static NGTObject importFromFile(java.io.File file) {
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
            CompoundTag tag = readNbtBytes(bytes);
            return tag == null ? null : readFromNBT(tag);
        } catch (java.io.IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NGTObject] import failed: " + e);
            return null;
        }
    }

    public static NGTObject load(java.io.InputStream stream) {
        try {
            byte[] bytes = stream.readAllBytes();
            CompoundTag tag = readNbtBytes(bytes);
            return tag == null ? null : readFromNBT(tag);
        } catch (java.io.IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NGTObject] load failed: " + e);
            return null;
        }
    }

    private static CompoundTag readNbtBytes(byte[] bytes) {
        try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.ByteArrayInputStream(bytes))) {
            CompoundTag tag = net.minecraft.nbt.NbtIo.read(in, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            if (tag != null) {
                return tag;
            }
        } catch (java.io.IOException ignored) {
        }
        try (java.io.ByteArrayInputStream bin = new java.io.ByteArrayInputStream(bytes)) {
            return net.minecraft.nbt.NbtIo.readCompressed(bin, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
        } catch (java.io.IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NGTObject] read failed: " + e);
            return null;
        }
    }

    public CompoundTag writeToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("ObjId", this.objId);
        tag.putInt("SizeX", this.xSize);
        tag.putInt("SizeY", this.ySize);
        tag.putInt("SizeZ", this.zSize);
        tag.putInt("OrigX", this.origX);
        tag.putInt("OrigY", this.origY);
        tag.putInt("OrigZ", this.origZ);
        ListTag list = new ListTag();
        for (BlockSet set : this.blockList) {
            list.add(set.writeToVanillaNBT());
        }
        tag.put("BlocksData", list);
        return tag;
    }

    public static NGTObject readFromNBT(CompoundTag tag) {
        CompoundTag data = decompressByteData(tag);
        if (isLegacyFormat(data)) {
            return readLegacyFromNBT(data);
        }
        return readRtmFromNBT(data);
    }

    private static CompoundTag decompressByteData(CompoundTag tag) {
        if (!tag.contains("ByteData", Tag.TAG_BYTE_ARRAY)) {
            return tag;
        }
        byte[] data = tag.getByteArray("ByteData");
        try (java.util.zip.GZIPInputStream in =
                     new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(data))) {
            CompoundTag inner = net.minecraft.nbt.NbtIo.read(
                    new java.io.DataInputStream(in), net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            return inner != null ? inner : tag;
        } catch (java.io.IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NGTObject] decompress failed: " + e);
            return tag;
        }
    }

    private static boolean isLegacyFormat(CompoundTag tag) {
        return tag.contains("IdList") || tag.contains("BData")
                || tag.contains("IData") || tag.contains("Blocks");
    }

    private static NGTObject readLegacyFromNBT(CompoundTag data) {
        NGTObject obj = new NGTObject();
        obj.objId = data.getLong("ObjId");
        obj.xSize = Math.max(data.getInt("SizeX"), 1);
        obj.ySize = Math.max(data.getInt("SizeY"), 1);
        obj.zSize = Math.max(data.getInt("SizeZ"), 1);
        obj.origX = data.getInt("OrigX");
        obj.origY = data.getInt("OrigY");
        obj.origZ = data.getInt("OrigZ");
        obj.grid = new BlockSet[obj.xSize * obj.ySize * obj.zSize];

        java.util.Map<Integer, BlockSet> idMap = new java.util.HashMap<>();
        idMap.put(0, BlockSet.AIR);
        ListTag idList = data.getList("IdList", Tag.TAG_COMPOUND);
        for (int i = 0; i < idList.size(); i++) {
            CompoundTag entry = idList.getCompound(i);
            idMap.put(entry.getInt("Id"), readLegacySet(entry.getCompound("Set")));
        }

        int[] ids = readLegacyCellIds(data);
        if (ids != null) {
            CompoundTag nbts = data.getCompound("NBTs");
            int plane = obj.ySize * obj.zSize;
            for (int i = 0; i < ids.length; i++) {
                BlockSet base = idMap.getOrDefault(ids[i], BlockSet.AIR);
                CompoundTag extra = nbts.contains(String.valueOf(i))
                        ? nbts.getCompound(String.valueOf(i)) : null;
                BlockSet set = extra != null ? base.setNBT(extra) : base;
                if (set.block == net.minecraft.world.level.block.Blocks.AIR) {
                    continue;
                }
                int bx = i / plane;
                int rem = i % plane;
                int by = rem / obj.zSize;
                int bz = rem % obj.zSize;
                BlockSet placed = new BlockSet(bx, by, bz, set.block, set.metadata, set.nbt, set.state);
                obj.blockList.add(placed);
                obj.put(placed);
            }
        }
        return obj;
    }

    private static BlockSet readLegacySet(CompoundTag set) {
        String name = set.getString("Block");
        int meta = set.contains("Meta", Tag.TAG_INT) ? set.getInt("Meta") : set.getByte("Meta");
        net.minecraft.world.level.block.state.BlockState state =
                LegacyBlockStates.toState(name, meta);
        CompoundTag tagData = set.contains("TagData") ? set.getCompound("TagData") : null;
        return new BlockSet(0, -1, 0, state.getBlock(), meta, tagData, state);
    }

    private static int[] readLegacyCellIds(CompoundTag data) {
        if (data.contains("IData", Tag.TAG_INT_ARRAY)) {
            return data.getIntArray("IData");
        }
        if (data.contains("Blocks", Tag.TAG_INT_ARRAY)) {
            return data.getIntArray("Blocks");
        }
        if (!data.contains("BData", Tag.TAG_BYTE_ARRAY)) {
            return null;
        }
        byte[] raw = data.getByteArray("BData");
        int[] ids = new int[raw.length];
        for (int i = 0; i < raw.length; i++) {
            ids[i] = (raw[i] + 128) & 0xFF;
        }
        return ids;
    }

    private static NGTObject readRtmFromNBT(CompoundTag tag) {
        NGTObject obj = new NGTObject();
        obj.objId = tag.getLong("ObjId");
        obj.xSize = Math.max(tag.getInt("SizeX"), 1);
        obj.ySize = Math.max(tag.getInt("SizeY"), 1);
        obj.zSize = Math.max(tag.getInt("SizeZ"), 1);
        obj.origX = tag.getInt("OrigX");
        obj.origY = tag.getInt("OrigY");
        obj.origZ = tag.getInt("OrigZ");
        obj.grid = new BlockSet[obj.xSize * obj.ySize * obj.zSize];
        net.minecraft.core.HolderGetter<net.minecraft.world.level.block.Block> blocks =
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup();
        ListTag list = tag.getList("BlocksData", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            BlockSet set = BlockSet.readFromNBT(list.getCompound(i), blocks);
            obj.blockList.add(set);
            obj.put(set);
        }
        return obj;
    }

    public boolean isValidPos(int x, int y, int z) {
        return x >= 0 && x < this.xSize && y >= 0 && y < this.ySize && z >= 0 && z < this.zSize;
    }
}
