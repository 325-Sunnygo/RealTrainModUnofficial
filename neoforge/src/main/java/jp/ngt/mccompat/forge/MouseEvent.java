package jp.ngt.mccompat.forge;

/** 旧 MouseEvent */
@Cancelable
public class MouseEvent extends Event {
    public final int x, y, dx, dy, dwheel, button;
    public final boolean buttonstate;
    public final long nanoseconds = System.nanoTime();

    public MouseEvent(int x, int y, int button, boolean state, int dwheel) {
        this.x = x;
        this.y = y;
        this.dx = 0;
        this.dy = 0;
        this.button = button;
        this.buttonstate = state;
        this.dwheel = dwheel;
    }
}
