package com.unibo.diottanax.core.input;

import com.unibo.diottanax.geometry.Vector2D;
import com.unibo.diottanax.utils.Logger;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import static java.lang.Thread.State.NEW;

/**
 * Simple {@link BotAgent} implementation that periodically kicks the bot's ball in random directions.
 */
public final class RandomBotAgent implements BotAgent {
    private static final double DEFAULT_IMPULSE_MAGNITUDE = 350.0;
    private static final long DEFAULT_MIN_DELAY_MILLIS = 200L;
    private static final long DEFAULT_MAX_DELAY_MILLIS = 1200L;

    private final CommandListener listener;
    private final double impulseMagnitude;
    private final long minDelayMillis;
    private final long maxDelayMillis;
    private volatile boolean stopped;
    private Thread botThread;

    public RandomBotAgent(final CommandListener listener) {
        this(listener, DEFAULT_IMPULSE_MAGNITUDE, DEFAULT_MIN_DELAY_MILLIS, DEFAULT_MAX_DELAY_MILLIS);
    }

    public RandomBotAgent(
            final CommandListener listener,
            final double impulseMagnitude,
            final long minDelayMillis,
            final long maxDelayMillis
    ) {
        this.listener = Objects.requireNonNull(listener, "listener must not be null");
        if (impulseMagnitude <= 0) {
            throw new IllegalArgumentException("impulseMagnitude must be strictly positive");
        }
        if (minDelayMillis < 0 || maxDelayMillis < minDelayMillis) {
            throw new IllegalArgumentException("Invalid delay range");
        }
        this.impulseMagnitude = impulseMagnitude;
        this.minDelayMillis = minDelayMillis;
        this.maxDelayMillis = maxDelayMillis;
        this.botThread = createBotThread();
    }

    private Thread createBotThread() {
        return new Thread(this::runLoop, "bot-agent");
    }

    @Override
    public synchronized void start() {
        if (this.botThread.isAlive()) {
            return;
        }
        if (!this.botThread.getState().equals(NEW)) {
            this.botThread = createBotThread();
        }
        this.stopped = false;
        this.botThread.start();
    }

    @Override
    public synchronized void stop() {
        this.stopped = true;
        this.botThread.interrupt();
    }

    private void runLoop() {
        while (!this.stopped) {
            this.sleepABit();
            if (this.stopped) {
                break;
            }
            this.kickBall();
        }
    }

    private void kickBall() {
        final var random = ThreadLocalRandom.current();
        final double angle = random.nextDouble(0.0, 2.0 * Math.PI);
        final var impulse = new Vector2D(Math.cos(angle), Math.sin(angle)).mul(this.impulseMagnitude);
        this.listener.notifyCommand(KickCommand.fromBot(impulse));
    }

    private void sleepABit() {
        final var random = ThreadLocalRandom.current();
        final long delay = this.minDelayMillis == this.maxDelayMillis
                ? this.minDelayMillis
                : random.nextLong(this.minDelayMillis, this.maxDelayMillis + 1);
        try {
            Thread.sleep(delay);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            Logger.info("Bot agent thread interrupted while sleeping, stopping the agent");
        }
    }
}
