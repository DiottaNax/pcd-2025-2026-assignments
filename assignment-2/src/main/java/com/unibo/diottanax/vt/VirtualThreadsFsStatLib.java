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
import java.util.Optional;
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
        return subdirectoryReports.stream()
                .map(this::awaitReport)
                .flatMap(Optional::stream)
                .reduce(localReport, FsReport::merge);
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
        return entries.stream()
                .filter(BasicFileAttributes::isRegularFile)
                .map(BasicFileAttributes::size)
                .reduce(FsReport.empty(maxFileSize, numBands), FsReport::withFile, FsReport::merge);
    }

    private List<Path> collectSubdirectories(final List<Pair<Path, BasicFileAttributes>> entries) {
        return entries.stream()
                .filter(pair -> pair.b().isDirectory())
                .map(Pair::a)
                .toList();
    }

    private Optional<FsReport> awaitReport(final Future<FsReport> futureReport) {
        try {
            return Optional.of(futureReport.get());
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (final ExecutionException e) {
            System.err.println("[WARNING] Error while processing subdirectory: " + e);
            return Optional.empty();
        }
    }
}
