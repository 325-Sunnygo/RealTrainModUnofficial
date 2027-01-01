package jp.ngt.mccompat.forge;

/** 旧 RenderWorldLastEvent */
@Cancelable
public class RenderWorldLastEvent extends Event {
    public final Object context;
    public final float partialTicks;

    public RenderWorldLastEvent(Object context, float partialTicks) {
        this.context = context;
        this.partialTicks = partialTicks;
    }

    public Object getContext() {
        return this.context;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }
}
