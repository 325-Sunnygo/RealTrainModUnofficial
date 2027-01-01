package jp.ngt.ngtlib.util;

import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** NBT とバイト列 (1.12.2) */
public final class NBTUtil {
    private NBTUtil() {
    }

    public static byte[] compress(Object data) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            NbtIo.writeCompressed(NBTTagCompound.unwrap(data), out);
            return out.toByteArray();
        } catch (IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NBTUtil] %s", e);
            return null;
        }
    }

    public static NBTTagCompound decompress(byte[] data) {
        try {
            return new NBTTagCompound(NbtIo.readCompressed(new ByteArrayInputStream(data), NbtAccounter.unlimitedHeap()));
        } catch (IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[NBTUtil] %s", e);
            return null;
        }
    }
}
