package jp.kaiz.kaizpatch.fixrtm.caching;

import jp.kaiz.kaizpatch.fixrtm.UtilsKt;
import jp.kaiz.kaizpatch.fixrtm.modelpack.FIXFileLoader;
import jp.kaiz.kaizpatch.fixrtm.modelpack.FIXModelPack;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** パックごとの置き場。パックが無くなると捨てる */
public final class ModelPackBasedCache {
    private final Map<FIXModelPack, FileCache<Object>> caches = new HashMap<>();

    @SafeVarargs
    public ModelPackBasedCache(File baseDir, Map.Entry<Integer, TaggedFileManager.Serializer<?>>... serializers) {
        TaggedFileManager files = new TaggedFileManager();
        for (var serializer : serializers) {
            files.register(serializer.getKey(), serializer.getValue());
        }
        Set<String> names = new HashSet<>();
        for (FIXModelPack pack : FIXFileLoader.INSTANCE.getAllModelPacks()) {
            names.add(pack.getFile().getName());
        }
        try {
            String[] old = baseDir.list();
            for (String name : old == null ? new String[0] : old) {
                if (!names.contains(name)) FileCache.deleteRecursively(new File(baseDir, name));
            }
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
        for (FIXModelPack pack : FIXFileLoader.INSTANCE.getAllModelPacks()) {
            this.caches.put(pack, new FileCache<>(new File(baseDir, pack.getFile().getName()), pack.getSha1Hash(), UtilsKt.getFixRTMCommonExecutor(),
                (stream, value) -> {
                    try {
                        files.serialize(stream, value);
                    } catch (IOException failure) {
                        throw new UncheckedIOException(failure);
                    }
                }, stream -> {
                    try {
                        return files.deserialize(stream);
                    } catch (IOException failure) {
                        throw new UncheckedIOException(failure);
                    }
                }, false));
        }
    }

    public <T> T get(FIXModelPack pack, String sha1, TaggedFileManager.Serializer<T> serializer) {
        FileCache<Object> cache = this.caches.get(pack);
        return cache == null ? null : serializer.getType().cast(cache.getCachedValue(sha1));
    }

    public void put(FIXModelPack pack, String sha1, Object model) {
        FileCache<Object> cache = this.caches.get(pack);
        if (cache != null) cache.putCachedValue(sha1, model);
    }

    public void putSync(FIXModelPack pack, String sha1, Object model) {
        FileCache<Object> cache = this.caches.get(pack);
        if (cache != null) cache.putCachedValueSync(sha1, model);
    }

    public void discord(FIXModelPack pack, String sha1) {
        FileCache<Object> cache = this.caches.get(pack);
        if (cache != null) cache.discordCachedValue(sha1);
    }

    public File getFile(FIXModelPack pack, String sha1) {
        FileCache<Object> cache = this.caches.get(pack);
        return cache == null ? null : cache.getCachedFile(sha1);
    }
}
