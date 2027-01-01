package jp.ngt.rtm.block.tileentity;

/** 鏡の面。頂点は右下から反時計回り */
public enum MirrorFace {
    YNEG(MirrorVertex.PNN, MirrorVertex.PNP, MirrorVertex.NNP, MirrorVertex.NNN),
    YPOS(MirrorVertex.PPP, MirrorVertex.PPN, MirrorVertex.NPN, MirrorVertex.NPP),
    ZNEG(MirrorVertex.NNN, MirrorVertex.NPN, MirrorVertex.PPN, MirrorVertex.PNN),
    ZPOS(MirrorVertex.PNP, MirrorVertex.PPP, MirrorVertex.NPP, MirrorVertex.NNP),
    XNEG(MirrorVertex.NNP, MirrorVertex.NPP, MirrorVertex.NPN, MirrorVertex.NNN),
    XPOS(MirrorVertex.PNN, MirrorVertex.PPN, MirrorVertex.PPP, MirrorVertex.PNP);

    public final MirrorVertex[] vertices;

    MirrorFace(MirrorVertex... vertices) {
        this.vertices = vertices;
    }

    public static MirrorFace get(int index) {
        return values()[index];
    }

    public enum MirrorVertex {
        NNN(-0.5F, -0.5F, -0.5F),
        NNP(-0.5F, -0.5F, 0.5F),
        NPN(-0.5F, 0.5F, -0.5F),
        PNN(0.5F, -0.5F, -0.5F),
        NPP(-0.5F, 0.5F, 0.5F),
        PNP(0.5F, -0.5F, 0.5F),
        PPN(0.5F, 0.5F, -0.5F),
        PPP(0.5F, 0.5F, 0.5F);

        public final float x;
        public final float y;
        public final float z;

        MirrorVertex(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
