package jp.kaiz.kaizpatch.fixrtm.modelpack;

import jp.kaiz.kaizpatch.fixrtm.UtilsKt;
import jp.kaiz.kaizpatch.fixrtm.util.DigestUtils;
import jp.kaiz.kaizpatch.fixrtm.util.SortedFileTreeWalk;
import jp.ngt.ngtlib.io.NGTFileLoader;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** NGTFileLoader の索引をパックごとに見せる */
public final class FIXFileLoader {
    public static final FIXFileLoader INSTANCE = new FIXFileLoader();

    private final Map<Path, FIXModelPack> packs = new ConcurrentHashMap<>();

    private FIXFileLoader() {
    }

    /** assets のある物だけ */
    public Set<FIXModelPack> getAllModelPacks() {
        Set<FIXModelPack> result = new LinkedHashSet<>();
        for (Path container : NGTFileLoader.getContainers()) {
            FIXModelPack pack = this.pack(container);
            if (!pack.getDomains().isEmpty()) result.add(pack);
        }
        return result;
    }

    private FIXModelPack pack(Path container) {
        return this.packs.computeIfAbsent(container, Pack::new);
    }

    public List<File> getFiles() {
        List<File> files = new ArrayList<>();
        for (File root : this.getModsOrJars()) new SortedFileTreeWalk(root).forEach(files::add);
        return files;
    }

    public List<File> getModsOrJars() {
        return NGTFileLoader.getModsDir();
    }

    public FIXResource getResource(Object location) throws FileNotFoundException {
        FIXModelPack pack = this.getPack(location);
        FIXResource resource = pack.getFile(location);
        if (resource == null) throw new FileNotFoundException(String.valueOf(location));
        return resource;
    }

    public FIXModelPack getPack(Object location) throws FileNotFoundException {
        Path container = NGTFileLoader.getContainer(String.valueOf(location));
        if (container == null) throw new FileNotFoundException(String.valueOf(location));
        return this.pack(container);
    }

    public InputStream getInputStream(Object location) throws FileNotFoundException {
        return this.getResource(location).getInputStream();
    }

    /** 索引を作っておく */
    public void load() {
        this.getAllModelPacks();
    }

    private static final class Pack implements FIXModelPack {
        private final Path path;
        private final Set<String> domains;
        private String hash;

        Pack(Path path) {
            this.path = path;
            this.domains = NGTFileLoader.getDomains(path);
        }

        @Override
        public synchronized String getSha1Hash() {
            if (this.hash == null) {
                File file = this.getFile();
                try (InputStream stream = file.isFile() ? new FileInputStream(file) : UtilsKt.directoryDigestBaseStream(file)) {
                    this.hash = DigestUtils.INSTANCE.sha1Hex(stream);
                } catch (IOException failure) {
                    throw new UncheckedIOException(failure);
                }
            }
            return this.hash;
        }

        @Override public File getFile() { return this.path.toFile(); }
        @Override public Set<String> getDomains() { return this.domains; }
        @Override public boolean hasFile(Object location) { return NGTFileLoader.hasAsset(this.path, String.valueOf(location)); }

        @Override
        public FIXResource getFile(Object location) {
            byte[] bytes = this.hasFile(location) ? NGTFileLoader.findAsset(String.valueOf(location), this.path.getFileName().toString()) : null;
            return bytes == null ? null : new FIXResource(this, new ByteArrayInputStream(bytes));
        }
    }
}
