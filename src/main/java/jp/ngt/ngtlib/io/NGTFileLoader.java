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

/** jp.ngt.ngtlib.io.NGTFileLoader scriptcompatibility */
public final class NGTFileLoader {
    /** NO_ZIP: zip file ScanResult key */
    public static final String NO_ZIP = "no_zip";

    /** path (assets/minecraft/ , ) → */
    private static Map<String, AssetRef> index;
    private static Map<String, AssetRef> suffixIndex;
    private static final Map<String, byte[]> CONTENT_CACHE = java.util.Collections.synchronizedMap(new ContentCache());

    /** 最近読んだ中身。合計サイズに上限を付け、古い物から捨てる。 */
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
    /** key execute prevent */
    private static final java.util.Set<String> MISSING_CACHE = ConcurrentHashMap.newKeySet();
    private static final Map<String, net.minecraft.resources.ResourceLocation> TEXTURE_CACHE = new ConcurrentHashMap<>();

    private record AssetRef(Path container, String entryName) {
    }

    /** ( findFile searchresult) */
    public record PackEntry(String entryName, java.nio.file.Path container) {
    }

    /** findPackEntries for */
    public interface PackEntryMatcher {
        boolean match(String entryName);
    }

    /**
     * original NGTFileLoader.findFile : NGTFileLoader
     * (zip / jar / directory) from
     * (ModelPackLoadThread.loadModelFromConfig Model*.json )
     */
    public static List<PackEntry> findPackEntries(PackEntryMatcher matcher) {
        List<PackEntry> out = new ArrayList<>();
        for (AssetRef ref : getIndex().values()) {
            if (matcher.match(ref.entryName())) {
                out.add(new PackEntry(ref.entryName(), ref.container()));
            }
        }
        return out;
    }

    /** findPackEntries inner */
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
        TEXTURE_CACHE.clear();
        for (ZipFile zf : OPEN_ZIP_CACHE.values()) {
            try {
                zf.close();
            } catch (IOException ignored) {
            }
        }
        OPEN_ZIP_CACHE.clear();
        SHIFT_JIS_CONTAINERS.clear();
    }
    private NGTFileLoader() {
    }

    /** script for: ResourceLocation (mccompat/ ) from set … */
    public static InputStream getInputStream(Object resource) {
        String path = pathOf(resource);
        if (path == null) {
            return null;
        }
        byte[] bytes = findAsset(path);
        return bytes != null ? new ByteArrayInputStream(bytes) : null;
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
            // (suffixIndex initialization 1 )
            if (suffixIndex != null) {
                ref = suffixIndex.get(key);
                if (ref != null) {
                    idx.put(key, ref);
                }
            }
        }
        if (ref == null) {
            // mod set (assets/minecraft/scripts/... )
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
            NGTLog.debug("[NGTFileLoader] failed to read " + path + ": " + e);
            return null;
        }
    }

    /** mod jar (= classpath) set */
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

    /** set API (singleargument ) */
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

    /** inner texture register RL return (NGTUtilClient.bindTe… */
    public static net.minecraft.resources.ResourceLocation resolvePackTexture(String path) {
        if (path == null) {
            return null;
        }
        String key = normalize(path);
        net.minecraft.resources.ResourceLocation cached = TEXTURE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        byte[] bytes = findAsset(key);
        if (bytes == null) {
            return null;
        }
        try {
            var img = com.mojang.blaze3d.platform.NativeImage.read(new ByteArrayInputStream(bytes));
            var rl = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial",
                    "dynamic/pack/"+java.util.UUID.nameUUIDFromBytes(key.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            var sampling=com.portofino.realtrainmodunofficial.client.render.LegacyTextureSampling.DEFAULT;
            byte[] metadata=findAsset(key+".mcmeta");
            if(metadata!=null) try {
                sampling=com.portofino.realtrainmodunofficial.client.render.LegacyTextureSampling.read(new ByteArrayInputStream(metadata));
            } catch(Exception malformed) { NGTLog.debug("Invalid texture metadata: %s",key); }
            com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry.register(rl,img,sampling);
            TEXTURE_CACHE.put(key, rl);
            return rl;
        } catch (IOException e) {
            return null;
        }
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

    /** zip UTF-8 (Windows Shift_JIS … */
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
            for (Path container : collectContainers()) {
                try {
                    if (Files.isDirectory(container)) {
                        try (var stream = Files.walk(container)) {
                            for (Path file : (Iterable<Path>) stream::iterator) {
                                if (Files.isRegularFile(file)) {
                                    String rel = container.relativize(file).toString();
                                    map.putIfAbsent(normalize(rel), new AssetRef(container, rel));
                                }
                            }
                        }
                    } else {
                        try (ZipFile zip = openZip(container)) {
                            var entries = zip.entries();
                            while (entries.hasMoreElements()) {
                                ZipEntry e = entries.nextElement();
                                if (!e.isDirectory()) {
                                    map.putIfAbsent(normalize(e.getName()), new AssetRef(container, e.getName()));
                                }
                            }
                        }
                    }
                } catch (IOException ignored) {
                }
            }
            index = map;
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

    /** getModsDir: directorylist */
    public static List<java.io.File> getModsDir() {
        List<java.io.File> out = new ArrayList<>();
        Path gameDir = FMLPaths.GAMEDIR.get();
        out.add(gameDir.resolve("mods").toFile());
        Path cfg = gameDir.resolve("config").resolve("realtrainmodunofficial");
        for (String sub : new String[]{"vehicle_packs", "rail_packs", "packs", "nested_pack_cache"}) {
            out.add(cfg.resolve(sub).toFile());
        }
        var active=com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.activeDirectory();
        if(active!=null)out.add(active.toFile());
        return out;
    }

    /** getArchiveSuffix: path (".zip"/". */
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

    /** getArchivePath: "…/pack.zip/scripts/a.js" from " */
    public static String getArchivePath(String absPath, String suffix) {
        int index = absPath.indexOf(suffix);
        return index < 0 ? absPath : absPath.substring(0, index + suffix.length());
    }

    /** getArchive: zip/jar encoding UTF-8 */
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

    /** getStreamFromArchive: inner */
    public static InputStream getStreamFromArchive(java.io.File file, String suffix) throws IOException {
        String zipPath = getArchivePath(file.getAbsolutePath(), suffix);
        ZipFile zip = getArchive(new java.io.File(zipPath), "");
        if (zip == null) {
            throw new java.io.FileNotFoundException("On get stream : " + file.getName());
        }
        var entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry ze = entries.nextElement();
            if (ze.isDirectory()) {
                continue;
            }
            String entryName = ze.getName();
            int slash = entryName.lastIndexOf('/');
            String base = slash < 0 ? entryName : entryName.substring(slash + 1);
            if (base.equals(file.getName())) {
                // ZipFile close stream inner return
                byte[] bytes = zip.getInputStream(ze).readAllBytes();
                zip.close();
                return new ByteArrayInputStream(bytes);
            }
        }
        zip.close();
        throw new java.io.FileNotFoundException("On get stream : " + file.getName());
    }

    /** getInputStreamFromFile: file inner */
    public static InputStream getInputStreamFromFile(java.io.File file) throws IOException {
        String suffix = getArchiveSuffix(file.getAbsolutePath());
        if (!suffix.isEmpty() && !file.isFile()) {
            return getStreamFromArchive(file, suffix);
        }
        return Files.newInputStream(file.toPath());
    }

    /** readBytes */
    public static byte[] readBytes(java.io.File file) throws IOException {
        return Files.readAllBytes(file.toPath());
    }

    /** findFile: directory or less from file */
    public static List<java.io.File> findFile(Object matcher) {
        List<java.io.File> out = new ArrayList<>();
        for (java.io.File dir : getModsDir()) {
            findFileInDirectory(out, dir, matcher);
        }
        return out;
    }

    /** findFileInDirectory: 1 directory or less */
    public static List<java.io.File> findFileInDirectory(java.io.File dir, Object matcher) {
        List<java.io.File> out = new ArrayList<>();
        findFileInDirectory(out, dir, matcher);
        return out;
    }

    private static void findFileInDirectory(List<java.io.File> out, java.io.File dir, Object matcher) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        java.io.File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (java.io.File entry : files) {
            if (entry.isDirectory()) {
                findFileInDirectory(out, entry, matcher);
            } else if (matches(matcher, entry)) {
                out.add(entry);
            }
        }
    }

    /** matcher.match(file) call matcher all */
    private static boolean matches(Object matcher, java.io.File file) {
        if (matcher == null) {
            return true;
        }
        try {
            Object r = matcher.getClass().getMethod("match", java.io.File.class).invoke(matcher, file);
            return !(r instanceof Boolean b) || b;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    /** All pack metadata, including archives with identi… */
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
            // FML outer (test ) -Drtmu.gameDir=... directory
            String prop=System.getProperty("rtmu.gameDir");
            gameDir=prop!=null?java.nio.file.Paths.get(prop):java.nio.file.Paths.get(System.getProperty("user.dir"));
        }
        var active=com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.activeDirectory();
        if(active!=null)addZips(out,active);
        addZips(out, gameDir.resolve("mods"));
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
            for (Path p : (Iterable<Path>) stream::iterator) {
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
    /** NGTFileLoader.log */
    public static void log(String message, Object... args) {
        jp.ngt.ngtlib.io.NGTLog.debug("[NGTFileLoader] " + String.format(message.replace("%s", "%s"), args));
    }

    /** createTempFile */
    public static java.nio.file.Path createTempFile(java.io.InputStream is, String name) {
        try {
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("rtmu");
            java.nio.file.Path file = dir.resolve(name == null ? "temp" : name);
            java.nio.file.Files.copy(is, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return file;
        } catch (java.io.IOException e) {
            return null;
        }
    }

    /** saveFile: inner use (null) */
    public static String saveFile(String[] extensions) {
        return null;
    }

    /** selectFile: inner use (null) */
    public static String selectFile(String[][] extensions) {
        return null;
    }

}
