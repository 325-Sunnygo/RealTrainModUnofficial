package jp.kaiz.kaizpatch.fixrtm.caching;

import jp.kaiz.kaizpatch.fixrtm.UtilsKt;
import jp.ngt.ngtlib.io.NGTLog;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** SHA-1 を名前にして置いておく。元が変わると捨てる */
public final class FileCache<T> {
    private final File baseDir, digestFile;
    private final String digest;
    private final ExecutorService executor;
    private final BiConsumer<OutputStream, T> serialize;
    private final Function<InputStream, T> deserialize;
    private final boolean twoCharDir, discarded;
    private final Set<String> writing = ConcurrentHashMap.newKeySet();
    private final Object[] locks = new Object[64];

    public FileCache(File baseDir, String baseDigest, ExecutorService executor, BiConsumer<OutputStream, T> serialize,
                     Function<InputStream, T> deserialize) {
        this(baseDir, baseDigest, executor, serialize, deserialize, true);
    }

    public FileCache(File baseDir, String baseDigest, ExecutorService executor, BiConsumer<OutputStream, T> serialize,
                     Function<InputStream, T> deserialize, boolean withTwoCharDir) {
        this.baseDir = baseDir;
        this.digestFile = new File(baseDir, "base-digest");
        this.digest = baseDigest;
        this.executor = executor;
        this.serialize = serialize;
        this.deserialize = deserialize;
        this.twoCharDir = withTwoCharDir;
        java.util.Arrays.setAll(this.locks, i -> new Object());
        try {
            this.discarded = this.digestFile.exists() && !Files.readString(this.digestFile.toPath()).equals(baseDigest);
            if (this.discarded) {
                deleteRecursively(baseDir);
                this.prepareBase();
            }
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    static void deleteRecursively(File directory) throws IOException {
        try (var files = Files.walk(directory.toPath())) {
            for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
        }
    }

    private void prepareBase() throws IOException {
        if (!this.digestFile.exists()) {
            this.baseDir.mkdirs();
            Files.writeString(this.digestFile.toPath(), this.digest);
        }
    }

    public boolean getCacheDiscarded() {
        return this.discarded;
    }

    /** 無い時、書いている時は null */
    public T getCachedValue(String sha1) {
        synchronized (this.lock(check(sha1))) {
            File file = this.getCachedFile(sha1);
            if (this.writing.contains(sha1) || !file.exists()) {
                return null;
            }
            try (InputStream stream = new BufferedInputStream(Files.newInputStream(file.toPath()))) {
                return this.deserialize.apply(stream);
            } catch (IOException | UncheckedIOException broken) {
                file.delete();
                return null;
            }
        }
    }

    public void putCachedValue(String sha1, T value) {
        check(sha1);
        this.executor.submit(() -> this.write(sha1, value));
    }

    public void putCachedValueSync(String sha1, T value) {
        this.write(check(sha1), value);
    }

    public void discordCachedValue(String sha1) {
        synchronized (this.lock(check(sha1))) {
            this.getCachedFile(sha1).delete();
        }
    }

    public File getCachedFile(String sha1) {
        String name = check(sha1).toLowerCase(Locale.ROOT);
        return new File(this.twoCharDir ? new File(this.baseDir, name.substring(0, 2)) : this.baseDir, name);
    }

    private void write(String sha1, T value) {
        synchronized (this.lock(sha1)) {
            File temp = null;
            this.writing.add(sha1);
            try {
                this.prepareBase();
                File file = UtilsKt.mkParent(this.getCachedFile(sha1));
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                this.serialize.accept(bytes, value);
                temp = File.createTempFile(file.getName(), ".tmp", file.getParentFile());
                Files.write(temp.toPath(), bytes.toByteArray());
                replace(temp.toPath(), file.toPath());
            } catch (IOException | RuntimeException failure) {
                if (temp != null) temp.delete();
                NGTLog.debug("[FileCache] Can't write " + sha1 + " : " + failure);
            } finally {
                this.writing.remove(sha1);
            }
        }
    }

    private static void replace(Path temp, Path file) throws IOException {
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException unsupported) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private Object lock(String sha1) {
        return this.locks[(sha1.hashCode() & Integer.MAX_VALUE) % this.locks.length];
    }

    private static String check(String sha1) {
        if (!sha1.matches("[0-9a-fA-F]{40}")) {
            throw new IllegalArgumentException("invalid sha hash");
        }
        return sha1;
    }
}
