package jp.ngt.ngtlib.io;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 探した結果。zip ごと、条件ごと */
public class ScanResult {
    private final Map<String, MatchResult> result = new HashMap<>();

    public List<File> asList() {
        List<File> list = new ArrayList<>();
        this.result.values().forEach(match -> list.addAll(match.asList()));
        return list;
    }

    public void add(String container, FileMatcher matcher, File file) {
        this.result.computeIfAbsent(container, key -> new MatchResult()).add(matcher, file);
    }

    public static class MatchResult {
        private final Map<FileMatcher, List<File>> result = new HashMap<>();

        public List<File> asList() {
            List<File> list = new ArrayList<>();
            this.result.values().forEach(list::addAll);
            return list;
        }

        public void add(FileMatcher matcher, File file) {
            List<File> files = this.result.computeIfAbsent(matcher, key -> new ArrayList<>());
            files.add(file);
            NGTFileLoader.log("[NGTFL] Add file : %s (%d)", file.getName(), files.size());
        }
    }
}
