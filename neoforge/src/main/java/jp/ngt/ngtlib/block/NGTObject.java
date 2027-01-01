package jp.ngt.ngtlib.block;

import com.google.common.collect.HashBiMap;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.mccompat.nbt.NBTTagList;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.util.NGTUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** ブロックのかたまり (.ngto)。並びは x, y, z の順 */
public class NGTObject {
    private static final int MAX_LOADED = 256;
    /** 同じ中身は 1 つにする */
    private static final List<NGTObject> LOADED = new ArrayList<>();

    public interface Visitor {
        void accept(BlockSet set, int x, int y, int z);
    }

    public long objId;
    public HashBiMap<Integer, BlockSet> blockIdMap = HashBiMap.create();
    /** 空気も入る */
    public List<BlockSet> blockList;
    public int xSize, ySize, zSize;
    public int origX, origY, origZ;
    private final ListTag entityList;
    private final int contentHash;
    private int lightValue = -1, version;

    public static NGTObject createNGTO(Object blocks, int w, int h, int d, int x, int y, int z) {
        return createNGTO(blocks, null, w, h, d, x, y, z);
    }

    public static NGTObject createNGTO(Object blocks, Object entities, int w, int h, int d, int x, int y, int z) {
        return createNGTO(NGTUtil.getUniqueId(), blocks, entities, w, h, d, x, y, z);
    }

    public static NGTObject createNGTO(long id, Object blocks, Object entities, int w, int h, int d, int x, int y, int z) {
        ListTag list = entities instanceof NBTTagList tags ? tags.list : entities instanceof ListTag tags ? tags : new ListTag();
        NGTObject made = new NGTObject(id, arrange(blocks, Math.max(w, 1), Math.max(h, 1), Math.max(d, 1)), list, w, h, d, x, y, z);
        synchronized (LOADED) {
            for (int i = LOADED.size() - 1; i >= 0; i--) {
                NGTObject loaded = LOADED.get(i);
                if (loaded.contentHash == made.contentHash && loaded.equals(made)) {
                    LOADED.add(LOADED.remove(i));
                    return loaded;
                }
            }
            LOADED.add(made);
            if (LOADED.size() > MAX_LOADED) LOADED.remove(0);
        }
        return made;
    }

    private NGTObject(long id, List<BlockSet> blocks, ListTag entities, int w, int h, int d, int x, int y, int z) {
        this.objId = id;
        this.blockList = blocks;
        this.entityList = entities;
        this.xSize = Math.max(w, 1);
        this.ySize = Math.max(h, 1);
        this.zSize = Math.max(d, 1);
        this.origX = x;
        this.origY = y;
        this.origZ = z;
        int hash = Objects.hash(this.xSize, this.ySize, this.zSize);
        for (BlockSet set : blocks) hash = 31 * (31 * hash + set.state.hashCode()) + (set.nbt == null ? 0 : set.nbt.hashCode());
        this.contentHash = 31 * hash + entities.hashCode();
    }

    /** 全部に別々の位置があれば位置で、無ければ来た順に並べる */
    private static List<BlockSet> arrange(Object blocks, int w, int h, int d) {
        Collection<?> source = switch (blocks) {
            case null -> List.of();
            case Collection<?> list -> list;
            case Object[] array -> Arrays.asList(array);
            case ScriptObjectMirror array when array.isArray() -> array.values();
            default -> List.of(blocks);
        };
        int size = w * h * d;
        BlockSet[] placed = new BlockSet[size];
        boolean positioned = true;
        for (Object value : source) {
            if (!(value instanceof BlockSet set)) continue;
            if (set.x < 0 || set.y < 0 || set.z < 0 || set.x >= w || set.y >= h || set.z >= d
                || placed[index(set.x, set.y, set.z, h, d)] != null) {
                positioned = false;
                break;
            }
            placed[index(set.x, set.y, set.z, h, d)] = set.asKey();
        }
        if (!positioned) {
            Arrays.fill(placed, null);
            int i = 0;
            for (Object value : source) {
                if (i == size) break;
                placed[i++] = value instanceof BlockSet set ? set : null;
            }
        }
        for (int i = 0; i < size; i++) if (placed[i] == null) placed[i] = BlockSet.AIR;
        return new ArrayList<>(Arrays.asList(placed));
    }

    private static int index(int x, int y, int z, int h, int d) {
        return (x * h + y) * d + z;
    }

    public boolean isValidPos(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < this.xSize && y < this.ySize && z < this.zSize;
    }

    /** 範囲の外は空気 */
    public BlockSet getBlockSet(int x, int y, int z) {
        return this.isValidPos(x, y, z) ? this.blockList.get(index(x, y, z, this.ySize, this.zSize)) : BlockSet.AIR;
    }

    /** 範囲の外か同じ物なら false */
    public boolean setBlockSet(int x, int y, int z, Block block, int meta) {
        if (!this.isValidPos(x, y, z)) return false;
        BlockSet old = this.getBlockSet(x, y, z);
        if (old.block == block && old.metadata == meta) return false;
        this.blockList.set(index(x, y, z, this.ySize, this.zSize), new BlockSet(block, meta));
        this.lightValue = -1;
        this.version++;
        return true;
    }

    /** setBlockSet のたびに増える */
    public int version() {
        return this.version;
    }

    /** 空気は飛ばす */
    public void forEachBlock(Visitor visitor) {
        int i = 0;
        for (int x = 0; x < this.xSize; x++) {
            for (int y = 0; y < this.ySize; y++) {
                for (int z = 0; z < this.zSize; z++) {
                    BlockSet set = this.blockList.get(i++);
                    if (!set.state.isAir()) visitor.accept(set, x, y, z);
                }
            }
        }
    }

    public boolean isEmpty() {
        return this.blockList.stream().allMatch(set -> set.state.isAir());
    }

    public NBTTagList getEntityList() {
        return new NBTTagList(this.entityList);
    }

    /** 光る物の合計 - 光らない物の数 (本家) */
    public int getLightValue() {
        if (this.lightValue < 0) {
            int brightness = 0;
            for (BlockSet set : this.blockList) {
                int light = set.state.getLightEmission();
                brightness += light > 0 ? light : -1;
            }
            this.lightValue = Math.max(0, Math.min(15, brightness));
        }
        return this.lightValue;
    }

    @Override
    public int hashCode() {
        return this.contentHash;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof NGTObject ngto && ngto.xSize == this.xSize && ngto.ySize == this.ySize && ngto.zSize == this.zSize
            && this.blockList.equals(ngto.blockList) && this.entityList.equals(ngto.entityList);
    }

    /** 本家の形。今のブロックの状態も足す */
    public CompoundTag writeToNBT() {
        Map<BlockSet, Integer> ids = new LinkedHashMap<>();
        ids.put(BlockSet.AIR, 0);
        int[] cells = new int[this.blockList.size()];
        CompoundTag extra = new CompoundTag();
        for (int i = 0; i < cells.length; i++) {
            BlockSet set = this.blockList.get(i);
            BlockSet key = set.nbt == null && set.y < 0 ? set : set.setNBT(null);
            Integer id = ids.get(key);
            if (id == null) ids.put(key, id = ids.size());
            cells[i] = id;
            if (set.nbt != null) extra.put(String.valueOf(i), set.nbt);
        }
        CompoundTag data = new CompoundTag();
        if (ids.size() > 255) {
            data.putIntArray("IData", cells);
        } else {
            byte[] bytes = new byte[cells.length];
            for (int i = 0; i < bytes.length; i++) bytes[i] = (byte) (cells[i] - 128);
            data.putByteArray("BData", bytes);
        }
        data.put("NBTs", extra);
        ListTag list = new ListTag();
        ids.forEach((set, id) -> {
            CompoundTag entry = new CompoundTag();
            entry.put("Set", set.save());
            entry.putInt("Id", id);
            list.add(entry);
        });
        data.put("IdList", list);
        data.putInt("SizeX", this.xSize);
        data.putInt("SizeY", this.ySize);
        data.putInt("SizeZ", this.zSize);
        data.putInt("OrigX", this.origX);
        data.putInt("OrigY", this.origY);
        data.putInt("OrigZ", this.origZ);
        data.putLong("ObjId", this.objId);
        data.put("Entities", this.entityList);
        return compress(data);
    }

    private static CompoundTag compress(CompoundTag data) {
        try {
            var out = new ByteArrayOutputStream();
            NbtIo.writeCompressed(data, out);
            CompoundTag tag = new CompoundTag();
            tag.putByteArray("ByteData", out.toByteArray());
            // 開かなくても大きさは見える
            for (String key : new String[]{"SizeX", "SizeY", "SizeZ"}) tag.putInt(key, data.getInt(key));
            return tag;
        } catch (IOException failure) {
            NGTLog.debug("[NGTObject] compress failed: " + failure);
            return data;
        }
    }

    private static CompoundTag decompress(CompoundTag tag) {
        if (!tag.contains("ByteData", Tag.TAG_BYTE_ARRAY)) return tag;
        try {
            return NbtIo.readCompressed(new ByteArrayInputStream(tag.getByteArray("ByteData")), NbtAccounter.unlimitedHeap());
        } catch (IOException failure) {
            NGTLog.debug("[NGTObject] decompress failed: " + failure);
            return tag;
        }
    }

    public static NGTObject readFromNBT(Object nbt) {
        CompoundTag data = decompress(NBTTagCompound.unwrap(nbt));
        int w = Math.max(data.getInt("SizeX"), 1), h = Math.max(data.getInt("SizeY"), 1), d = Math.max(data.getInt("SizeZ"), 1);
        return createNGTO(data.getLong("ObjId"), data.contains("BlocksData") ? readPositions(data) : readCells(data),
            data.getList("Entities", Tag.TAG_COMPOUND), w, h, d, data.getInt("OrigX"), data.getInt("OrigY"), data.getInt("OrigZ"));
    }

    private static List<BlockSet> readCells(CompoundTag data) {
        Map<Integer, BlockSet> sets = new HashMap<>();
        ListTag list = data.getList("IdList", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            sets.put(entry.getInt("Id"), BlockSet.readFromNBT(entry.getCompound("Set")));
        }
        int[] ids = cells(data);
        CompoundTag extra = data.getCompound("NBTs");
        List<BlockSet> blocks = new ArrayList<>(ids.length);
        for (int i = 0; i < ids.length; i++) {
            BlockSet set = sets.getOrDefault(ids[i], BlockSet.AIR);
            String key = String.valueOf(i);
            blocks.add(!extra.isEmpty() && extra.contains(key) ? set.setNBT(extra.getCompound(key)) : set);
        }
        return blocks;
    }

    private static int[] cells(CompoundTag data) {
        if (data.contains("IData")) return data.getIntArray("IData");
        if (data.contains("Blocks")) return data.getIntArray("Blocks");
        byte[] bytes = data.getByteArray("BData");
        int[] ids = new int[bytes.length];
        for (int i = 0; i < ids.length; i++) ids[i] = bytes[i] + 128;
        return ids;
    }

    /** RTMU 1.1.1 までの形 */
    private static List<BlockSet> readPositions(CompoundTag data) {
        List<BlockSet> blocks = new ArrayList<>();
        ListTag list = data.getList("BlocksData", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            blocks.add(new BlockSet(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"),
                NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("State")),
                tag.contains("NBT") ? tag.getCompound("NBT") : null));
        }
        return blocks;
    }

    /** .obj ならポリゴンで書く */
    public void exportToFile(File file) {
        if (jp.ngt.ngtlib.io.FileType.OBJ.match(file)) {
            jp.ngt.ngtlib.renderer.model.VoxelUtil.exportToPolygon(this, file);
            return;
        }
        try {
            NbtIo.write(this.writeToNBT(), file.toPath());
        } catch (IOException failure) {
            NGTLog.debug("[NGTObject] export failed: " + failure);
        }
    }

    /** 1.12.2: モデルは scale ごとのブロックにする */
    public static NGTObject importFromFile(File file, float scale) {
        return jp.ngt.ngtlib.io.FileType.OBJ.match(file) || jp.ngt.ngtlib.io.FileType.MQO.match(file)
            ? jp.ngt.ngtlib.renderer.model.VoxelUtil.importFromPolygon(file, scale) : importFromFile(file);
    }

    public static NGTObject importFromFile(File file) {
        try {
            return read(Files.readAllBytes(file.toPath()));
        } catch (IOException failure) {
            NGTLog.debug("[NGTObject] import failed: " + failure);
            return null;
        }
    }

    public static NGTObject load(InputStream stream) {
        try {
            return read(stream.readAllBytes());
        } catch (IOException failure) {
            NGTLog.debug("[NGTObject] load failed: " + failure);
            return null;
        }
    }

    /** 全体が圧縮された物も読む */
    private static NGTObject read(byte[] bytes) throws IOException {
        CompoundTag tag = bytes.length > 1 && bytes[0] == 31 && bytes[1] == -117
            ? NbtIo.readCompressed(new ByteArrayInputStream(bytes), NbtAccounter.unlimitedHeap())
            : NbtIo.read(new DataInputStream(new ByteArrayInputStream(bytes)), NbtAccounter.unlimitedHeap());
        return readFromNBT(tag);
    }

    /** アイテムの説明 */
    public static void addInformation(List<Object> list, Object nbt, float scale) {
        CompoundTag data = decompress(NBTTagCompound.unwrap(nbt));
        list.add("\u00a77Size : " + data.getInt("SizeX") + " x " + data.getInt("SizeY") + " x " + data.getInt("SizeZ"));
        list.add("\u00a77Scale : " + scale);
    }

    /** 1.12.2: ストラクチャーにする */
    public net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate toTemplate(Object world) {
        var template = new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
        var ngto = new jp.ngt.ngtlib.world.NGTWorld(jp.ngt.ngtlib.block.BlockUtil.toLevel(world), this);
        template.fillFromWorld(ngto, net.minecraft.core.BlockPos.ZERO, new net.minecraft.core.Vec3i(this.xSize, this.ySize, this.zSize), true, null);
        return template;
    }
}
