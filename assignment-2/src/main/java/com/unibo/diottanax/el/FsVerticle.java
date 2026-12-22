package com.unibo.diottanax.el;

import com.unibo.diottanax.domain.FsReport;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.VerticleBase;
import io.vertx.core.file.FileProps;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

class FsVerticle extends VerticleBase {
    private final String path;
    private final long maxFileSize;
    private final int numBands;
    private final Promise<FsReport> reportPromise;

    public FsVerticle(
            final String directory, final long maxFileSize, final int numBands, final Promise<FsReport> reportPromise) {
        this.path = directory;
        this.maxFileSize = maxFileSize;
        this.numBands = numBands;
        this.reportPromise = reportPromise;
    }

    @Override
    public Future<?> start() throws Exception {
        vertx.fileSystem()
                .lprops(path)
                .map(props -> new FilePropsWithName(path, props))
                .compose(this::visitDirectory)
                .onComplete(reportPromise);
        return Future.succeededFuture();
    }

    private Future<FsReport> visitDirectory(final FilePropsWithName dir) {
        if (!dir.props().isDirectory()) {
            throw new IllegalArgumentException(path + " is not a directory");
        }
        return visitDirectory(dir.name());
    }

    private Future<FsReport> visitDirectory(final String dir) {
        final var canonicalPath = Path.of(dir).toAbsolutePath().normalize();
        return vertx.fileSystem()
                .readDir(dir)
                .map(entries -> entries.stream()
                        .distinct()
                        .filter(e -> Path.of(e).getParent().normalize().equals(canonicalPath)) // do not follow links!
                        .toList())
                .otherwise(List.of())
                .compose(this::zipWithProps)
                .compose(this::processEntries);
    }

    private Future<FsReport> processEntries(final List<FilePropsWithName> entries) {
        final FsReport filesReport = computeReportForFiles(
                collectFiles(entries).stream().map(FilePropsWithName::props).toList());
        final var subdirs = collectDirectories(entries);
        if (subdirs.isEmpty()) {
            return Future.succeededFuture(filesReport);
        }
        final var subdirFutures = subdirs.stream()
                .map(FilePropsWithName::name)
                .map(this::visitDirectory)
                .toList();
        return Future.all(subdirFutures).map(cf -> mergeReports(cf.list()).merge(filesReport));
    }

    private Future<List<FilePropsWithName>> zipWithProps(final List<String> fileNames) {
        if (fileNames.isEmpty()) {
            return Future.succeededFuture(List.of());
        }
        final var futures = fileNames.stream()
                .map(name -> vertx.fileSystem()
                        .lprops(name)
                        .map(props -> Optional.of(new FilePropsWithName(name, props)))
                        .otherwise(Optional.empty()))
                .toList();
        return Future.all(futures)
                .map(cf -> cf.<Optional<FilePropsWithName>>list().stream()
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .toList());
    }

    private List<FilePropsWithName> collectDirectories(final List<FilePropsWithName> entries) {
        return entries.stream().filter(it -> it.props().isDirectory()).toList();
    }

    private List<FilePropsWithName> collectFiles(final List<FilePropsWithName> entries) {
        return entries.stream().filter(it -> it.props().isRegularFile()).toList();
    }

    private FsReport computeReportForFiles(final List<FileProps> files) {
        return this.mergeReports(files.stream()
                .map(props -> FsReport.ofFile(maxFileSize, numBands, props.size()))
                .toList());
    }

    private FsReport mergeReports(final List<FsReport> reports) {
        var mergedReport = FsReport.empty(maxFileSize, numBands);
        for (final FsReport report : reports) {
            mergedReport = mergedReport.merge(report);
        }
        return mergedReport;
    }
}
