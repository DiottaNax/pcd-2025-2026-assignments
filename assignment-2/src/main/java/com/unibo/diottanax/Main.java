package com.unibo.diottanax;

import com.unibo.diottanax.domain.FsReport;
import com.unibo.diottanax.el.EventLoopFsStatLib;
import com.unibo.diottanax.reactive.ReactiveFsStatLib;
import com.unibo.diottanax.utils.Stopwatch;
import com.unibo.diottanax.vt.VirtualThreadsFsStatLib;

import java.util.concurrent.ExecutionException;

public class Main {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        final var dir = "/home/diottanax/";
        final var nb = 5;
        final var maxFs = 1_000_000L;
        final var sw = new Stopwatch();
        final var evFslib = new EventLoopFsStatLib();
        sw.reset();
        final var fsReport = evFslib.getFSReport(dir, maxFs, nb);
        fsReport.andThen(ar -> logTime(sw))
                .map(FsReport::formatted)
                .map(r -> "Event loop -- " + r)
                .onSuccess(System.out::println)
                .onFailure(System.err::println)
                .toCompletionStage()
                .toCompletableFuture()
                .get();
        final var vtFslib = new VirtualThreadsFsStatLib();
        sw.reset();
        final var fsReport2 = vtFslib.getFSReport(dir, maxFs, nb).get();
        logTime(sw);
        System.out.println("Virtual threads -- " + fsReport2.formatted());
        evFslib.dispose();
        final var reactiveLib = new ReactiveFsStatLib();
        sw.reset();
        final var fsReport3 = reactiveLib.getFSReport(dir, maxFs, nb).toFuture().get();
        logTime(sw);
        System.out.println("Reactive -- " + fsReport3.formatted());
        evFslib.dispose();
    }

    private static void logTime(final Stopwatch sw) {
        System.out.println("===================================================================================");
        System.out.println("Elapsed time: " + sw.elapsedTime(java.util.concurrent.TimeUnit.MILLISECONDS) + " ms");
        System.out.println("===================================================================================");
    }
}
