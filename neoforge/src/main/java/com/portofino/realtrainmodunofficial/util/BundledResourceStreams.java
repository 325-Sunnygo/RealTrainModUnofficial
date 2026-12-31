package com.portofino.realtrainmodunofficial.util;

import java.io.InputStream;
import java.util.Locale;

/** 大文字入りの名前で同梱ファイルを開く */
public final class BundledResourceStreams {
    private BundledResourceStreams() {}
    public static InputStream open(Class<?> owner,String path) {
        InputStream input=owner.getResourceAsStream(path);
        return input!=null?input:owner.getResourceAsStream(path.toLowerCase(Locale.ROOT));
    }
}
