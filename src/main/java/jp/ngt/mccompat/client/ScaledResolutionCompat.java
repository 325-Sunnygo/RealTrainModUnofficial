package jp.ngt.mccompat.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

/** net.minecraft.client.gui.ScaledResolution */
public final class ScaledResolutionCompat {
    private final Window window = Minecraft.getInstance().getWindow();

    public ScaledResolutionCompat(Object minecraft) {
    }

    public ScaledResolutionCompat(Object minecraft, int width, int height) {
    }

    /** getScaledWidth / getScaledHeight */
    public int func_78326_a() { return this.window.getGuiScaledWidth(); }

    public int func_78328_b() { return this.window.getGuiScaledHeight(); }

    /** getScaledWidth_double / getScaledHeight_double */
    public double func_78327_c() { return this.window.getWidth() / this.window.getGuiScale(); }

    public double func_78324_d() { return this.window.getHeight() / this.window.getGuiScale(); }

    /** getScaleFactor */
    public int func_78325_e() { return (int) this.window.getGuiScale(); }
}
