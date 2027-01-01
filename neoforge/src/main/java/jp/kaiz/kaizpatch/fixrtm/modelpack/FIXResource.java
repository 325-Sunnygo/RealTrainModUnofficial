package jp.kaiz.kaizpatch.fixrtm.modelpack;

import java.io.InputStream;

/** パックの中のファイル */
public record FIXResource(FIXModelPack pack, InputStream inputStream) {
    public FIXModelPack getPack() { return this.pack; }
    public InputStream getInputStream() { return this.inputStream; }
}
