package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.state.DataFormatter;

/** 設定と絵やモデルの組 (1.12.2) */
public abstract class ResourceSet<T> {
    public DataFormatter dataFormatter;
    /** JSON の印。NPM の照合に使う */
    public byte[] md5;

    public abstract T getConfig();

    public abstract T getDummyConfig();

    /** パックに無い物か */
    public abstract boolean isDummy();
}
