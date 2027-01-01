package com.portofino.realtrainmodunofficial.client.signboard.tt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** 時刻表 (tt_*.csv) */
public class TimeTable {
    public final String fileName;
    public String name;
    public String description;
    public boolean useRealTime;
    public final Map<Pattern, Integer> textColorMap = new LinkedHashMap<>();
    public TTEntry[][] ttData = new TTEntry[0][];
    public String[] trainName = new String[0];
    /** 列車番号 → 列 */
    public final Map<String, Integer> trainAxis = new LinkedHashMap<>();
    public final Map<String, Integer> stationAxis = new LinkedHashMap<>();
    public final List<String> colNames = new ArrayList<>();

    public TimeTable(String fileName, List<String[]> csv) {
        this.fileName = fileName;
        this.loadCSV(csv);
    }

    /** 1.12.2 */
    public TimeTable(String fileName, String[][] csv) {
        this(fileName, java.util.Arrays.asList(csv));
    }

    private void loadCSV(List<String[]> csv) {
        TTSection section = TTSection.Config;
        int sectionCount = 0;
        int stationRow = 0;
        List<List<String>> idRows = new ArrayList<>();
        Map<String, TTEntry> entryMap = new HashMap<>();

        for (String[] sa : csv) {
            if (sa == null || sa.length == 0) {
                continue;
            }
            String first = sa[0];
            if (first.startsWith("#")) {
                ++sectionCount;
                continue;
            }
            if (first.startsWith("<")) {
                TTSection next = TTSection.get(first);
                if (next != null) {
                    section = next;
                    sectionCount = 0;
                }
                ++sectionCount;
                continue;
            }

            switch (section) {
                case Config -> {
                    if (first.startsWith("name")) {
                        this.name = parseValue(first);
                    } else if (first.startsWith("description")) {
                        this.description = parseValue(first);
                    } else if (first.startsWith("useRealTime")) {
                        this.useRealTime = Boolean.parseBoolean(parseValue(first));
                    }
                }
                case Color -> {
                    String[] kv = first.split("=");
                    if (kv.length >= 2) {
                        try {
                            this.textColorMap.put(Pattern.compile(kv[0]), Integer.decode(kv[1]));
                        } catch (Exception ignored) {
                        }
                    }
                }
                case TimeTable -> {
                    if (sectionCount == 1) {
                        for (int i = 1; i < sa.length; i++) {
                            this.trainAxis.put(sa[i], i - 1);
                        }
                    } else if (sectionCount == 2) {
                        this.trainName = new String[Math.max(0, sa.length - 1)];
                        System.arraycopy(sa, 1, this.trainName, 0, this.trainName.length);
                    } else {
                        this.stationAxis.putIfAbsent(first, stationRow);
                        List<String> ids = new ArrayList<>(sa.length - 1);
                        for (int i = 1; i < sa.length; i++) {
                            ids.add(sa[i]);
                        }
                        idRows.add(ids);
                        ++stationRow;
                    }
                }
                case Entry -> {
                    if (sectionCount == 1) {
                        this.colNames.addAll(java.util.Arrays.asList(sa));
                    } else {
                        try {
                            entryMap.put(first, new TTEntry(this, sa));
                        } catch (NumberFormatException | ArrayIndexOutOfBoundsException ignored) {
                        }
                    }
                }
            }
            ++sectionCount;
        }

        this.ttData = new TTEntry[idRows.size()][];
        for (int i = 0; i < idRows.size(); i++) {
            List<String> ids = idRows.get(i);
            TTEntry[] row = new TTEntry[ids.size()];
            for (int j = 0; j < ids.size(); j++) {
                row[j] = entryMap.get(ids.get(j));
            }
            this.ttData[i] = row;
        }
    }

    private static String parseValue(String s) {
        int i = s.indexOf('=');
        return i < 0 || i + 1 >= s.length() ? "" : s.substring(i + 1);
    }

    public static final class TTEntry {
        public final String[] data;
        public final int arrivalTime;
        public final int departureTime;
        public final byte trackNum;

        public TTEntry(TimeTable table, String[] entry) {
            this.data = entry;
            this.arrivalTime = convertTime(entry[1]);
            this.departureTime = convertTime(entry[2]);
            this.trackNum = Byte.parseByte(entry[3].trim());
        }

        private static int convertTime(String s) {
            String[] sa = s.split(":");
            if (sa.length < 2) {
                throw new NumberFormatException("bad time: " + s);
            }
            int hour = Integer.parseInt(sa[0].trim());
            int minute = Integer.parseInt(sa[1].trim());
            return (hour * 60 + minute) * 60;
        }

        public String get(int col) {
            return col >= 0 && col < data.length ? data[col] : "";
        }
    }

    public enum TTSection {
        Config,
        Color,
        TimeTable,
        Entry;

        public static TTSection get(String s) {
            for (TTSection t : values()) {
                if (s.contains(t.toString())) {
                    return t;
                }
            }
            return null;
        }
    }
}
