package com.portofino.realtrainmodunofficial.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/** zip から要る物だけ読む */
public final class PackZip {
    public static final Charset SHIFT_JIS = Charset.forName("windows-31j");

    /** NAME: 名前だけ, BYTES: 中身も */
    public enum Want { SKIP, NAME, BYTES }

    /** bytes は BYTES の時だけ */
    public record Entry(String name, byte[] bytes) {}

    private PackZip() {
    }

    /** 並び順のまま。名前が UTF-8 で読めなければ Shift_JIS */
    public static List<Entry> scan(Path archive, Function<String, Want> want) throws IOException {
        if (archive.getFileSystem() != FileSystems.getDefault()) {
            try {
                return stream(archive, StandardCharsets.UTF_8, want);
            } catch (IOException | IllegalArgumentException malformed) {
                return stream(archive, SHIFT_JIS, want);
            }
        }
        // 目次だけ見るので、要らない物は展開しない
        try (ZipFile zip = open(archive)) {
            List<Entry> found = new ArrayList<>();
            for (var entries = zip.entries(); entries.hasMoreElements(); ) {
                ZipEntry entry = entries.nextElement();
                Want wanted = entry.isDirectory() ? Want.SKIP : want.apply(entry.getName());
                if (wanted == Want.SKIP) continue;
                try (InputStream in = wanted == Want.BYTES ? zip.getInputStream(entry) : null) {
                    found.add(new Entry(entry.getName(), in == null ? null : in.readAllBytes()));
                }
            }
            return found;
        }
    }

    private static ZipFile open(Path archive) throws IOException {
        try {
            return new ZipFile(archive.toFile());
        } catch (IOException first) {
            try {
                return new ZipFile(archive.toFile(), SHIFT_JIS);
            } catch (IOException ignored) {
                throw first;
            }
        }
    }

    /** jar の中の zip。頭から順に読むしかない */
    private static List<Entry> stream(Path archive, Charset charset, Function<String, Want> want) throws IOException {
        List<Entry> found = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(archive), charset)) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                Want wanted = entry.isDirectory() ? Want.SKIP : want.apply(entry.getName());
                if (wanted != Want.SKIP) found.add(new Entry(entry.getName(), wanted == Want.BYTES ? zip.readAllBytes() : null));
            }
        }
        return found;
    }
}
