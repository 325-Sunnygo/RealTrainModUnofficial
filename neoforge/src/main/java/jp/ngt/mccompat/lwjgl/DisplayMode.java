package jp.ngt.mccompat.lwjgl;

/** LWJGL 2 の DisplayMode */
public record DisplayMode(int width, int height, int bits, int frequency) {
    public DisplayMode(int width, int height) { this(width, height, 32, 60); }

    public int getWidth() { return this.width; }
    public int getHeight() { return this.height; }
    public int getBitsPerPixel() { return this.bits; }
    public int getFrequency() { return this.frequency; }
    public boolean isFullscreenCapable() { return true; }
}
