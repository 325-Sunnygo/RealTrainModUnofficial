package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.client.render.gpu.Extent;

/** 置いた物 1 つの、描画の記憶。描く側だけが書く */
public final class Drawn {
    final Extent extent = new Extent();
    Tape tape;
    /** 最後に調べた回 (Placed) */
    int pass;

    /** 形か置き方が変わった */
    public void reset() {
        extent.reset();
        tape = null;
    }
}
