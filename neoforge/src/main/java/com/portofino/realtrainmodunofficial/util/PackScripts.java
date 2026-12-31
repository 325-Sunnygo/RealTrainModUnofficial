package com.portofino.realtrainmodunofficial.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

/** パック内のスクリプトを読む */
public final class PackScripts {
    /** Windows の日本語名 */
    private static final Charset WINDOWS_JAPANESE = Charset.forName("MS932");

    private PackScripts() {
    }

    /** 無ければ null */
    public static String read(Path pack, String scriptPath) throws IOException {
        if (Files.isDirectory(pack)) {
            String relative = scriptPath.replace('\\', '/').replaceFirst("^/+", "");
            for (String prefix : new String[]{"", "assets/minecraft/", "assets/minecraft/scripts/"}) {
                Path file = pack.resolve(prefix + relative).normalize();
                if (file.startsWith(pack) && Files.isRegularFile(file)) return PackTextDecoder.readText(file);
                file = pack.resolve((prefix + relative).toLowerCase(Locale.ROOT)).normalize();
                if (file.startsWith(pack) && Files.isRegularFile(file)) return PackTextDecoder.readText(file);
            }
            return null;
        }
        try {
            return read(pack, scriptPath, StandardCharsets.UTF_8);
        } catch (ZipException | IllegalArgumentException e) {
            return read(pack, scriptPath, WINDOWS_JAPANESE);
        }
    }

    private static String read(Path path, String scriptPath, Charset charset) throws IOException {
        String wanted = scriptPath.toLowerCase(Locale.ROOT);
        String fileName = wanted.substring(wanted.lastIndexOf('/') + 1);
        try (ZipFile zip = new ZipFile(path.toFile(), charset)) {
            ZipEntry sameName = null;
            for (Enumeration<? extends ZipEntry> entries = zip.entries(); entries.hasMoreElements(); ) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName().replace('\\', '/').toLowerCase(Locale.ROOT);
                if (matches(name, wanted)) {
                    return read(zip, entry);
                }
                if (sameName == null && matches(name, fileName)) {
                    sameName = entry;
                }
            }
            return sameName == null ? null : read(zip, sameName);
        }
    }

    private static boolean matches(String name, String wanted) {
        return name.equals(wanted) || name.endsWith("/" + wanted);
    }

    private static String read(ZipFile zip, ZipEntry entry) throws IOException {
        try (InputStream in = zip.getInputStream(entry)) {
            return PackTextDecoder.readText(in);
        }
    }
}
