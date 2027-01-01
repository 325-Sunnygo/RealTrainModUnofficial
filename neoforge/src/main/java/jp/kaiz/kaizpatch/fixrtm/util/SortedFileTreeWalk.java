package jp.kaiz.kaizpatch.fixrtm.util;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/** フォルダーの中のファイルを名前の順に */
public final class SortedFileTreeWalk implements Iterable<File> {
    private final File start;

    public SortedFileTreeWalk(File start) {
        this.start = start;
    }

    @Override
    public Iterator<File> iterator() {
        List<File> files = new ArrayList<>();
        collect(this.start, files);
        return files.iterator();
    }

    private static void collect(File file, List<File> files) {
        File[] children = file.listFiles();
        if (children == null) {
            if (file.isFile()) files.add(file);
            return;
        }
        Arrays.sort(children);
        for (File child : children) collect(child, files);
    }
}
