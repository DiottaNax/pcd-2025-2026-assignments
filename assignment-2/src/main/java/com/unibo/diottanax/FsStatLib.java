package com.unibo.diottanax;

import com.unibo.diottanax.domain.FsReport;
import com.unibo.diottanax.vt.VirtualThreadsFsStatLib;

import java.util.concurrent.Future;

/**
 * Asynchronous library for computing file-size distribution statistics on a directory tree.
 *
 * @param <R> the asynchronous handle representing the {@link FsReport} to be produced
 */
public interface FsStatLib<R> {

    static FsStatLib<Future<FsReport>> virtualThreads() {
        return new VirtualThreadsFsStatLib();
    }

    /**
     * Asynchronously inspects {@code directory} (recursively including all subdirectories)
     * and computes an {@link FsReport} describing total file count and file-size distribution.
     *
     * @param directory   the root directory {@code D} to traverse
     * @param maxFileSize the upper bound {@code MaxFS} (in bytes) of the banded range {@code [0, MaxFS]}
     * @param numBands    the number of size bands {@code NB} partitioning {@code [0, MaxFS]}
     * @return an asynchronous result producing the computed {@link FsReport}
     */
    R getFSReport(String directory, long maxFileSize, int numBands);
}
