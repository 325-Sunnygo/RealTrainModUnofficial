package jp.kaiz.kaizpatch.fixrtm.modelpack;

import java.io.File;
import java.util.Set;

/** パック 1 つ。location は今のでも旧いのでもよい */
public interface FIXModelPack {
    String getSha1Hash();

    File getFile();

    Set<String> getDomains();

    boolean hasFile(Object location);

    /** 無ければ null */
    FIXResource getFile(Object location);
}
