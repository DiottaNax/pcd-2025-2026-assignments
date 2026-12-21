package com.unibo.diottanax;

import com.unibo.diottanax.utils.Stopwatch;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        final String targetDir = args.length > 0 ? args[0] : "/home/diottanax";
        final var fsStatLib = FsStatLib.virtualThreads();
        final var sw = new Stopwatch();
        final var futureReport = fsStatLib.getFSReport(targetDir, 100_000_000, 5);
        final var report = futureReport.get();
        final var elapsed = sw.elapsedTime(TimeUnit.MILLISECONDS);
        System.out.println(report.formatted());
        System.out.println("Elapsed time: " + elapsed + " ms");
    }
}
