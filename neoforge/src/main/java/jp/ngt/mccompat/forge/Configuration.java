package jp.ngt.mccompat.forge;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** 旧 Configuration。B:名前=値 の書き方 */
@SuppressWarnings("unused")
public final class Configuration {
    private final File file;
    private final Map<String, Map<String, Property>> categories = new TreeMap<>();
    private final Map<String, String> comments = new TreeMap<>();

    public Configuration(File file) {
        this.file = file;
        this.load();
    }

    public void load() {
        this.categories.clear();
        if (!this.file.isFile()) {
            return;
        }
        List<String> path = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(this.file.toPath())) {
                String text = line.trim();
                int equal = text.indexOf('=');
                if (text.startsWith("#") || text.isEmpty()) {
                    continue;
                }
                if (text.endsWith("{")) {
                    path.add(text.substring(0, text.length() - 1).trim().replace("\"", ""));
                } else if (text.equals("}") && !path.isEmpty()) {
                    path.removeLast();
                } else if (equal > 2 && text.charAt(1) == ':') {
                    String name = text.substring(2, equal).replace("\"", ""), value = text.substring(equal + 1);
                    this.category(String.join(".", path)).put(name, new Property(text.charAt(0), name, value, value));
                }
            }
        } catch (IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[Configuration] %s", e);
        }
    }

    public void save() {
        List<String> lines = new ArrayList<>(List.of("# Configuration file", ""));
        this.categories.forEach((name, properties) -> {
            if (this.comments.containsKey(name)) {
                lines.add("# " + this.comments.get(name));
            }
            lines.add(quote(name) + " {");
            for (Property property : properties.values()) {
                if (!property.comment.isEmpty()) {
                    lines.add("    # " + property.comment.replace("\n", "\n    # "));
                }
                lines.add("    " + property.type + ":" + quote(property.getName()) + "=" + property.getString());
                property.saved();
            }
            lines.add("}");
            lines.add("");
        });
        try {
            if (this.file.getParentFile() != null) {
                this.file.getParentFile().mkdirs();
            }
            Files.write(this.file.toPath(), lines);
        } catch (IOException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[Configuration] %s", e);
        }
    }

    private static String quote(String name) { return name.matches("[\\w.]+") ? name : '"' + name + '"'; }

    private Map<String, Property> category(String name) { return this.categories.computeIfAbsent(name.toLowerCase(Locale.ROOT), key -> new TreeMap<>()); }

    /** 型は既定の値で決まる */
    public Property get(String category, String key, Object fallback, String comment) {
        char type = fallback instanceof Boolean ? 'B' : fallback instanceof Integer ? 'I' : fallback instanceof Number ? 'D' : 'S';
        Property known = this.category(category).get(key);
        Property property = new Property(type, key, known == null ? String.valueOf(fallback) : known.getString(), String.valueOf(fallback));
        property.comment = comment == null ? "" : comment;
        this.category(category).put(key, property);
        return property;
    }

    public Property get(String category, String key, Object fallback) { return this.get(category, key, fallback, ""); }

    public boolean getBoolean(String key, String category, boolean fallback, String comment) { return this.get(category, key, fallback, comment).getBoolean(fallback); }

    public int getInt(String key, String category, int fallback, int min, int max, String comment) {
        return Math.clamp(this.get(category, key, fallback, comment).getInt(fallback), min, max);
    }

    public float getFloat(String key, String category, float fallback, float min, float max, String comment) {
        return Math.clamp((float) this.get(category, key, (double) fallback, comment).getDouble(fallback), min, max);
    }

    public String getString(String key, String category, String fallback, String comment) { return this.get(category, key, fallback, comment).getString(); }

    public boolean hasChanged() { return this.categories.values().stream().flatMap(map -> map.values().stream()).anyMatch(Property::hasChanged); }
    public boolean hasCategory(String name) { return this.categories.containsKey(name.toLowerCase(Locale.ROOT)); }
    public boolean hasKey(String category, String key) { return this.hasCategory(category) && this.category(category).containsKey(key); }
    public Set<String> getCategoryNames() { return Set.copyOf(this.categories.keySet()); }
    public void addCustomCategoryComment(String name, String comment) { this.comments.put(name.toLowerCase(Locale.ROOT), comment); }
    public void setCategoryComment(String name, String comment) { this.addCustomCategoryComment(name, comment); }
    public File getConfigFile() { return this.file; }
}
