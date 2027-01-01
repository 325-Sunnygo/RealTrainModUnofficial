package jp.ngt.rtm.modelpack.texture;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;

import jp.ngt.ngtlib.io.IProgressWatcher;
import jp.ngt.ngtlib.io.NGTFileLoadException;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTJson;
import jp.ngt.ngtlib.io.NGTText;
import jp.ngt.rtm.modelpack.CrashableFutureTask;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.stream.Stream;

/** 看板・旗・標識の一覧 */
public final class TextureManager {
    public static final TextureManager INSTANCE = new TextureManager();

    private TextureManager() {
    }

    /** スクリプトが足した物 */
    private final Map<TexturePropertyType, Map<String, TextureProperty>> registered = new ConcurrentHashMap<>();

    public void register(TextureProperty property) {
        this.registered.computeIfAbsent(property.getType(), type -> new ConcurrentHashMap<>()).put(property.texture, property);
    }

    /** SignBoard*.json */
    public List<File> loadTextures(IProgressWatcher watcher) {
        watcher.setValue(0, 2, "Loading Textures");
        return find("SignBoard", ".json");
    }

    /** rrs_*.png */
    public List<File> loadRailRoadSigns(IProgressWatcher watcher) {
        watcher.setValue(0, 3, "Loading RailroadSign");
        return find("rrs_", ".png");
    }

    /** Flag_*.json */
    public List<File> loadFlags(IProgressWatcher watcher) {
        watcher.setValue(0, 3, "Loading Flag");
        return find("Flag_", ".json");
    }

    private static List<File> find(String prefix, String suffix) {
        return NGTFileLoader.findFile(file -> file.getName().startsWith(prefix) && file.getName().endsWith(suffix));
    }

    public void registerTextures(IProgressWatcher watcher, List<File> files, ExecutorService executor, TexturePropertyType type) {
        watcher.addMaxValue(1, files.size());
        files.stream().filter(Objects::nonNull).forEach(file -> executor.submit(new CrashableFutureTask<Void>(() -> {
            try {
                TextureProperty property = NGTJson.getObjectFromJson(NGTText.getText(file, true), type.type);
                if (property != null) {
                    property.init();
                    this.register(property);
                    watcher.addValue(1, property.texture);
                }
            } catch (Exception e) {
                throw new NGTFileLoadException("[TextureManager] Failed to load : " + file.getName(), e);
            }
            return null;
        })));
    }

    public void registerRailRoadSigns(IProgressWatcher watcher, List<File> files, ExecutorService executor) {
        watcher.addMaxValue(1, files.size());
        files.forEach(file -> executor.submit(new CrashableFutureTask<Void>(() -> {
            this.register(new RRSProperty(file.getName()));
            watcher.addValue(1, file.getName());
            return null;
        })));
    }

    @SuppressWarnings("unchecked")
    public <T extends TextureProperty> T getProperty(TexturePropertyType type, String key) {
        return (T) this.getTextureList(type).stream().filter(property -> property.texture.equals(key)).findFirst().orElse(null);
    }

    public List<TextureProperty> getTextureList(TexturePropertyType type) {
        return Stream.concat(
                InstalledObjectRegistry.getByCategory(type.category).stream().map(InstalledObjectDefinition::getTextureProperty).filter(Objects::nonNull),
                this.registered.getOrDefault(type, Map.of()).values().stream()).sorted(Comparator.comparing(property -> property.texture)).toList();
    }

    public enum TexturePropertyType {
        SignBoard(SignBoardProperty.class, true, InstalledObjectCategory.SIGNBOARD),
        Flag(FlagProperty.class, true, InstalledObjectCategory.FLAG),
        RRS(RRSProperty.class, false, InstalledObjectCategory.RAILROAD_SIGN);

        public final Class<? extends TextureProperty> type;
        public final boolean useJson;
        public final InstalledObjectCategory category;

        TexturePropertyType(Class<? extends TextureProperty> type, boolean useJson, InstalledObjectCategory category) {
            this.type = type;
            this.useJson = useJson;
            this.category = category;
        }

        /** 画像の物でなければ null */
        public static TexturePropertyType of(InstalledObjectCategory category) {
            for (TexturePropertyType type : values()) {
                if (type.category == category) {
                    return type;
                }
            }
            return null;
        }
    }
}
