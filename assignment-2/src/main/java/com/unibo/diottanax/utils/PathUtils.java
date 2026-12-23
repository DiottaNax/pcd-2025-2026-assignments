package com.unibo.diottanax.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Optional;

public class PathUtils {
    public static Path resolveDirectoryPath(final String directory) {
        final Path path = Path.of(directory);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Directory does not exist: " + directory);
        }
        if (!Files.isDirectory(path)) {
            throw new IllegalArgumentException(directory + " is not a directory");
        }
        return path;
    }

    public static Optional<BasicFileAttributes> readAttributes(final Path p) {
        try {
            return Optional.of(Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS));
        } catch (IOException ignored) {
            return Optional.empty();
        }
    }
}
