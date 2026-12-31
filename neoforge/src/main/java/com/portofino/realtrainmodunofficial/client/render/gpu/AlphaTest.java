package com.portofino.realtrainmodunofficial.client.render.gpu;

/** RTM が使うアルファテスト */
enum AlphaTest {
    NONE(7),
    OPAQUE(4),
    GLASS(3),
    CUTOUT(6),
    OTHER(-1);

    static final int LOW = 1, MIDDLE = 2, FULL = 4;
    final int passing;

    AlphaTest(int passing) { this.passing = passing; }

    boolean classifies() { return this == OPAQUE || this == GLASS || this == CUTOUT; }
    boolean rejects(int texels) { return (texels & passing) == 0; }
    /** 全部通るので discard が要らない */
    boolean accepts(int texels) { return (texels & ~passing) == 0; }
}
