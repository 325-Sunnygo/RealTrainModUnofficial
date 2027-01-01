package jp.ngt.ngtlib.io;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.File;
import java.util.Arrays;
import java.util.stream.Collectors;

/** OS のファイル選択。クライアントだけ */
final class FileDialogs {
    private static File folder;

    private FileDialogs() {
    }

    static synchronized File open(FileType... types) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            return remember(TinyFileDialogs.tinyfd_openFileDialog("Select File", start(), filters(stack, types), describe(types), false));
        }
    }

    static synchronized File save(FileType... types) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            File file = remember(TinyFileDialogs.tinyfd_saveFileDialog("Save File", start(), filters(stack, types), describe(types)));
            return file == null || file.getName().contains(".") || types.length == 0 ? file : new File(file.getPath() + "." + types[0].getExtension());
        }
    }

    private static String start() {
        return folder == null ? "" : folder.getPath() + File.separator;
    }

    private static PointerBuffer filters(MemoryStack stack, FileType... types) {
        PointerBuffer filters = stack.mallocPointer(types.length);
        for (FileType type : types) filters.put(stack.UTF8("*." + type.getExtension()));
        return filters.flip();
    }

    private static String describe(FileType... types) {
        return Arrays.stream(types).map(FileType::getDescription).collect(Collectors.joining(", "));
    }

    private static File remember(String path) {
        if (path == null) return null;
        File file = new File(path);
        folder = file.getParentFile();
        return file;
    }
}
