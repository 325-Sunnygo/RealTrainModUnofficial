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

/**
 * 本家 jp.ngt.ngtlib.io.NGTFileLoader のスクリプト互換ファサード。
 * パックスクリプトは getInputStream(ResourceLocation) でパック内アセット
 * (scripts/xxx.gif 等) を読む。全パック zip/フォルダを走査して解決する。
 */
public final class NGTFileLoader {
    /** 本家 NO_ZIP: 「zip の中ではなく素のファイル」を表す ScanResult のキー。 */
    public static final String NO_ZIP = "no_zip";

    /** 正規化パス (assets/minecraft/ 以降, 小文字) → コンテナ */
    private static Map<String, AssetRef> index;
    private static final Map<String, byte[]> CONTENT_CACHE = new ConcurrentHashMap<>();
    /** 索引に無いと確定したキー。全走査の再実行を防ぐ。 */
    private static final java.util.Set<String> MISSING_CACHE = ConcurrentHashMap.newKeySet();
    private static final Map<String, net.minecraft.resources.ResourceLocation> TEXTURE_CACHE = new ConcurrentHashMap<>();

    private record AssetRef(Path container, String entryName) {
    }

    /** 資産索引のエントリ (本家 findFile 相当の資産検索結果)。 */
    public record PackEntry(String entryName, java.nio.file.Path container) {
    }

    /** findPackEntries 用のエントリ名マッチャ。 */
    public interface PackEntryMatcher {
        boolean match(String entryName);
    }

    /**
     * 本家 NGTFileLoader.findFile の資産索引版: NGTFileLoader が索引済みの
     * 全パック資産 (zip / jar / ディレクトリ) から、エントリ名が条件に合うものを集める。
     * (ModelPackLoadThread.loadModelFromConfig がこの経路で Model*.json を集める)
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

    /** findPackEntries で得たエントリの内容を読む。 */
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

    /** スクリプト用: ResourceLocation (mccompat/実物) からパックアセットのストリームを開く。 */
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
            // サフィックス一致 (パス表記ゆれ対策)。
            // (見つからない要求を毎回走査すると、スクリプトが欠落アセットを繰り返し要求したとき
            // 索引サイズ×要求回数の走査になり描画が止まる)。
            // ★ファイル名だけの一致は取らない (本家は完全パスでしか引かない)。
            String suffix = "/" + key;
            for (Map.Entry<String, AssetRef> e : idx.entrySet()) {
                if (!e.getKey().startsWith("assets/") && e.getKey().endsWith(suffix)) {
                    ref = e.getValue();
                    break;
                }
            }
        }
        if (ref == null) {
            // mod 自身の同梱アセット (assets/minecraft/scripts/... 等)。
            // 索引はワールドの mods/ や config/ の外部パックしか見ていないため、
            // 同梱のレール描画スクリプトなどはここまで来ないと見つからない
            // (開発環境では jar が mods/ に無いので索引にすら載らない)。
            byte[] bundled = findBundledAsset(key);
            if (bundled != null) {
                if (bundled.length < 4 * 1024 * 1024) {
                    CONTENT_CACHE.put(key, bundled);
                }
                return bundled;
            }
            // ★TypeScript のパックへの配慮。定義 JSON が "scripts/Foo.js" のままでも、
            // 同梱されているのが Foo.ts なら拾う。逆は起きない (.ts を書いた人は .ts を指す)。
            String ts = com.portofino.realtrainmodunofficial.script.TypeScriptTranspiler
                .toTypeScriptPath(key);
            if (ts != null) {
                byte[] alt = findAsset(ts);
                if (alt != null) {
                    return alt;
                }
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

    /** mod jar (= クラスパス) に同梱しているアセットを探す。 */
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

    /**
     * パックアセットをテキスト行として読む安定 API (単一引数・オーバーロード無し)。
     * スクリプトの自前 include (eval(append(NGTText.readText(getResource(path)))) ) は
     * 最終的にここへ来る。見つからなければ空リスト。
     */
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

    /** パック内画像を動的テクスチャとして登録し RL を返す (NGTUtilClient.bindTexture 用)。 */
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

    /**
     * zip を開く。UTF-8 で開けないエントリ名 (Windows 製の Shift_JIS パック) は SJIS で開き直す。
     * これをしないと SJIS パックが 1 つあるだけで "invalid CEN header" を出して索引から丸ごと漏れる。
     */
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
            NGTLog.debug("[NGTFileLoader] indexed " + map.size() + " pack assets");
        }
        return index;
    }

    /**
     * 本家 getModsDir: パックを探すディレクトリ一覧。
     * RTMU は mods/ に加えて config/realtrainmodunofficial/ 以下も見る。
     */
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

    /** 本家 getArchiveSuffix: 絶対パスに含まれるアーカイブ拡張子 (".zip"/".jar")。無ければ空。 */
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

    /** 本家 getArchivePath: "…/pack.zip/scripts/a.js" から "…/pack.zip" を切り出す。 */
    public static String getArchivePath(String absPath, String suffix) {
        int index = absPath.indexOf(suffix);
        return index < 0 ? absPath : absPath.substring(0, index + suffix.length());
    }

    /** 本家 getArchive: zip/jar を開く。encoding が空なら UTF-8。 */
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

    /** 本家 getStreamFromArchive: アーカイブ内の同名エントリを開く。 */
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
                // ZipFile は close するとストリームも閉じるので、内容を読み切って返す
                byte[] bytes = zip.getInputStream(ze).readAllBytes();
                zip.close();
                return new ByteArrayInputStream(bytes);
            }
        }
        zip.close();
        throw new java.io.FileNotFoundException("On get stream : " + file.getName());
    }

    /** 本家 getInputStreamFromFile: 素のファイルでもアーカイブ内でも開ける。 */
    public static InputStream getInputStreamFromFile(java.io.File file) throws IOException {
        String suffix = getArchiveSuffix(file.getAbsolutePath());
        if (!suffix.isEmpty() && !file.isFile()) {
            return getStreamFromArchive(file, suffix);
        }
        return Files.newInputStream(file.toPath());
    }

    /** 本家 readBytes。 */
    public static byte[] readBytes(java.io.File file) throws IOException {
        return Files.readAllBytes(file.toPath());
    }

    /**
     * 本家 findFile: 探索ディレクトリ以下から条件に合うファイルを集める。
     * matcher は match(File) を持つオブジェクト (スクリプトの関数でも可)。
     */
    public static List<java.io.File> findFile(Object matcher) {
        List<java.io.File> out = new ArrayList<>();
        for (java.io.File dir : getModsDir()) {
            findFileInDirectory(out, dir, matcher);
        }
        return out;
    }

    /** 本家 findFileInDirectory: 1 ディレクトリ以下を再帰的に探す。 */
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

    /** matcher.match(file) を呼ぶ。呼べない matcher は「全て一致」とみなす。 */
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

    /** All pack metadata, including archives with identical pack.json entry names. */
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
                    try(var zip=openZip(container)) {
                        var entries=zip.entries();
                        while(entries.hasMoreElements()) {
                            var entry=entries.nextElement();String name=entry.getName().replace('\\','/');
                            if(!entry.isDirectory()&&(name.equals("pack.json")||name.endsWith("/pack.json")))
                                try(var input=zip.getInputStream(entry)){var bytes=input.readNBytes(65537);if(bytes.length<=65536)result.add(bytes);}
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
            // FML 起動環境外 (テスト等)。-Drtmu.gameDir=... でゲームディレクトリを指定できる。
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
}
