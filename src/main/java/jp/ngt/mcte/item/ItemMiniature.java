package jp.ngt.mcte.item;

import jp.ngt.ngtlib.block.NGTObject;
import net.minecraft.nbt.CompoundTag;

/** MCTE jp.ngt.mcte.item.ItemMiniature static API… */
public final class ItemMiniature {

    public static final String KEY_BLOCKS = "BlocksData";
    public static final String KEY_SCALE = "Scale";
    public static final String KEY_SCALE_LEGACY = "MinimizeRate";
    public static final String KEY_OFFSET_X = "OffsetX";
    public static final String KEY_OFFSET_Y = "OffsetY";
    public static final String KEY_OFFSET_Z = "OffsetZ";
    public static final String KEY_MODE = "Mode";
    public static final String KEY_MB_STATE = "MBState";
    public static final String KEY_LIGHT_LEGACY = "LightValue";

    private ItemMiniature() {
    }

    /** MiniatureMode */
    public enum MiniatureMode {
        /** 1 block */
        MINIATURE,
        /** */
        SCULPTURE,
        /** block decompress ( ) */
        ORIGINAL;

        public int id() {
            return ordinal();
        }

        public static MiniatureMode byId(int id) {
            MiniatureMode[] v = values();
            return id >= 0 && id < v.length ? v[id] : MINIATURE;
        }
    }

    // ---- BlocksData ----

    /** NBT from NGTObject null */
    public static NGTObject getNGTObject(Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag == null) {
            return null;
        }
        // RTMU implementation BlocksData tag down decompress
        CompoundTag data = tag.contains(KEY_BLOCKS) ? tag.getCompound(KEY_BLOCKS) : tag;
        if (!data.contains("Blocks") && !data.contains("SizeX")) {
            return null;
        }
        try {
            return NGTObject.readFromNBT(data);
        } catch (Exception e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[ItemMiniature] NGTObject の読み込みに失敗: " + e);
            return null;
        }
    }

    /** setNGTObject BlocksData stack NBT */
    public static void setNGTObject(NGTObject obj, Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag == null || obj == null) {
            return;
        }
        tag.put(KEY_BLOCKS, obj.writeToNBT());
    }

    public static boolean hasNGTObject(Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag == null) {
            return false;
        }
        return tag.contains(KEY_BLOCKS) || tag.contains("SizeX");
    }

    // ---- Scale ----

    /** getScale MinimizeRate( count ) */
    public static float getScale(Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag == null) {
            return 1.0F;
        }
        if (tag.contains(KEY_SCALE)) {
            return tag.getFloat(KEY_SCALE);
        }
        if (tag.contains(KEY_SCALE_LEGACY)) {
            int i = tag.getInt(KEY_SCALE_LEGACY);
            return 1.0F / (float) Math.max(1, i);
        }
        return 1.0F;
    }

    public static void setScale(float scale, Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag != null) {
            tag.putFloat(KEY_SCALE, scale);
        }
    }

    // ---- Offset ----

    public static float[] getOffset(Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag == null) {
            return new float[3];
        }
        return new float[]{
            tag.getFloat(KEY_OFFSET_X),
            tag.getFloat(KEY_OFFSET_Y),
            tag.getFloat(KEY_OFFSET_Z)
        };
    }

    public static void setOffset(Object nbtLike, float x, float y, float z) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag != null) {
            tag.putFloat(KEY_OFFSET_X, x);
            tag.putFloat(KEY_OFFSET_Y, y);
            tag.putFloat(KEY_OFFSET_Z, z);
        }
    }

    // ---- Mode ----

    public static MiniatureMode getMode(Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        return tag == null ? MiniatureMode.MINIATURE : MiniatureMode.byId(tag.getByte(KEY_MODE));
    }

    public static void setMode(Object nbtLike, MiniatureMode mode) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag != null && mode != null) {
            tag.putByte(KEY_MODE, (byte) mode.id());
        }
    }

    // ---- blockstate ----

    /** MBState.lightValue LightValue */
    public static int getLightValue(Object nbtLike) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag == null) {
            return 0;
        }
        if (tag.contains(KEY_MB_STATE)) {
            return tag.getCompound(KEY_MB_STATE).getByte(KEY_LIGHT_LEGACY);
        }
        return tag.getByte(KEY_LIGHT_LEGACY);
    }

    public static void setLightValue(Object nbtLike, int light) {
        CompoundTag tag = unwrap(nbtLike);
        if (tag == null) {
            return;
        }
        CompoundTag mb = tag.contains(KEY_MB_STATE) ? tag.getCompound(KEY_MB_STATE) : new CompoundTag();
        mb.putByte(KEY_LIGHT_LEGACY, (byte) Math.max(0, Math.min(15, light)));
        tag.put(KEY_MB_STATE, mb);
    }

    private static CompoundTag unwrap(Object nbtLike) {
        if (nbtLike instanceof CompoundTag tag) {
            return tag;
        }
        return jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbtLike);
    }
}
