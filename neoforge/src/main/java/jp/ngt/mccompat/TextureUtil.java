package jp.ngt.mccompat;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import jp.ngt.ngtlib.renderer.GL11Facade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** 旧 TextureUtil。番号ごとに 1 枚の絵を持つ */
public final class TextureUtil {
    private static final int RGB = 6407, RGBA = 6408, BGR = 32992, BGRA = 32993, PACKED_REV = 33639;
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<Integer, Slot> SLOTS = new ConcurrentHashMap<>();

    private record Slot(ResourceLocation name, DynamicTexture texture) {
    }

    private TextureUtil() {
    }

    /** MISSING_TEXTURE, MISSING_TEXTURE_DATA */
    private static final class Missing {
        private static final jp.ngt.mccompat.DynamicTexture TEXTURE = new jp.ngt.mccompat.DynamicTexture(16, 16);

        static {
            int[] data = TEXTURE.func_110565_c();
            for (int i = 0; i < data.length; i++) {
                data[i] = (i / 16 < 8) == (i % 16 < 8) ? 0xFF000000 : 0xFFF800F8;
            }
            TEXTURE.func_110564_a();
        }
    }

    public static jp.ngt.mccompat.DynamicTexture getField_111001_a() { return Missing.TEXTURE; }

    public static int[] getField_110999_b() { return Missing.TEXTURE.func_110565_c(); }

    /** glGenTextures */
    public static int func_110996_a() {
        return NEXT_ID.getAndIncrement();
    }

    /** deleteTexture。記録を描き終えてから消す */
    public static void func_147942_a(int handle) {
        Slot old = SLOTS.remove(handle);
        if (old != null) {
            RenderSystem.recordRenderCall(() -> Minecraft.getInstance().getTextureManager().release(old.name));
        }
    }

    /** allocateTexture */
    public static void func_110991_a(int handle, int width, int height) {
        upload(handle, width, height, new int[width * height]);
    }

    public static void func_180600_a(int handle, int mipmaps, int width, int height) {
        func_110991_a(handle, width, height);
    }

    public static void func_147946_a(int handle, int mipmaps, int width, int height, float anisotropy) {
        func_110991_a(handle, width, height);
    }

    /** uploadTextureImage */
    public static int func_110987_a(int handle, BufferedImage image) {
        if (image != null) {
            upload(handle, image.getWidth(), image.getHeight(), image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth()));
        }
        return handle;
    }

    /** uploadTextureImageAllocate */
    public static int func_110989_a(int handle, BufferedImage image, boolean blur, boolean clamp) {
        func_110987_a(handle, image);
        if (image != null) {
            SLOTS.get(handle).texture.setFilter(blur, false);
        }
        return handle;
    }

    /** uploadTextureImageSub */
    public static int func_110995_a(int handle, BufferedImage image, int x, int y, boolean blur, boolean clamp) {
        uploadSub(handle, x, y, image.getWidth(), image.getHeight(), image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth()));
        return handle;
    }

    /** uploadTexture */
    public static void func_110988_a(int handle, int[] argb, int width, int height) {
        upload(handle, width, height, argb);
    }

    /** uploadTextureMipmap: 今貼っている絵へ */
    public static void func_147955_a(int[][] mipmaps, int width, int height, int x, int y, boolean blur, boolean clamp) {
        uploadSub(GL11Facade.glGetInteger(GL11Facade.GL_TEXTURE_BINDING_2D), x, y, width, height, mipmaps[0]);
    }

    /** bindTexture */
    public static void func_94277_a(int handle) {
        GL11Facade.glBindTexture(GL11Facade.GL_TEXTURE_2D, handle);
    }

    /** generateMipmapData */
    public static int[][] func_147949_a(int levels, int width, int[][] data) {
        int[][] result = Arrays.copyOf(data, levels + 1);
        for (int level = 1, w = width; level <= levels; level++, w /= 2) {
            int[] from = result[level - 1];
            int half = Math.max(w / 2, 1), rows = Math.max(from.length / w / 2, 1);
            int[] to = result[level] = new int[half * rows];
            for (int i = 0; i < to.length; i++) {
                int x = i % half * 2, y = i / half * 2, x1 = Math.min(x + 1, w - 1), y1 = Math.min(y + 1, from.length / w - 1);
                to[i] = blend(from[y * w + x], from[y * w + x1], from[y1 * w + x], from[y1 * w + x1]);
            }
        }
        return result;
    }

    private static int blend(int a, int b, int c, int d) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            result |= ((a >>> shift & 255) + (b >>> shift & 255) + (c >>> shift & 255) + (d >>> shift & 255)) / 4 << shift;
        }
        return result;
    }

    /** processPixelValues: 上下を逆にする */
    public static void func_147953_a(int[] data, int width, int height) {
        int[] row = new int[width];
        for (int y = 0; y < height / 2; y++) {
            int other = (height - 1 - y) * width;
            System.arraycopy(data, y * width, row, 0, width);
            System.arraycopy(data, other, data, y * width, width);
            System.arraycopy(row, 0, data, other, width);
        }
    }

    /** updateAnaglyph, anaglyphColor。赤青の立体視は無い */
    public static int[] func_110985_a(int[] data) { return data; }

    public static int func_177054_c(int color) { return color; }

    /** readImageData, readBufferedImage */
    public static int[] func_110986_a(ResourceManager manager, ResourceLocation name) throws IOException {
        try (InputStream stream = manager.open(name)) {
            BufferedImage image = ImageIO.read(stream);
            return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        }
    }

    public static BufferedImage func_177053_a(InputStream stream) throws IOException {
        try (stream) {
            return ImageIO.read(stream);
        }
    }

    public static ResourceLocation getTexture(int handle) {
        Slot slot = SLOTS.get(handle);
        return slot == null ? null : slot.name;
    }

    public static DynamicTexture nativeTexture(int handle) {
        Slot slot = SLOTS.get(handle);
        return slot == null ? null : slot.texture;
    }

    /** argb を丸ごと */
    public static void upload(int handle, int width, int height, int[] argb) {
        Slot slot = SLOTS.get(handle);
        NativeImage pixels = slot == null ? null : slot.texture.getPixels();
        if (pixels == null || pixels.getWidth() != width || pixels.getHeight() != height) {
            func_147942_a(handle);
            pixels = new NativeImage(NativeImage.Format.RGBA, width, height, true);
            write(pixels, 0, 0, width, height, argb);
            DynamicTexture texture = new DynamicTexture(pixels);
            SLOTS.put(handle, new Slot(Minecraft.getInstance().getTextureManager().register("rtmu_script_tex", texture), texture));
        } else {
            uploadSub(handle, 0, 0, width, height, argb);
        }
    }

    public static void uploadSub(int handle, int x, int y, int width, int height, int[] argb) {
        Slot slot = SLOTS.get(handle);
        if (slot != null && slot.texture.getPixels() != null) {
            write(slot.texture.getPixels(), x, y, width, height, argb);
            if (RenderSystem.isOnRenderThreadOrInit()) {
                slot.texture.upload();
            } else {
                RenderSystem.recordRenderCall(slot.texture::upload);
            }
        }
    }

    private static void write(NativeImage pixels, int left, int top, int width, int height, int[] argb) {
        for (int y = Math.max(0, -top); y < height && top + y < pixels.getHeight(); y++) {
            for (int x = Math.max(0, -left); x < width && left + x < pixels.getWidth(); x++) {
                pixels.setPixelRGBA(left + x, top + y, FastColor.ABGR32.fromArgb32(argb[y * width + x]));
            }
        }
    }

    /** glTexImage2D の中身を argb に */
    public static int[] pixels(Object buffer, int width, int height, int format, int type) {
        int[] argb = new int[width * height];
        switch (buffer) {
            case IntBuffer ints -> {
                for (int i = 0; i < argb.length && i < ints.remaining(); i++) {
                    int value = ints.get(ints.position() + i);
                    argb[i] = format == BGRA ? type == PACKED_REV ? value : Integer.reverseBytes(value) : FastColor.ABGR32.fromArgb32(value);
                }
            }
            case ByteBuffer bytes -> {
                int size = format == RGB || format == BGR ? 3 : format == RGBA || format == BGRA ? 4 : 1;
                for (int i = 0; i < argb.length && (i + 1) * size <= bytes.remaining(); i++) {
                    int at = bytes.position() + i * size, first = bytes.get(at) & 255;
                    int second = size == 1 ? first : bytes.get(at + 1) & 255, third = size == 1 ? first : bytes.get(at + 2) & 255;
                    int alpha = size == 4 ? bytes.get(at + 3) & 255 : 255;
                    argb[i] = format == BGRA || format == BGR ? FastColor.ARGB32.color(alpha, third, second, first) : FastColor.ARGB32.color(alpha, first, second, third);
                }
            }
            case null, default -> { }
        }
        return argb;
    }
}
