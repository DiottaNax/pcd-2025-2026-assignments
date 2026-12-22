package com.unibo.diottanax.el;

import com.unibo.diottanax.FsStatLib;
import com.unibo.diottanax.domain.FsReport;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

/**
 * Event-loop implementation of {@link FsStatLib}.
 */
public class EventLoopFsStatLib implements FsStatLib<Future<FsReport>> {
    private final Vertx vertx;

    public EventLoopFsStatLib() {
        this.vertx = Vertx.vertx();
    }

    @Override
    public Future<FsReport> getFSReport(String directory, long maxFileSize, int numBands) {
        final Promise<FsReport> reportPromise = Promise.promise();
        final var verticle = new FsVerticle(directory, maxFileSize, numBands, reportPromise);
        vertx.deployVerticle(verticle)
                .onFailure(reportPromise::tryFail)
                .onSuccess(deploymentId -> reportPromise.future().onComplete(ar -> vertx.undeploy(deploymentId)));
        return reportPromise.future();
    }

    /**
     * Closes the internal Vertx instance
     */
    public void dispose() {
        vertx.close();
    }
}
