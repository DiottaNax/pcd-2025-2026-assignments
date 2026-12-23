package com.unibo.diottanax.vt;

import com.unibo.diottanax.FsStatLib;
import com.unibo.diottanax.domain.FsReport;
import com.unibo.diottanax.utils.Pair;
import com.unibo.diottanax.utils.PathUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.concurrent.*;

/**
 * Virtual-threads implementation of {@link FsStatLib}.
 */
public class VirtualThreadsFsStatLib implements FsStatLib<Future<FsReport>> {

    @Override
    public Future<FsReport> getFSReport(final String directory, final long maxFileSize, final int numBands) {
        final Path rootPath = PathUtils.resolveDirectoryPath(directory);
        final var task = new FutureTask<>(() -> {
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                return visitDirectory(rootPath, maxFileSize, numBands, executor);
            }
        });
        Thread.ofVirtual().start(task);
        return task;
    }

    private FsReport visitDirectory(
            final Path path, final long maxFileSize, final int numBands, final ExecutorService executor) {
        final var entries = readEntries(path);
        final var localReport = computeReport(entries.stream().map(Pair::b).toList(), maxFileSize, numBands);
        final var subdirectories = collectSubdirectories(entries);
        if (subdirectories.isEmpty()) {
            return localReport;
        }
        final var subdirectoryReports = subdirectories.stream()
                .map(subDir -> executor.submit(() -> visitDirectory(subDir, maxFileSize, numBands, executor)))
                .toList();
        return mergeReports(localReport, subdirectoryReports);
    }

    private List<Pair<Path, BasicFileAttributes>> readEntries(final Path directory) {
        try (final var fileStream = Files.list(directory)) {
            return fileStream
                    .flatMap(entry -> PathUtils.readAttributes(entry).map(attrs -> new Pair<>(entry, attrs)).stream())
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private FsReport computeReport(
            final List<BasicFileAttributes> entries, final long maxFileSize, final int numBands) {
        final var emptyReport = FsReport.empty(maxFileSize, numBands);
        return entries.stream()
                .filter(BasicFileAttributes::isRegularFile)
                .map(BasicFileAttributes::size)
                .reduce(emptyReport, FsReport::withFile, FsReport::merge);
    }

    private List<Path> collectSubdirectories(final List<Pair<Path, BasicFileAttributes>> entries) {
        return entries.stream()
                .filter(pair -> pair.b().isDirectory())
                .map(Pair::a)
                .toList();
    }

    private FsReport mergeReports(final FsReport baseReport, final List<Future<FsReport>> additionalReports) {
        FsReport mergedReport = baseReport;
        for (final Future<FsReport> futureReport : additionalReports) {
            try {
                mergedReport = mergedReport.merge(futureReport.get());
            } catch (final ExecutionException | InterruptedException e) {
                System.err.println("[WARNING] Error while processing subdirectory: "
                        + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
            }
        }
        return mergedReport;
    }
}
