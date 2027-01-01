package jp.ngt.ngtlib.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;

import java.nio.IntBuffer;

/** ブロックの絵を 1 枚にした物 */
final class BlockAtlas {
    record Size(int getWidth, int getHeight) {
    }

    private BlockAtlas() {
    }

    private static TextureAtlas atlas() {
        return Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
    }

    /** 石の絵が全体のどれだけかで分かる */
    static Size size() {
        TextureAtlasSprite stone = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.STONE.defaultBlockState());
        SpriteContents contents = stone.contents();
        return new Size(Math.round(contents.width() / (stone.getU1() - stone.getU0())), Math.round(contents.height() / (stone.getV1() - stone.getV0())));
    }

    static IntBuffer pixels(int width, int height) {
        IntBuffer pixels = IntBuffer.allocate(width * height);
        Size size = size();
        try (NativeImage image = new NativeImage(size.getWidth(), size.getHeight(), false)) {
            atlas().bind();
            image.downloadTexture(0, false);
            for (int y = 0; y < Math.min(height, size.getHeight()); y++) {
                for (int x = 0; x < Math.min(width, size.getWidth()); x++) {
                    pixels.put(y * width + x, net.minecraft.util.FastColor.ABGR32.fromArgb32(image.getPixelRGBA(x, y)));
                }
            }
        }
        return pixels;
    }
}
