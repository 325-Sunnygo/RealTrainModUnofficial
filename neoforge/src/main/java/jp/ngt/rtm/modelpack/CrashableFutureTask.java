package jp.ngt.rtm.modelpack;

import jp.ngt.rtm.RTMCore;
import net.minecraft.CrashReport;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

/** 失敗したらクラッシュレポートにする */
public class CrashableFutureTask<T> extends FutureTask<T> {
    public CrashableFutureTask(Callable<T> callable) {
        super(callable);
    }

    @Override
    protected void setException(Throwable error) {
        super.setException(error);
        CrashReport report = CrashReport.forThrowable(error, "Loading RTM ModelPack");
        report.addCategory("Initialization");
        RTMCore.proxy.reportCrash(report);
    }
}
