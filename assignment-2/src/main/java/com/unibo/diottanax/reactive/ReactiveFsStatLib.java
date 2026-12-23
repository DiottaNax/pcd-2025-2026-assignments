package com.unibo.diottanax.reactive;

import com.unibo.diottanax.FsStatLib;
import com.unibo.diottanax.domain.FsReport;
import io.reactivex.rxjava3.core.Single;

public class ReactiveFsStatLib implements FsStatLib<Single<FsReport>> {
    @Override
    public Single<FsReport> getFSReport(String directory, long maxFileSize, int numBands) {
        final var report = new ObservableFsReport(numBands, maxFileSize);
        return report.createReport(directory)
                .scan(FsReport.empty(maxFileSize, numBands), FsReport::merge)
                .lastOrError();
    }
}
