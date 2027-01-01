package com.portofino.realtrainmodunofficial.client.signboard.tt;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.fml.loading.FMLPaths;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 時刻表の一覧 */
public final class TimeTableManager {
    public static final String SAMPLE = "tt_sample.csv";
    public static final TimeTableManager INSTANCE = new TimeTableManager();

    private final Map<String, TimeTable> entries = new ConcurrentHashMap<>();
    private volatile boolean loaded;

    private TimeTableManager() {
    }

    public static Path userDir() {
        return FMLPaths.CONFIGDIR.get().resolve(RealTrainModUnofficial.MODID).resolve("timetable");
    }

    public synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        if (!jp.ngt.ngtlib.util.NGTUtil.isServer() && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            loadFromResources();
        }
        loadFromPacks();
        loadFromUserDir();
        if (entries.isEmpty()) {
        } else {
        }
    }

    private void loadFromResources() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getResourceManager() == null) {
            return;
        }
        try {
            Map<ResourceLocation, Resource> found = mc.getResourceManager()
                    .listResources("timetable", rl -> rl.getPath().toLowerCase(Locale.ROOT).endsWith(".csv"));
            for (Map.Entry<ResourceLocation, Resource> e : found.entrySet()) {
                String name = leaf(e.getKey().getPath());
                try (InputStream in = e.getValue().open()) {
                    put(name, in);
                } catch (Exception ex) {
                    RealTrainModUnofficial.LOGGER.warn("[TTM] failed to read resource {}", e.getKey(), ex);
                }
            }
        } catch (Exception e) {
        }
    }

    private void loadFromPacks() {
        byte[] sample = jp.ngt.ngtlib.io.NGTFileLoader.findAsset("timetable/" + SAMPLE);
        if (sample != null && !entries.containsKey(SAMPLE)) {
            put(SAMPLE, sample);
        }
    }

    private void loadFromUserDir() {
        Path dir = userDir();
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (var stream = Files.list(dir)) {
            for (Path p : (Iterable<Path>) stream::iterator) {
                String name = p.getFileName().toString();
                if (!Files.isRegularFile(p) || !name.toLowerCase(Locale.ROOT).endsWith(".csv")) {
                    continue;
                }
                try {
                    put(name, Files.readAllBytes(p));
                } catch (IOException e) {
                    RealTrainModUnofficial.LOGGER.warn("[TTM] failed to read {}", p, e);
                }
            }
        } catch (IOException e) {
        }
    }

    private void put(String name, byte[] bytes) {
        try {
            entries.put(name, new TimeTable(name, readCsv(bytes)));
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("[TTM] failed to parse {}", name, e);
        }
    }

    private void put(String name, InputStream in) throws IOException {
        put(name, in.readAllBytes());
    }

    private static List<String[]> readCsv(byte[] bytes) throws IOException {
        List<String[]> out = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new java.io.ByteArrayInputStream(bytes), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = r.readLine()) != null) {
                if (first) {
                    if (!line.isEmpty() && line.charAt(0) == '﻿') {
                        line = line.substring(1);
                    }
                    first = false;
                }
                out.add(line.split(","));
            }
        }
        return out;
    }

    private static String leaf(String path) {
        int i = path.lastIndexOf('/');
        return i < 0 ? path : path.substring(i + 1);
    }

    public TimeTable getTimeTable(String name) {
        load();
        TimeTable tt = name == null ? null : entries.get(name);
        return tt != null ? tt : entries.get(SAMPLE);
    }

    public String[] getNames() {
        load();
        return entries.keySet().toArray(new String[0]);
    }

    /** 1.12.2: 列車番号で決めた時刻表 */
    private final Map<String, TimeTable> byTrain = new ConcurrentHashMap<>();

    public void addTTAndTrain(String train, TimeTable timeTable) {
        this.byTrain.put(train, timeTable);
    }

    /** 無ければ見本 */
    public TimeTable getTimeTableByTrainName(String train) {
        load();
        TimeTable known = this.byTrain.get(train);
        return known != null ? known : entries.values().stream().filter(tt -> tt.trainAxis.containsKey(train)).findFirst()
            .orElseGet(() -> entries.get(SAMPLE));
    }
}
