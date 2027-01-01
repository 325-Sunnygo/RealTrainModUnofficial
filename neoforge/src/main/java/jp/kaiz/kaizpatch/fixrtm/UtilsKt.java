package jp.kaiz.kaizpatch.fixrtm;

import jp.kaiz.kaizpatch.fixrtm.util.SortedFileTreeWalk;
import net.neoforged.fml.loading.FMLPaths;

import java.io.ByteArrayInputStream;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.io.UTFDataFormatException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/** fixRTM の道具 */
public final class UtilsKt {
    private static final Charset MS932 = Charset.forName("MS932");

    /** 使う時に作る */
    private static final class Common {
        static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors(),
            daemon(threadFactoryWithPrefix("fixrtm-common-executor", getThreadGroup())));
    }

    private static final class Models {
        static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(Math.max(Runtime.getRuntime().availableProcessors() / 2, 1),
            daemon(threadFactoryWithPrefix("kaizpatch-cached-model-async-loader", getThreadGroup())));
    }

    private UtilsKt() {
    }

    public static ThreadGroup getThreadGroup() {
        return Thread.currentThread().getThreadGroup();
    }

    public static ThreadFactory threadFactoryWithPrefix(String prefix, ThreadGroup group) {
        AtomicInteger number = new AtomicInteger(1);
        return task -> {
            Thread thread = new Thread(group, task, prefix + "-" + number.getAndIncrement(), 0);
            thread.setDaemon(false);
            thread.setPriority(Thread.NORM_PRIORITY);
            return thread;
        };
    }

    /** ゲームを閉じる時に残らない */
    private static ThreadFactory daemon(ThreadFactory factory) {
        return task -> {
            Thread thread = factory.newThread(task);
            thread.setDaemon(true);
            return thread;
        };
    }

    public static boolean isAllNotNull(List<?> list) {
        return list.stream().allMatch(value -> value != null);
    }

    public static boolean isAllNotNull(Object[] array) {
        return isAllNotNull(java.util.Arrays.asList(array));
    }

    public static File getMinecraftDir() { return FMLPaths.GAMEDIR.get().toFile(); }
    public static File getFixCacheDir() { return new File(getMinecraftDir(), "fixrtm-cache"); }
    public static Charset getMS932() { return MS932; }
    public static ExecutorService getFixRTMCommonExecutor() { return Common.EXECUTOR; }
    public static ExecutorService getCachedModelLoaderExecutor() { return Models.EXECUTOR; }

    /** 名前と中身を順に繋ぐ */
    public static SequenceInputStream directoryDigestBaseStream(File directory) {
        List<InputStream> streams = new ArrayList<>();
        for (File file : new SortedFileTreeWalk(directory)) {
            streams.add(new ByteArrayInputStream(directory.toPath().relativize(file.toPath()).toString().getBytes(StandardCharsets.UTF_8)));
            streams.add(new InputStream() {
                private InputStream opened;

                private InputStream open() throws IOException {
                    if (this.opened == null) this.opened = new FileInputStream(file);
                    return this.opened;
                }

                @Override public int read() throws IOException { return this.open().read(); }
                @Override public int read(byte[] bytes, int offset, int length) throws IOException { return this.open().read(bytes, offset, length); }
                @Override public void close() throws IOException { if (this.opened != null) this.opened.close(); }
            });
        }
        return new SequenceInputStream(Collections.enumeration(streams));
    }

    /** null は 0xFFFF */
    public static void writeUTFNullable(DataOutput output, String text) throws IOException {
        if (text == null) {
            output.writeShort(0xFFFF);
            return;
        }
        long length = text.chars().mapToLong(c -> c >= 1 && c <= 0x7F ? 1 : c <= 0x7FF ? 2 : 3).sum();
        if (length >= 0xFFFF) throw new UTFDataFormatException("encoded string too long: " + length + " bytes");
        output.writeUTF(text);
    }

    public static String readUTFNullable(DataInput input) throws IOException {
        int length = input.readUnsignedShort();
        if (length == 0xFFFF) return null;
        byte[] bytes = new byte[length + 2];
        bytes[0] = (byte) (length >> 8);
        bytes[1] = (byte) length;
        input.readFully(bytes, 2, length);
        return new java.io.DataInputStream(new ByteArrayInputStream(bytes)).readUTF();
    }

    public static File mkParent(File file) {
        file.getParentFile().mkdirs();
        return file;
    }

    /** 文字列の途中の改行だけ消す */
    public static String joinLinesForJsonReading(List<String> lines) {
        StringBuilder result = new StringBuilder();
        final int start = 0, key = 1, escape = 2, unicode = 3, string = 7;
        int state = start;
        boolean newLine = false;
        for (String line : lines) {
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                int previous = state;
                boolean word = c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '+' || c == '-' || c == '.';
                state = switch (state) {
                    case start -> word ? key : c == '"' ? string : start;
                    case key -> word ? key : start;
                    case string -> c == '\\' ? escape : c == '"' ? start : string;
                    case escape -> c == 'u' ? unicode : string;
                    default -> state + 1;
                };
                if (newLine && (previous == start || state == start)) result.append('\n');
                newLine = false;
                result.append(c);
            }
            newLine = true;
        }
        return result.toString();
    }
}
