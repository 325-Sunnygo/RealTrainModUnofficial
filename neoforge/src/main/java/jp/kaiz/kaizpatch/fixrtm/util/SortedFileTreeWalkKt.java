package jp.kaiz.kaizpatch.fixrtm.util;

import java.io.File;

public final class SortedFileTreeWalkKt {
    private SortedFileTreeWalkKt() {
    }

    public static SortedFileTreeWalk sortedWalk(File file) {
        return new SortedFileTreeWalk(file);
    }
}
