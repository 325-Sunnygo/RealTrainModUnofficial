package jp.ngt.ngtlib.renderer.media;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.io.ResourceLocationCustom;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** GIF のコマ (1.12.2) */
public class GIF {
    private static final long INTERVAL = 1000L * 60 * 60;

    protected final List<BufferedImage> images = new ArrayList<>();
    protected int width, height;
    protected int frameNum;
    /** 1 コマの長さ (ms) */
    protected int frameRate;

    private GIF() {
    }

    /** URL か assets の中の名前 */
    public static GIF load(String source) {
        try (InputStream stream = source.startsWith("http") ? URI.create(source).toURL().openStream()
                : NGTFileLoader.getInputStream(new ResourceLocationCustom(source))) {
            return stream == null ? null : load(stream);
        } catch (IOException | IllegalArgumentException e) {
            NGTLog.debug("[GIF] %s : %s", source, e);
            return null;
        }
    }

    /** 読めなければ null */
    public static GIF load(InputStream stream) {
        ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
        try (var input = ImageIO.createImageInputStream(stream)) {
            reader.setInput(input);
            int count = reader.getNumImages(true);
            if (count <= 0) {
                return null;
            }
            GIF gif = new GIF();
            BufferedImage canvas = null;
            for (int i = 0; i < count; i++) {
                BufferedImage frame = reader.read(i);
                if (canvas == null) {
                    gif.width = frame.getWidth();
                    gif.height = frame.getHeight();
                    canvas = new BufferedImage(gif.width, gif.height, BufferedImage.TYPE_INT_ARGB);
                }
                int[] offset = offset(reader.getImageMetadata(i));
                Graphics2D graphics = canvas.createGraphics();
                graphics.drawImage(frame, offset[0], offset[1], null);
                graphics.dispose();
                BufferedImage image = new BufferedImage(gif.width, gif.height, BufferedImage.TYPE_INT_ARGB);
                image.setData(canvas.getData());
                gif.images.add(image);
            }
            gif.frameNum = gif.images.size();
            gif.frameRate = Math.max(10, attribute(reader.getImageMetadata(0), "GraphicControlExtension", "delayTime", 50) * 10);
            return gif;
        } catch (IOException | IndexOutOfBoundsException e) {
            NGTLog.debug("[GIF] %s", e);
            return null;
        } finally {
            reader.dispose();
        }
    }

    private static int[] offset(IIOMetadata data) {
        return new int[]{attribute(data, "ImageDescriptor", "imageLeftPosition", 0), attribute(data, "ImageDescriptor", "imageTopPosition", 0)};
    }

    private static int attribute(IIOMetadata data, String node, String name, int missing) {
        var nodes = ((IIOMetadataNode) data.getAsTree(data.getNativeMetadataFormatName())).getElementsByTagName(node);
        String value = nodes.getLength() == 0 ? "" : ((IIOMetadataNode) nodes.item(0)).getAttribute(name);
        return value.isEmpty() ? missing : Integer.parseInt(value);
    }

    public BufferedImage getImage(int index) {
        return this.images.get(index);
    }

    public int getCurrentFrameIndex() {
        return (int) (System.currentTimeMillis() % INTERVAL / this.frameRate) % this.frameNum;
    }
}
