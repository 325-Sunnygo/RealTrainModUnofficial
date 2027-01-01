package jp.ngt.ngtlib.util;

import jp.ngt.ngtlib.io.NGTText;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** @分類 と キー=値 の設定ファイル */
public class Config {
    private final Map<String, Map<String, String>> itemMap = new HashMap<>();

    public void load(File file) {
        String category = "";
        for (String line : NGTText.readText(file)) {
            if (line.startsWith("#")) continue;
            if (line.startsWith("@")) {
                category = line.substring(1);
                continue;
            }
            String[] pair = line.split("=");
            if (pair.length == 2 && !category.isEmpty()) this.setProperty(category, pair[0], pair[1]);
        }
    }

    public boolean save(File file) {
        StringBuilder text = new StringBuilder("#NGT_Configuration_File\n");
        this.itemMap.forEach((category, items) -> {
            text.append("\n@").append(category).append("\n");
            items.forEach((key, value) -> text.append(key).append("=").append(value).append("\n"));
        });
        return NGTText.writeToText(file, text.toString());
    }

    /** 無ければ空の文字 */
    public String getProperty(String category, String key) {
        return this.itemMap.getOrDefault(category, Map.of()).getOrDefault(key, "");
    }

    public void setProperty(String category, String key, String value) {
        this.itemMap.computeIfAbsent(category, name -> new HashMap<>()).put(key, value);
    }

    public boolean containsKey(String category, String key) {
        return this.itemMap.getOrDefault(category, Map.of()).containsKey(key);
    }
}
