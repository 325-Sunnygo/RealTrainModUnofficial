package com.portofino.realtrainmodunofficial.client.signboard.tt;


import javax.annotation.Nullable;

/** 1 駅分の時刻表 */
public final class StationTimeTable {
    private static final int SECONDS_PER_DAY = 86400;

    @Nullable
    public final TimeTable timeTable;
    public final String station;
    public final byte track;
    private final int rowIndex;

    public StationTimeTable(String ttName, String station, int track) {
        this.timeTable = TimeTableManager.INSTANCE.getTimeTable(ttName);
        this.station = station == null ? "" : station;
        this.track = (byte) track;
        Integer row = this.timeTable == null ? null : this.timeTable.stationAxis.get(this.station);
        this.rowIndex = row == null ? -1 : row;
    }

    public static StationTimeTable parse(String setting) {
        String ttName = TimeTableManager.SAMPLE;
        String station = "西京";
        int track = -1;
        if (setting != null) {
            for (String s : setting.split(",")) {
                String t = s.trim();
                int eq = t.indexOf('=');
                if (eq < 0) {
                    continue;
                }
                String key = t.substring(0, eq).trim();
                String value = t.substring(eq + 1).trim();
                switch (key) {
                    case "tt" -> ttName = value;
                    case "station" -> station = value;
                    case "track" -> {
                        try {
                            track = Integer.parseInt(value);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        return new StationTimeTable(ttName, station, track);
    }

    public String getSetting() {
        return "tt=" + (this.timeTable == null ? TimeTableManager.SAMPLE : this.timeTable.fileName) + ",station=" + this.station + ",track=" + this.track;
    }

    public boolean isValid() {
        return timeTable != null && rowIndex >= 0 && rowIndex < timeTable.ttData.length;
    }

    public int getSize() {
        return isValid() ? timeTable.ttData[rowIndex].length : 0;
    }

    public int getMatchTrainIndex(int trackFilter) {
        if (!isValid()) {
            return 0;
        }
        int time = currentTimeOfDaySeconds();
        TimeTable.TTEntry[] row = timeTable.ttData[rowIndex];
        for (int i = 0; i < row.length; i++) {
            TimeTable.TTEntry entry = row[i];
            if (entry == null) {
                continue;
            }
            if (time <= entry.departureTime && (trackFilter < 0 || trackFilter == entry.trackNum)) {
                return i;
            }
        }
        return getSize();
    }

    private int currentTimeOfDaySeconds() {
        if (timeTable != null && timeTable.useRealTime) {
            return (int) (System.currentTimeMillis() / 1000L % SECONDS_PER_DAY);
        }
        // サーバーでは 0 時 (本家)
        var level = jp.ngt.ngtlib.util.NGTUtil.isServer() ? null : jp.ngt.ngtlib.block.BlockUtil.toLevel(jp.ngt.ngtlib.util.NGTUtil.getClientWorld());
        long mcTime = level == null ? 0L : (level.getDayTime() + 6000L) % 24000L;
        return (int) (mcTime * SECONDS_PER_DAY / 24000L);
    }

    public String getData(int trainIndex, int col) {
        if (!isValid()) {
            return "";
        }
        TimeTable.TTEntry[] row = timeTable.ttData[rowIndex];
        if (trainIndex < 0 || trainIndex >= row.length) {
            return "";
        }
        if (col == -1) {
            String[] names = timeTable.trainName;
            return trainIndex < names.length ? names[trainIndex] : "";
        }
        TimeTable.TTEntry entry = row[trainIndex];
        return entry == null ? "" : entry.get(col);
    }
}
