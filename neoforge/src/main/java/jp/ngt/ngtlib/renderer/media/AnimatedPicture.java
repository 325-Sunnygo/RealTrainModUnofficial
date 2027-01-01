package jp.ngt.ngtlib.renderer.media;

import jp.ngt.ngtlib.renderer.GL11Facade;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

/** 動く絵 (1.12.2)。コマごとに 1 度だけ登録する */
public class AnimatedPicture extends Picture {
    private CompletableFuture<GIF> gif;
    private int[] textures;

    protected AnimatedPicture(String par1) {
        super(par1);
    }

    @Override
    public BufferedImage getImage() {
        if (this.gif == null) {
            this.gif = CompletableFuture.supplyAsync(() -> GIF.load(this.url));
        }
        GIF loaded = this.gif.getNow(null);
        if (loaded == null) {
            return null;
        }
        if (this.textures == null) {
            this.textures = new int[loaded.frameNum];
            Arrays.fill(this.textures, -1);
        }
        int index = loaded.getCurrentFrameIndex();
        if (this.textures[index] < 0) {
            this.textures[index] = upload(loaded.getImage(index));
        }
        this.textureId = this.textures[index];
        return loaded.getImage(index);
    }

    @Override
    public void exit() {
        if (this.textures != null) {
            for (int texture : this.textures) {
                if (texture >= 0) {
                    GL11Facade.glDeleteTextures(texture);
                }
            }
        }
    }
}
