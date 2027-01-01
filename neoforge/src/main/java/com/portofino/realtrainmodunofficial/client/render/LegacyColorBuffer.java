package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;

/** glColor を頂点色に掛ける */
public final class LegacyColorBuffer {
    private LegacyColorBuffer() {}
    static VertexConsumer applyTint(MultiBufferSource source, VertexConsumer target) {
        if (source instanceof EngineBuffers engine) return applyTint(engine.outside(), target);
        if (!(source instanceof Tinted t)) return target;
        VertexConsumer inner = applyTint(t.source, target);
        return new Tinted(ignored -> inner, t.red, t.green, t.blue, t.alpha).getBuffer(null);
    }
    public static MultiBufferSource tint(MultiBufferSource source,float red,float green,float blue,float alpha) {
        if(red==1 && green==1 && blue==1 && alpha==1) return source;
        return new Tinted(source,red,green,blue,alpha);
    }
    private record Tinted(MultiBufferSource source,float red,float green,float blue,float alpha) implements MultiBufferSource {
        public VertexConsumer getBuffer(net.minecraft.client.renderer.RenderType type) {return new VertexConsumer() {
            final VertexConsumer delegate=source.getBuffer(type);
            public VertexConsumer addVertex(float x,float y,float z) { delegate.addVertex(x,y,z); return this; }
            public VertexConsumer setColor(int r,int g,int b,int a) {
                delegate.setColor(channel(r,red),channel(g,green),channel(b,blue),channel(a,alpha)); return this;
            }
            public VertexConsumer setUv(float u,float v) { delegate.setUv(u,v); return this; }
            public VertexConsumer setUv1(int u,int v) { delegate.setUv1(u,v); return this; }
            public VertexConsumer setUv2(int u,int v) { delegate.setUv2(u,v); return this; }
            public VertexConsumer setNormal(float x,float y,float z) { delegate.setNormal(x,y,z); return this; }
        };}
    }
    /** out = {r, g, b, a} (0〜1) */
    public static void modulate(MultiBufferSource source,float red,float green,float blue,float alpha,float[] out) {
        out[0]=red; out[1]=green; out[2]=blue; out[3]=alpha;
        while (true) {
            if (source instanceof EngineBuffers engine) source = engine.outside();
            else if (source instanceof Tinted tint) {
                out[0]=unit(out[0]*tint.red); out[1]=unit(out[1]*tint.green); out[2]=unit(out[2]*tint.blue); out[3]=unit(out[3]*tint.alpha);
                source=tint.source;
            } else return;
        }
    }
    private static float unit(float value) { return Math.max(0F,Math.min(1F,value)); }
    public static int alpha(MultiBufferSource source,int value) {
        if (source instanceof EngineBuffers engine) return alpha(engine.outside(), value);
        return source instanceof Tinted tint?alpha(tint.source,channel(value,tint.alpha)):value;
    }
    public static MultiBufferSource root(MultiBufferSource source) {
        return source instanceof EngineBuffers engine ? root(engine.outside()) : source instanceof Tinted tint ? root(tint.source) : source;
    }
    private static int channel(int value,float multiplier) { return Math.max(0,Math.min(255,Math.round(value*multiplier))); }
}
