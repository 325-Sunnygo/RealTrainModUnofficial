package jp.ngt.ngtlib.renderer.media;

import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.renderer.GL11Facade;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.util.concurrent.CompletableFuture;

/** URL の絵 (1.12.2)。読むのは別のスレッド */
public class Picture extends ImageBase {
    protected final String url;
    protected int textureId = -1;
    private BufferedImage image;
    private CompletableFuture<BufferedImage> loading;

    protected Picture(String par1) {
        this.url = par1;
    }

    public static Picture create(String par1) {
        if (par1.isEmpty()) {
            return null;
        }
        return par1.endsWith(".gif") ? new AnimatedPicture(par1) : new Picture(par1);
    }

    private BufferedImage read() {
        try (var stream = URI.create(this.url).toURL().openStream()) {
            return ImageIO.read(stream);
        } catch (IOException | IllegalArgumentException e) {
            NGTLog.debug("[Picture] %s : %s", this.url, e);
            return null;
        }
    }

    @Override
    public BufferedImage getImage() {
        if (this.loading == null) {
            this.loading = CompletableFuture.supplyAsync(this::read);
        }
        if (this.textureId < 0 && this.loading.isDone()) {
            this.image = this.loading.getNow(null);
            if (this.image != null) {
                this.textureId = upload(this.image);
            }
        }
        return this.image;
    }

    @Override
    public int getTextureId() {
        return this.textureId;
    }

    @Override
    public void exit() {
        if (this.textureId >= 0) {
            GL11Facade.glDeleteTextures(this.textureId);
        }
    }
}
