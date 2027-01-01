package jp.ngt.rtm.entity.util;

import java.util.ArrayList;
import java.util.List;

/** 当たり判定のある部品 (1.12.2) */
public final class ColParts {
    public final String name;
    public final List<ColFace> faces = new ArrayList<>();

    public ColParts(String par1) {
        this.name = par1;
    }
}
