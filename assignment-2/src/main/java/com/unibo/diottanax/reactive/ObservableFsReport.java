package com.unibo.diottanax.reactive;

import com.unibo.diottanax.domain.FsReport;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ObservableFsReport {

    private final int numBands;
    private final long maxFileSize;

    public ObservableFsReport(int numBands, long maxFileSize) {
        this.numBands = numBands;
        this.maxFileSize = maxFileSize;
    }

    public Observable<FsReport> createReport(final Path path) {
        return Observable.<PartialReport>create(emitter -> {
                    var report = FsReport.empty(maxFileSize, numBands);
                    final List<Path> subdirectories = new ArrayList<>();
                    if (emitter.isDisposed()) {
                        return;
                    }
                    try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
                        for (final Path entry : stream) {
                            if (emitter.isDisposed()) {
                                return;
                            }
                            final Optional<BasicFileAttributes> attrs = this.readAttributes(entry);
                            final boolean isRegularFile = attrs.map(BasicFileAttributes::isRegularFile)
                                    .orElse(false);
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
                    }
                    if (!emitter.isDisposed()) {
                        emitter.onNext(new PartialReport(report, subdirectories));
                        emitter.onComplete();
                    }
                })
                .subscribeOn(Schedulers.io())
                .flatMap(partialReport -> {
                    final var subdirs = partialReport.subdirectories();
                    final var observablePartial = Observable.just(partialReport.localReport());
                    if (subdirs.isEmpty()) {
                        return observablePartial;
                    }
                    return observablePartial.mergeWith(
                            Observable.fromIterable(subdirs).flatMap(this::createReport));
                });
    }

    public Observable<FsReport> createReport(final String directory) {
        final Path path = resolvePath(directory);
        return createReport(path);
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

    private Optional<BasicFileAttributes> readAttributes(final Path entry) {
        try {
            return Optional.of(Files.readAttributes(entry, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS));
        } catch (IOException ignored) {
            return Optional.empty();
        }
    }

    private record PartialReport(FsReport localReport, List<Path> subdirectories) {}
}
