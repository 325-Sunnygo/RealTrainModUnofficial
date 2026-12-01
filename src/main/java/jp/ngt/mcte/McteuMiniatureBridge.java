package jp.ngt.mcte;

import jp.ngt.ngtlib.block.BlockSet;
import jp.ngt.ngtlib.block.NGTObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** MCTEUnofficial (com.mattya.mcteunofficial) … */
public final class McteuMiniatureBridge {
    /** MCTEU item register ID */
    private static final String MINIATURE_ITEM_ID = "mcteunofficial:miniature";

    private McteuMiniatureBridge() {
    }

    // --- (MCTEU only
    private static boolean initialized;
    private static boolean available;
    private static Method mGetMiniatureId;   // MiniatureItem.getMiniatureId(ItemStack) -> String
    private static Method mLoadItemData;      // PlacedMiniatureManager.loadItemData(String) -> Mi…
    private static Field fBlocks;             // MiniatureData.blocks : List<BlockEntry>
    private static Field feX, feY, feZ;       // BlockEntry.x / y / z : int
    private static Method mToBlockState;      // BlockEntry.toBlockState() -> BlockState

    // convert NGTObject NBT miniatureId cache (every tick …
    private static final Map<String, Object[]> CACHE = new ConcurrentHashMap<>();

    /** ItemStack MCTEU item (register ID check MCTEU… */
    public static boolean isMiniature(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && MINIATURE_ITEM_ID.equals(id.toString());
    }

    /** MCTEU NGTO Builder NGTObject C… */
    public static CompoundTag getBlocksDataTag(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        net.minecraft.resources.ResourceLocation rid = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String ridStr = rid == null ? "null" : rid.toString();
        boolean mini = MINIATURE_ITEM_ID.equals(ridStr);
        boolean avail = ensureInit();
        if (!mini || !avail) {
            return null;
        }
        try {
            String id = (String) mGetMiniatureId.invoke(null, stack);
            Object data = (id == null || id.isEmpty()) ? null : mLoadItemData.invoke(null, id);
            if (id == null || id.isEmpty() || data == null) {
                return null;
            }
            Object[] cached = CACHE.get(id);
            if (cached != null && cached[0] == data) {
                return (CompoundTag) cached[1];
            }
            CompoundTag tag = convert(data);
            if (tag != null) {
                CACHE.put(id, new Object[]{data, tag});
            }
            return tag;
        } catch (Throwable t) {
            return null;
        }
    }

    /** MCTEU MiniatureData RTMU NGTObject NBT convert … */
    private static CompoundTag convert(Object miniatureData) throws Exception {
        List<?> blocks = (List<?>) fBlocks.get(miniatureData);
        if (blocks == null || blocks.isEmpty()) {
            return null;
        }
        // coordinates 0 (MCTEU min size )
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (Object e : blocks) {
            int x = feX.getInt(e), y = feY.getInt(e), z = feZ.getInt(e);
            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (z < minZ) minZ = z;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
            if (z > maxZ) maxZ = z;
        }
        int w = maxX - minX + 1;
        int h = maxY - minY + 1;
        int d = maxZ - minZ + 1;
        List<BlockSet> sets = new ArrayList<>(blocks.size());
        for (Object e : blocks) {
            BlockState state = (BlockState) mToBlockState.invoke(e);
            if (state == null) {
                continue;
            }
            sets.add(new BlockSet(feX.getInt(e) - minX, feY.getInt(e) - minY, feZ.getInt(e) - minZ, state, null));
        }
        if (sets.isEmpty()) {
            return null;
        }
        NGTObject obj = NGTObject.createNGTO(sets, w, h, d, 0, 0, 0);
        return obj.writeToNBT();
    }

    /** MCTEU class/ (1 ) */
    private static synchronized boolean ensureInit() {
        if (initialized) {
            return available;
        }
        initialized = true;
        try {
            Class<?> itemCls = Class.forName("com.mattya.mcteunofficial.MiniatureItem");
            mGetMiniatureId = itemCls.getMethod("getMiniatureId", ItemStack.class);

            Class<?> mgrCls = Class.forName("com.mattya.mcteunofficial.PlacedMiniatureManager");
            mLoadItemData = mgrCls.getDeclaredMethod("loadItemData", String.class);
            mLoadItemData.setAccessible(true);

            Class<?> dataCls = Class.forName("com.mattya.mcteunofficial.MiniatureData");
            fBlocks = dataCls.getField("blocks");

            Class<?> entryCls = Class.forName("com.mattya.mcteunofficial.MiniatureData$BlockEntry");
            feX = entryCls.getField("x");
            feY = entryCls.getField("y");
            feZ = entryCls.getField("z");
            mToBlockState = entryCls.getMethod("toBlockState");

            available = true;
        } catch (Throwable t) {
            // MCTEU or API change NGTO Builder RTMU front …
            available = false;
        }
        return available;
    }
}
