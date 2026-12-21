package com.unibo.diottanax.vt;

import com.unibo.diottanax.FsStatLib;
import com.unibo.diottanax.domain.FsReport;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;

/**
 * Virtual-threads implementation of {@link FsStatLib}.
 *
 * <p>Each directory exploration runs in direct style on its own Virtual Thread:
 * the directory stream is scanned in a single pass using {@link LinkOption#NOFOLLOW_LINKS}
 * (preventing symlink cycles) and closed before awaiting child Virtual Threads.
 */
public class VirtualThreadsFsStatLib implements FsStatLib<Future<FsReport>> {

    @Override
    public Future<FsReport> getFSReport(final String directory, final long maxFileSize, final int numBands) {
        final Path rootPath = resolvePath(directory);
        final var task = new FutureTask<>(() -> {
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                return visitDirectory(rootPath, maxFileSize, numBands, executor);
            }
        });
        Thread.ofVirtual().start(task);
        return task;
    }

    private Path resolvePath(final String directory) {
        final Path path = Path.of(directory);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Directory does not exist: " + directory);
        }
        if (!Files.isDirectory(path)) {
            throw new IllegalArgumentException(directory + " is not a directory");
        }
        return path;
    }

    private FsReport visitDirectory(
            final Path path, final long maxFileSize, final int numBands, final ExecutorService executor)
            throws InterruptedException {
        var report = FsReport.empty(maxFileSize, numBands);
        final List<Path> subdirectories = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
            for (final Path entry : stream) {
                final Optional<BasicFileAttributes> attrs = readAttributes(entry);
                final boolean isRegularFile =
                        attrs.map(BasicFileAttributes::isRegularFile).orElse(false);
                final boolean isDirectory =
                        attrs.map(BasicFileAttributes::isDirectory).orElse(false);
                // Ignore strange files such as symlinks
                if (isRegularFile) {
                    report = report.withFile(attrs.get().size());
                } else if (isDirectory) {
                    subdirectories.add(entry);
                }
            }
        } catch (final IOException ignored) {
            // Unreadable directory, ignore and return
            return report;
        }
        if (subdirectories.isEmpty()) {
            return report;
        }
        final List<Future<FsReport>> subdirectoryReports = subdirectories.stream()
                .map(subDir -> executor.submit(() -> visitDirectory(subDir, maxFileSize, numBands, executor)))
                .toList();
        return mergeReports(report, subdirectoryReports);
    }

    private Optional<BasicFileAttributes> readAttributes(final Path entry) {
        try {
            return Optional.of(Files.readAttributes(entry, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS));
        } catch (IOException ignored) {
            return Optional.empty();
        }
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
