package com.unibo.diottanax.utils;

import java.io.*;
import java.net.URI;
import java.net.URL;

/**
 * A flexible logging utility for console and file output.
 * <p>
 * Supports severity-specific logging with optional ANSI colors in the console.
 * Provides both static convenience methods and instance-based logging to any
 * {@link OutputStream}, {@link File}, {@link URI}, or {@link URL}.
 * </p>
 * <p>
 * Supported severities: INFO, WARNING, ERROR, HINT, DEBUG.
 * </p>
 * <p>
 * Colors are automatically disabled when writing to files.
 * </p>
 *
 * @author Diottanax
 * @version 0.1
 */
public class Logger {

    /**
     * Default static logger instance writing to console with colors enabled.
     */
    public static final Logger DEFAULT = new Logger();
    // ANSI color codes for console output
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m"; // ERROR
    private static final String BLUE = "\u001B[34m"; // INFO
    private static final String YELLOW = "\u001B[33m"; // WARNING
    private static final String MAGENTA = "\u001B[35m"; // HINT
    private static final String CYAN = "\u001B[36m"; // DEBUG
    // Internal writer used for logging
    private final PrintWriter writer;

    // Flag indicating whether ANSI colors are enabled
    private final boolean colorEnabled;

    // ===== Constructors =====

    /**
     * Creates a Logger instance that writes to {@link System#out} with colors
     * enabled.
     */
    public Logger() {
        this(System.out, true);
    }

    /**
     * Creates a Logger instance writing to the specified OutputStream.
     *
     * @param out          the OutputStream to write log messages to
     * @param enableColors true to enable ANSI colors, false to disable
     */
    public Logger(OutputStream out, boolean enableColors) {
        this.writer = new PrintWriter(out, true);
        this.colorEnabled = enableColors;
    }

    /**
     * Creates a Logger instance writing to the specified File.
     * <p>
     * Colors are automatically disabled for file output.
     * </p>
     *
     * @param file the File to write log messages to
     * @throws FileNotFoundException if the file cannot be created or opened
     */
    public Logger(File file) throws FileNotFoundException {
        this.writer = new PrintWriter(new FileOutputStream(file, true), true);
        this.colorEnabled = false;
    }

    /**
     * Creates a Logger instance writing to a file specified by a filename.
     * <p>
     * Colors are automatically disabled.
     * </p>
     *
     * @param filename the name of the file to write log messages to
     * @throws FileNotFoundException if the file cannot be created or opened
     */
    public Logger(String filename) throws FileNotFoundException {
        this(new File(filename));
    }

    /**
     * Creates a Logger instance writing to a file represented by a {@link URI}.
     * <p>
     * The URI should point to a file (file://).
     * Colors are disabled for file output.
     * </p>
     *
     * @param uri the URI of the file to write log messages to
     * @throws IOException if the file cannot be opened
     */
    public Logger(URI uri) throws IOException {
        this(new File(uri));
    }

    /**
     * Creates a Logger instance writing to a file represented by a {@link URL}.
     * <p>
     * Only local file URLs are supported. Colors are disabled.
     * </p>
     *
     * @param url the URL of the file to write log messages to
     * @throws IOException if the file cannot be opened
     */
    public Logger(URL url) throws IOException {
        this(new File(url.getPath()));
    }

    // ===== Internal helper =====

    /**
     * Logs an INFO message using the default static logger.
     *
     * @param message the message to log
     */
    public static void info(String message) {
        DEFAULT.logInfo(message);
    }

    // ===== Base log method =====

    /**
     * Logs a WARNING message using the default static logger.
     *
     * @param message the message to log
     */
    public static void warning(String message) {
        DEFAULT.logWarning(message);
    }

    // ===== Severity-specific log methods =====

    /**
     * Logs an ERROR message using the default static logger.
     *
     * @param message the message to log
     */
    public static void error(String message) {
        DEFAULT.logError(message);
    }

    /**
     * Logs a HINT message using the default static logger.
     *
     * @param message the message to log
     */
    public static void hint(String message) {
        DEFAULT.logHint(message);
    }

    /**
     * Logs a DEBUG message using the default static logger.
     *
     * @param message the message to log
     */
    public static void debug(String message) {
        DEFAULT.logDebug(message);
    }

    /**
     * Logs a plain message using the default static logger.
     *
     * @param message the message to log
     */
    public static void print(String message) {
        DEFAULT.log(message);
    }

    /**
     * Wraps a message with the specified ANSI color if colors are enabled.
     *
     * @param color ANSI color code
     * @param msg   the message to color
     * @return colored message if enabled, otherwise the original message
     */
    private String color(String color, String msg) {
        return colorEnabled ? color + msg + RESET : msg;
    }

    // ===== Static convenience methods using DEFAULT logger =====

    /**
     * Logs a plain message without any severity prefix or color.
     *
     * @param message the message to log
     */
    public void log(String message) {
        writer.println(message);
    }

    /**
     * Logs a message with severity ERROR.
     * Adds the prefix "[ERROR]" and applies red color if enabled.
     *
     * @param message the message to log
     */
    public void logError(String message) {
        writer.println(color(RED, "[ERROR] " + message));
    }

    /**
     * Logs a message with severity INFO.
     * Adds the prefix "[INFO]" and applies blue color if enabled.
     *
     * @param message the message to log
     */
    public void logInfo(String message) {
        writer.println(color(BLUE, "[INFO] " + message));
    }

    /**
     * Logs a message with severity WARNING.
     * Adds the prefix "[WARNING]" and applies yellow color if enabled.
     *
     * @param message the message to log
     */
    public void logWarning(String message) {
        writer.println(color(YELLOW, "[WARNING] " + message));
    }

    /**
     * Logs a message with severity HINT.
     * Adds the prefix "[HINT]" and applies magenta color if enabled.
     *
     * @param message the message to log
     */
    public void logHint(String message) {
        writer.println(color(MAGENTA, "[HINT] " + message));
    }

    /**
     * Logs a message with severity DEBUG.
     * Adds the prefix "[DEBUG]" and applies cyan color if enabled.
     *
     * @param message the message to log
     */
    public void logDebug(String message) {
        writer.println(color(CYAN, "[DEBUG] " + message));
    }
}
