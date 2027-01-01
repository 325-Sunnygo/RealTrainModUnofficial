package jp.ngt.ngtlib.io;

import net.neoforged.fml.loading.FMLPaths;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** 全パックからファイルを探す */
public final class NGTFileLoader {
    public static final String NO_ZIP = "no_zip";

    private static Map<String, AssetRef> index;
    private static Map<String, AssetRef> suffixIndex;
    /** 複数のパックにあるファイル */
    private static Map<String, List<AssetRef>> shared = Map.of();
    private static final Map<String, byte[]> CONTENT_CACHE = java.util.Collections.synchronizedMap(new ContentCache());

    /** 古い物から捨てる */
    private static final class ContentCache extends java.util.LinkedHashMap<String, byte[]> {
        private static final long MAX_BYTES = 48L * 1024L * 1024L;
        private long bytes;

        ContentCache() {
            super(256, 0.75F, true);
        }

        @Override
        public byte[] put(String key, byte[] content) {
            byte[] previous = super.put(key, content);
            this.bytes += content.length - (previous == null ? 0 : previous.length);
            var iterator = this.entrySet().iterator();
            while (this.bytes > MAX_BYTES && this.size() > 1) {
                this.bytes -= iterator.next().getValue().length;
                iterator.remove();
            }
            return previous;
        }

        @Override
        public void clear() {
            super.clear();
            this.bytes = 0L;
        }
    }
    private static final java.util.Set<String> MISSING_CACHE = ConcurrentHashMap.newKeySet();

    private record AssetRef(Path container, String entryName) {
    }

    public record PackEntry(String entryName, java.nio.file.Path container) {
    }

    public interface PackEntryMatcher {
        boolean match(String entryName);
    }

    public static List<PackEntry> findPackEntries(PackEntryMatcher matcher) {
        List<PackEntry> out = new ArrayList<>();
        for (AssetRef ref : getIndex().values()) {
            if (matcher.match(ref.entryName())) {
                out.add(new PackEntry(ref.entryName(), ref.container()));
            }
        }
        return out;
    }

    public static byte[] readPackEntry(PackEntry entry) throws IOException {
        Path container = entry.container();
        if (Files.isDirectory(container)) {
            return Files.readAllBytes(container.resolve(entry.entryName()));
        }
        ZipFile zip = openZipCached(container);
        synchronized (zip) {
            var zipped = zip.getEntry(entry.entryName());
            if (zipped == null) {
                return null;
            }
            try (java.io.InputStream in = zip.getInputStream(zipped)) {
                return in.readAllBytes();
            }
        }
    }

    public static synchronized void invalidateAssets() {
        index = null;
        CONTENT_CACHE.clear();
        MISSING_CACHE.clear();
        for (ZipFile zf : OPEN_ZIP_CACHE.values()) {
            try {
                zf.close();
            } catch (IOException ignored) {
            }
        }
        OPEN_ZIP_CACHE.clear();
        SHIFT_JIS_CONTAINERS.clear();
    }
    public NGTFileLoader() {
    }

    public static InputStream getInputStream(Object resource) {
        String path = pathOf(resource);
        if (path == null) {
            return null;
        }
        byte[] bytes = findAsset(path);
        return bytes != null ? new ByteArrayInputStream(bytes) : null;
    }

    /** pack にもあるなら、その物 */
    public static byte[] findAsset(String path, String pack) {
        AssetRef own = own(path, pack);
        return own == null ? findAsset(path) : read(own, assetKey(path, pack));
    }

    /** 中身ごとに違う名前 */
    public static String assetKey(String path, String pack) {
        AssetRef own = own(path, pack);
        return own == null ? normalize(path) : normalize(path) + "|" + own.container.getFileName();
    }

    private static AssetRef own(String path, String pack) {
        if (path == null || pack == null || pack.isBlank()) {
            return null;
        }
        getIndex();
        String name = pack.substring(Math.max(pack.lastIndexOf('/'), pack.lastIndexOf('\\')) + 1);
        for (AssetRef ref : shared.getOrDefault(normalize(path), List.of())) {
            if (ref.container.getFileName().toString().equals(name)) {
                return ref;
            }
        }
        return null;
    }

    /** パックの置き場所の一覧 */
    public static List<Path> getContainers() {
        return collectContainers();
    }

    /** このファイルを持つパック。無ければ null */
    public static Path getContainer(String path) {
        String key = normalize(path);
        AssetRef ref = getIndex().get(key);
        if (ref == null && !key.startsWith("assets/")) {
            ref = suffixIndex.get(key);
        }
        return ref == null ? null : ref.container;
    }

    public static boolean hasAsset(Path container, String path) {
        return container.equals(getContainer(path))
            || shared.getOrDefault(normalize(path), List.of()).stream().anyMatch(ref -> ref.container.equals(container));
    }

    /** assets のすぐ下の名前 */
    public static java.util.Set<String> getDomains(Path container) {
        java.util.Set<String> domains = new java.util.TreeSet<>();
        java.util.function.Consumer<AssetRef> collect = ref -> {
            String[] parts = ref.entryName.replace('\\', '/').split("/", 3);
            if (ref.container.equals(container) && parts.length == 3 && parts[0].equals("assets")) {
                domains.add(parts[1]);
            }
        };
        getIndex().values().forEach(collect);
        shared.values().forEach(refs -> refs.forEach(collect));
        return domains;
    }

    public static byte[] findAsset(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        String key = normalize(path);
        byte[] cached = CONTENT_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        if (MISSING_CACHE.contains(key)) {
            return null;
        }
        Map<String, AssetRef> idx = getIndex();
        AssetRef ref = idx.get(key);
        if (ref == null && !key.startsWith("assets/")) {
            if (suffixIndex != null) {
                ref = suffixIndex.get(key);
                if (ref != null) {
                    idx.put(key, ref);
                }
            }
        }
        if (ref == null) {
            byte[] bundled = findBundledAsset(key);
            if (bundled != null) {
                if (bundled.length < 4 * 1024 * 1024) {
                    CONTENT_CACHE.put(key, bundled);
                }
                return bundled;
            }
            MISSING_CACHE.add(key);
            return null;
        }
        return read(ref, key);
    }

    private static byte[] read(AssetRef ref, String key) {
        byte[] cached = CONTENT_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            byte[] bytes;
            if (Files.isDirectory(ref.container)) {
                bytes = Files.readAllBytes(ref.container.resolve(ref.entryName));
            } else {
                ZipFile zip = openZipCached(ref.container);
                synchronized (zip) {
                    ZipEntry entry = zip.getEntry(ref.entryName);
                    if (entry == null) {
                        MISSING_CACHE.add(key);
                        return null;
                    }
                    try (InputStream in = zip.getInputStream(entry)) {
                        bytes = in.readAllBytes();
                    }
                }
            }
            if (bytes.length < 4 * 1024 * 1024) {
                CONTENT_CACHE.put(key, bytes);
            }
            return bytes;
        } catch (IOException e) {
            NGTLog.debug("[NGTFileLoader] failed to read " + key + ": " + e);
            return null;
        }
    }

    private static byte[] findBundledAsset(String key) {
        if(key.startsWith("assets/")) {
            try(var stream=com.portofino.realtrainmodunofficial.util.BundledResourceStreams.open(NGTFileLoader.class,"/"+key)) {
                return stream==null?null:stream.readAllBytes();
            } catch(IOException failure) {return null;}
        }

        String[] candidates = {
            "/assets/minecraft/" + key,
            "/assets/realtrainmodunofficial/" + key,
            "/" + key,
        };
        for (String candidate : candidates) {
            try (java.io.InputStream in = com.portofino.realtrainmodunofficial.util.BundledResourceStreams.open(NGTFileLoader.class,candidate)) {
                if (in != null) {
                    return in.readAllBytes();
                }
            } catch (IOException ignored) {
            }
        }
        return null;
    }

    public static List<String> readAssetLines(String path) {
        List<String> lines = new ArrayList<>();
        byte[] bytes = findAsset(path);
        if (bytes == null) {
            return lines;
        }
        String text = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        for (String line : text.split("\n", -1)) {
            lines.add(line);
        }
        return lines;
    }

    private static String pathOf(Object resource) {
        if (resource instanceof jp.ngt.mccompat.ResourceLocation compat) {
            return compat.toString();
        }
        if (resource instanceof net.minecraft.resources.ResourceLocation rl) {
            return rl.toString();
        }
        return resource != null ? resource.toString() : null;
    }

    private static String normalize(String path) {
        String p = path.replace('\\', '/').toLowerCase(Locale.ROOT);
        while (p.startsWith("/")) {
            p = p.substring(1);
        }
        int colon=p.indexOf(':');
        if(colon>=0) {
            String domain=p.substring(0,colon),resource=p.substring(colon+1);
            p=domain.equals("minecraft")?resource:"assets/"+domain+"/"+resource;
        }
        if (p.startsWith("assets/minecraft/")) {
            p = p.substring("assets/minecraft/".length());
        }
        return p;
    }

    private static final Map<Path, ZipFile> OPEN_ZIP_CACHE = new ConcurrentHashMap<>();
    private static final java.util.Set<Path> SHIFT_JIS_CONTAINERS = ConcurrentHashMap.newKeySet();
    private static final java.nio.charset.Charset SHIFT_JIS_CHARSET = java.nio.charset.Charset.forName("Shift_JIS");

    private static ZipFile openZipCached(Path container) throws IOException {
        ZipFile cached = OPEN_ZIP_CACHE.get(container);
        if (cached != null) {
            return cached;
        }
        ZipFile opened = openZip(container);
        ZipFile prev = OPEN_ZIP_CACHE.putIfAbsent(container, opened);
        if (prev != null) {
            try {
                opened.close();
            } catch (IOException ignored) {
            }
            return prev;
        }
        return opened;
    }

    private static ZipFile openZip(Path container) throws IOException {
        if (SHIFT_JIS_CONTAINERS.contains(container)) {
            return new ZipFile(container.toFile(), SHIFT_JIS_CHARSET);
        }
        try {
            return new ZipFile(container.toFile());
        } catch (IOException first) {
            try {
                ZipFile sjis = new ZipFile(container.toFile(), SHIFT_JIS_CHARSET);
                SHIFT_JIS_CONTAINERS.add(container);
                return sjis;
            } catch (Exception ignored) {
                throw first;
            }
        }
    }

    private static synchronized Map<String, AssetRef> getIndex() {
        if (index == null) {
            Map<String, AssetRef> map = new ConcurrentHashMap<>();
            Map<String, List<AssetRef>> same = new java.util.HashMap<>();
            for (Path container : collectContainers()) {
                try {
                    if (Files.isDirectory(container)) {
                        try (var stream = Files.walk(container)) {
                            for (Path file : (Iterable<Path>) stream::iterator) {
                                if (Files.isRegularFile(file)) {
                                    String rel = container.relativize(file).toString();
                                    add(map, same, new AssetRef(container, rel));
                                }
                            }
                        }
                    } else {
                        try (ZipFile zip = openZip(container)) {
                            var entries = zip.entries();
                            while (entries.hasMoreElements()) {
                                ZipEntry e = entries.nextElement();
                                if (!e.isDirectory()) {
                                    add(map, same, new AssetRef(container, e.getName()));
                                }
                            }
                        }
                    }
                } catch (IOException ignored) {
                }
            }
            index = map;
            shared = same;
            Map<String, AssetRef> suffix = new ConcurrentHashMap<>();
            for (Map.Entry<String, AssetRef> e : map.entrySet()) {
                String key = e.getKey();
                int slash = key.indexOf('/');
                while (slash >= 0) {
                    suffix.putIfAbsent(key.substring(slash + 1), e.getValue());
                    slash = key.indexOf('/', slash + 1);
                }
            }
            suffixIndex = suffix;
            NGTLog.debug("[NGTFileLoader] indexed " + map.size() + " pack assets");
        }
        return index;
    }

    private static void add(Map<String, AssetRef> map, Map<String, List<AssetRef>> same, AssetRef ref) {
        String key = normalize(ref.entryName);
        AssetRef first = map.putIfAbsent(key, ref);
        if (first != null) {
            same.computeIfAbsent(key, k -> new ArrayList<>(List.of(first))).add(ref);
        }
    }

    public static List<java.io.File> getModsDir() {
        List<java.io.File> out = new ArrayList<>();
        Path gameDir = FMLPaths.GAMEDIR.get();
        // パックは mods/rtmu。mods の直下は mod だけ
        out.add(com.portofino.realtrainmodunofficial.modelpack.PackFolder.get().toFile());
        Path cfg = gameDir.resolve("config").resolve("realtrainmodunofficial");
        for (String sub : new String[]{"vehicle_packs", "rail_packs", "packs", "nested_pack_cache"}) {
            out.add(cfg.resolve(sub).toFile());
        }
        var active=com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.activeDirectory();
        if(active!=null)out.add(active.toFile());
        return out;
    }

    public static String getArchiveSuffix(String absPath) {
        if (absPath == null) {
            return "";
        }
        if (absPath.contains(".zip")) {
            return ".zip";
        }
        if (absPath.contains(".jar")) {
            return ".jar";
        }
        return "";
    }

    public static String getArchivePath(String absPath, String suffix) {
        int index = absPath.indexOf(suffix);
        return index < 0 ? absPath : absPath.substring(0, index + suffix.length());
    }

    public static ZipFile getArchive(java.io.File file, String encoding) throws IOException {
        if (file == null || !file.isFile()) {
            return null;
        }
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".zip") && !name.endsWith(".jar")) {
            return null;
        }
        java.nio.charset.Charset cs = encoding == null || encoding.isEmpty()
                ? java.nio.charset.StandardCharsets.UTF_8
                : java.nio.charset.Charset.forName(encoding);
        return new ZipFile(file, cs);
    }

    public static InputStream getStreamFromArchive(java.io.File file, String suffix) throws IOException {
        String zipPath = getArchivePath(file.getAbsolutePath(), suffix);
        ZipFile zip = getArchive(new java.io.File(zipPath), "");
        if (zip == null) {
            throw new java.io.FileNotFoundException("On get stream : " + file.getName());
        }
        try (zip) {
            String inside = file.getAbsolutePath().substring(zipPath.length()).replace('\\', '/');
            ZipEntry found = inside.length() > 1 ? zip.getEntry(inside.substring(1)) : null;
            // 無ければ名前だけで探す (本家)
            if (found == null) found = zip.stream().filter(entry -> !entry.isDirectory()
                && entry.getName().substring(entry.getName().lastIndexOf('/') + 1).equals(file.getName())).findFirst().orElse(null);
            if (found == null) throw new java.io.FileNotFoundException("On get stream : " + file.getName());
            return new ByteArrayInputStream(zip.getInputStream(found).readAllBytes());
        }
    }

    public static InputStream getInputStreamFromFile(java.io.File file) throws IOException {
        String suffix = getArchiveSuffix(file.getAbsolutePath());
        if (!suffix.isEmpty() && !file.isFile()) {
            return getStreamFromArchive(file, suffix);
        }
        return Files.newInputStream(file.toPath());
    }

    public static byte[] readBytes(java.io.File file) throws IOException {
        return Files.readAllBytes(file.toPath());
    }

    private static final java.util.Set<String> EXCEPT_WORD = java.util.Set.of("lang", "block", "item", "gui");

    public static List<java.io.File> findFile(FileMatcher matcher) {
        return findFile(new FileMatcher[]{matcher}).asList();
    }

    /** zip の中も探す */
    public static ScanResult findFile(FileMatcher... matchers) {
        ScanResult result = new ScanResult();
        for (java.io.File dir : getModsDir()) findFileInDirectory(result, dir, matchers);
        return result;
    }

    public static List<java.io.File> findFileInDirectory(java.io.File dir, FileMatcher matcher) {
        ScanResult result = new ScanResult();
        findFileInDirectory(result, dir, matcher);
        return result.asList();
    }

    public static void findFileInDirectory(ScanResult result, java.io.File dir, FileMatcher... matchers) {
        java.io.File[] files = dir.listFiles();
        if (files == null) return;
        for (java.io.File entry : files) {
            if (entry.isDirectory()) {
                // sounds の中の block, item は見る (本家)
                if (!EXCEPT_WORD.contains(entry.getName()) || entry.getAbsolutePath().contains("sounds")) findFileInDirectory(result, entry, matchers);
            } else if (FileType.ZIP.match(entry) || FileType.JAR.match(entry)) {
                findFileInZip(result, entry, "", matchers);
            } else {
                for (FileMatcher matcher : matchers) if (matcher.match(entry)) result.add(NO_ZIP, matcher, entry);
            }
        }
    }

    private static void findFileInZip(ScanResult result, java.io.File archive, String encoding, FileMatcher... matchers) {
        try (ZipFile zip = getArchive(archive, encoding)) {
            zip.stream().filter(entry -> !entry.isDirectory()).forEach(entry -> {
                java.io.File file = new java.io.File(zip.getName(), entry.getName());
                for (FileMatcher matcher : matchers) if (matcher.match(file)) result.add(archive.getName(), matcher, file);
            });
        } catch (IOException | IllegalArgumentException failure) {
            // 日本語の名前なら SJIS で読み直す
            if (encoding.isEmpty()) findFileInZip(result, archive, "MS932", matchers);
            else NGTLog.debug("[NGTFL] Unreadable archive : " + archive.getName());
        }
    }

    public static List<byte[]> readPackMetadata() {
        var result=new ArrayList<byte[]>();
        for(Path container:collectContainers()) {
            try {
                if(Files.isDirectory(container)) {
                    try(var files=Files.walk(container,12)) {
                        for(Path path:files.filter(Files::isRegularFile).filter(p->p.getFileName().toString().equals("pack.json")).toList())
                            if(Files.size(path)<=65536)result.add(Files.readAllBytes(path));
                    }
                } else {
                    ZipFile zip = openZipCached(container);
                    synchronized (zip) {
                        var entries = zip.entries();
                        while (entries.hasMoreElements()) {
                            var entry = entries.nextElement();
                            String name = entry.getName().replace('\\', '/');
                            if (!entry.isDirectory() && (name.equals("pack.json") || name.endsWith("/pack.json"))) {
                                try (var input = zip.getInputStream(entry)) {
                                    var bytes = input.readNBytes(65537);
                                    if (bytes.length <= 65536) result.add(bytes);
                                }
                            }
                        }
                    }
                }
            }catch(IOException|RuntimeException failure){NGTLog.debug("Skipped unreadable pack metadata: "+container.getFileName());}
        }
        return result;
    }

    private static List<Path> collectContainers() {
        List<Path> out = new ArrayList<>();
        Path gameDir;
        try{gameDir=FMLPaths.GAMEDIR.get();}catch(IllegalStateException notInitialized){gameDir=null;}
        if(gameDir==null){
            String prop=System.getProperty("rtmu.gameDir");
            gameDir=prop!=null?java.nio.file.Paths.get(prop):java.nio.file.Paths.get(System.getProperty("user.dir"));
        }
        var active=com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.activeDirectory();
        if(active!=null)addZips(out,active);
        addZips(out, gameDir.resolve("mods/rtmu"));
        addZips(out, gameDir.resolve("mods/modelpacks"));
        addZips(out, gameDir.resolve("content"));
        addZips(out, gameDir.resolve("vehicle_packs"));
        addZips(out, gameDir.resolve("modelpacks"));
        addZips(out, com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get());
        Path cfg = gameDir.resolve("config").resolve("realtrainmodunofficial");
        for (String sub : new String[]{"vehicle_packs", "rail_packs", "packs", "nested_pack_cache"}) {
            addZips(out, cfg.resolve(sub));
        }
        return out;
    }

    private static void addZips(List<Path> out, Path dir) {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (var stream = Files.list(dir)) {
            for (Path p : (Iterable<Path>) stream.sorted()::iterator) {
                String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                if (Files.isRegularFile(p) && (name.endsWith(".zip") || name.endsWith(".jar"))) {
                    out.add(p);
                } else if (Files.isDirectory(p)) {
                    out.add(p);
                }
            }
        } catch (IOException ignored) {
        }
    }

    public static void log(String message, Object... args) {
        if (jp.ngt.ngtlib.NGTCore.debugLog) NGTLog.debug(message, args);
    }

    public static java.io.File createTempFile(InputStream stream, String name) throws IOException {
        java.io.File file = new java.io.File(System.getProperty("java.io.tmpdir"), name);
        file.deleteOnExit();
        Files.copy(stream, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return file;
    }

    /** extensions: {説明, 拡張子} */
    public static java.io.File selectFile(String[][] extensions) {
        FileType[] types = new FileType[extensions.length];
        for (int i = 0; i < types.length; i++) {
            types[i] = FileType.getType(extensions[i][1]);
            if (types[i] == null) return null;
        }
        return selectFile(types);
    }

    public static java.io.File saveFile(String[] extension) {
        FileType type = FileType.getType(extension[1]);
        return type == null ? null : saveFile(type);
    }

    public static java.io.File selectFile(FileType... types) {
        return dialogs() ? FileDialogs.open(types) : null;
    }

    public static java.io.File saveFile(FileType... types) {
        return dialogs() ? FileDialogs.save(types) : null;
    }

    private static boolean dialogs() {
        return net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT;
    }
}
