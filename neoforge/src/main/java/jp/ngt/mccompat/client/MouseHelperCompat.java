package jp.ngt.mccompat.client;

import net.minecraft.client.Minecraft;
import jp.ngt.mccompat.input.Mouse;

/** MouseHelper */
public class MouseHelperCompat {
    public static final MouseHelperCompat INSTANCE = new MouseHelperCompat();
    /** deltaX, deltaY */
    public int field_74377_a, field_74375_b;

    /** grabMouseCursor, ungrabMouseCursor */
    public void func_74372_a() {
        Minecraft.getInstance().mouseHandler.grabMouse();
        this.field_74377_a = this.field_74375_b = 0;
    }

    public void func_74373_b() { Minecraft.getInstance().mouseHandler.releaseMouse(); }

    /** mouseXYChange */
    public void func_74374_c() {
        this.field_74377_a = Mouse.getDX();
        this.field_74375_b = Mouse.getDY();
    }
}
