package com.portofino.realtrainmodunofficial.pack;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.neoforged.fml.loading.FMLPaths;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** (README ) */
public final class PackConsent {

    private PackConsent() {
    }

    public enum State { AGREED, DECLINED }

    /** 1 (README display ) */
    public record Pending(String fileName, Path path, String readme) {
    }

    // file → onlykeep
    private static final Map<String, State> DECISIONS = new ConcurrentHashMap<>();
    // file → (README ) display
    private static final Map<String, Pending> PENDING = new ConcurrentHashMap<>();
    // README ( multiple from zip …
    private static final java.util.Set<String> NO_README = ConcurrentHashMap.newKeySet();
    private static volatile boolean loaded;

    private static Path storePath() {
        return FMLPaths.GAMEDIR.get()
                .resolve("config").resolve("realtrainmodunofficial").resolve("pack_consent.txt");
    }

    /** savefile from ( only) */
    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path p = storePath();
        try {
            if (Files.isRegularFile(p)) {
                for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                    String s = line.trim();
                    if (s.isEmpty() || s.startsWith("#")) {
                        continue;
                    }
                    int tab = s.indexOf('\t');
                    if (tab <= 0) {
                        continue;
                    }
                    String state = s.substring(0, tab).trim().toUpperCase(Locale.ROOT);
                    String name = s.substring(tab + 1).trim();
                    if (name.isEmpty()) {
                        continue;
                    }
                    if ("AGREED".equals(state)) {
                        DECISIONS.put(name, State.AGREED);
                    }
                    // DECLINED : persistent specification ( to …
                }
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("[PackConsent] 同意ファイルの読み込みに失敗: {}", e.toString());
        }
    }

    private static synchronized void save() {
        Path p = storePath();
        try {
            Files.createDirectories(p.getParent());
            List<String> lines = new ArrayList<>();
            lines.add("# RTMU pack consent — 1 line per agreed pack. Delete a line to be asked again.");
            // AGREED onlypersistent save next
            DECISIONS.forEach((name, state) -> {
                if (state == State.AGREED) {
                    lines.add(state.name() + "\t" + name);
                }
            });
            Files.write(p, lines, StandardCharsets.UTF_8);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("[PackConsent] 同意ファイルの保存に失敗: {}", e.toString());
        }
    }

    /** zip / README → true … */
    public static boolean isAllowed(Path zip) {
        if (zip == null) {
            return true;
        }
        // dedicatedserver (README UI) apply R…
        if (net.neoforged.fml.loading.FMLEnvironment.dist != net.neoforged.api.distmarker.Dist.CLIENT) {
            return true;
        }
        // ★MOD README check "license" …
        if (isOwnModJar(zip)) {
            return true;
        }
        String name = zip.getFileName().toString();
        // ★ zip model
        if (!name.toLowerCase(java.util.Locale.ROOT).endsWith(".zip")) {
            return true;
        }
        ensureLoaded();
        State decided = DECISIONS.get(name);
        if (decided == State.AGREED) {
            return true;
        }
        if (decided == State.DECLINED) {
            return false;
        }
        if (NO_README.contains(name)) {
            return true;
        }
        // : README unnecessary
        String readme = readReadme(zip);
        if (readme == null) {
            NO_README.add(name);
            return true;
        }
        PENDING.putIfAbsent(name, new Pending(name, zip, readme));
        return false;
    }


    /** MOD jar */
    private static boolean isOwnModJar(Path zip) {
        try {
            return com.portofino.realtrainmodunofficial.BundledPackStore.isOwnModJar(zip);
        } catch (Exception e) {
            // check ( )
            return false;
        }
    }

    /** display list */
    public static List<Pending> getPending() {
        return new ArrayList<>(PENDING.values());
    }

    public static boolean hasPending() {
        return !PENDING.isEmpty();
    }

    /** / list from outer file save reardisplay */
    public static void decide(String fileName, boolean agreed) {
        if (fileName == null || fileName.isEmpty()) {
            return;
        }
        DECISIONS.put(fileName, agreed ? State.AGREED : State.DECLINED);
        PENDING.remove(fileName);
        save();
    }

    /** zip inner README file null */
    private static String readReadme(Path zip) {
        try (ZipFile zf = new ZipFile(zip.toFile())) {
            ZipEntry best = null;
            var entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                if (e.isDirectory()) {
                    continue;
                }
                if (!isReadmeName(e.getName())) {
                    continue;
                }
                // down ( ) README
                if (best == null || depth(e.getName()) < depth(best.getName())) {
                    best = e;
                }
            }
            if (best == null) {
                return null;
            }
            try (InputStream in = zf.getInputStream(best)) {
                byte[] bytes = in.readAllBytes();
                String text = sanitize(decodeText(bytes));
                return text.isBlank() ? null : text;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static int depth(String name) {
        int d = 0;
        for (int i = 0; i < name.length(); i++) {
            if (name.charAt(i) == '/') {
                d++;
            }
        }
        return d;
    }

    private static boolean isReadmeName(String entryName) {
        String n = entryName.substring(entryName.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        if (!(n.endsWith(".txt") || n.endsWith(".md") || n.indexOf('.') < 0)) {
            // (README) otherwise (.png ) exclude
            if (!n.equals("readme")) {
                return false;
            }
        }
        // Comment translated.
        if (n.contains("readme") || n.startsWith("license") || n.contains("terms")) {
            return true;
        }
        // (file )
        String raw = entryName.substring(entryName.lastIndexOf('/') + 1);
        return raw.contains("お読み") || raw.contains("よんで") || raw.contains("読んで")
                || raw.contains("説明") || raw.contains("利用規約") || raw.contains("規約")
                || raw.contains("はじめに") || raw.contains("注意");
    }

    /** README display for file same */
    private static String sanitize(String s) {
        if (s == null) {
            return "";
        }
        // LF (\r ) CRLF/CR \r "CR" display …
        s = s.replace("\r\n", "\n").replace("\r", "\n");
        // "HT" display
        s = s.replace("\t", "    ");
        // outer BOM(U+FEFF) width (U+200B U+200F)
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\n') {
                sb.append(c);
            } else if (c < 0x20) {
                continue; // 制御文字
            } else if (c == '﻿' || (c >= '​' && c <= '‏')) {
                continue; // BOM・ゼロ幅文字
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** README UTF-8 → MS932(CP932) → Shift_JIS … */
    private static String decodeText(byte[] bytes) {
        return com.portofino.realtrainmodunofficial.util.PackTextDecoder.decodeText(bytes);
    }
}
