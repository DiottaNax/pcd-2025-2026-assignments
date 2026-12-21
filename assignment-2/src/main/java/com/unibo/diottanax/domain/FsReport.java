package com.unibo.diottanax.domain;

import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.IntStream;

/**
 * Immutable report containing file-size distribution statistics for a directory tree
 *
 * @param maxFileSize upper bound {@code MaxFS} (in bytes) of the banded range (must be {@code > 0})
 * @param numBands    number of bands {@code NB} dividing {@code [0, maxFileSize]} (must be {@code > 0})
 * @param bandCounts  immutable list of length {@code numBands + 1} with file counts per band
 */
public record FsReport(long maxFileSize, int numBands, List<Long> bandCounts) {

    public FsReport {
        if (maxFileSize <= 0) {
            throw new IllegalArgumentException("maxFileSize must be > 0, got: " + maxFileSize);
        }
        if (numBands <= 0) {
            throw new IllegalArgumentException("numBands must be > 0, got: " + numBands);
        }
        Objects.requireNonNull(bandCounts, "bandCounts must not be null");
        if (bandCounts.size() != numBands + 1) {
            throw new IllegalArgumentException(
                    "bandCounts must have size numBands + 1 (" + (numBands + 1) + "), got: " + bandCounts.size());
        }
        bandCounts = List.copyOf(bandCounts);
    }

    /**
     * Returns an empty report.
     */
    public static FsReport empty(final long maxFileSize, final int numBands) {
        final int actualBands = numBands + 1;
        return new FsReport(maxFileSize, numBands, Collections.nCopies(actualBands, 0L));
    }

    /**
     * Returns a report containing a single file of the given size.
     */
    public static FsReport ofFile(final long maxFileSize, final int numBands, final long fileSize) {
        return empty(maxFileSize, numBands).withFile(fileSize);
    }

    /**
     * Computes the band index in {@code [0, numBands]} for a given file size.
     * Index {@code numBands} represents the overflow band ({@code fileSize > maxFileSize}).
     */
    public static int bandIndex(final long fileSize, final long maxFileSize, final int numBands) {
        if (fileSize > maxFileSize) {
            return numBands;
        }
        if (fileSize == maxFileSize) {
            return numBands - 1;
        }
        final int index = (int) (((double) fileSize * numBands) / maxFileSize);
        return Math.min(index, numBands - 1);
    }

    /**
     * Computes the band index for {@code fileSize} using this report's configuration.
     */
    public int bandIndex(final long fileSize) {
        return bandIndex(fileSize, maxFileSize, numBands);
    }

    /**
     * Returns a new {@code FsReport} including an additional file of size {@code fileSize}.
     */
    public FsReport withFile(final long fileSize) {
        int idx = bandIndex(fileSize);
        List<Long> updated = new ArrayList<>(bandCounts);
        updated.set(idx, updated.get(idx) + 1L);
        return new FsReport(maxFileSize, numBands, updated);
    }

    /**
     * Merges this report with {@code other}, returning a new {@code FsReport} with summed counts.
     * Both reports **must** share the same {@code maxFileSize} and {@code numBands}.
     */
    public FsReport merge(final FsReport other) {
        Objects.requireNonNull(other, "other report must not be null");
        if (this.maxFileSize != other.maxFileSize || this.numBands != other.numBands) {
            throw new IllegalArgumentException("Cannot merge incompatible reports: ("
                    + this.maxFileSize + ", " + this.numBands
                    + ") vs (" + other.maxFileSize + ", " + other.numBands + ")");
        }
        final List<Long> merged = IntStream.range(0, numBands + 1)
                .mapToObj(i -> this.bandCounts.get(i) + other.bandCounts.get(i))
                .sequential()
                .toList();
        return new FsReport(maxFileSize, numBands, merged);
    }

    /**
     * Returns the total number of files counted across all bands.
     */
    public long totalFiles() {
        return bandCounts.stream().mapToLong(Long::longValue).sum();
    }

    /**
     * Returns the number of files with size strictly greater than {@code maxFileSize}.
     */
    public long overflowCount() {
        return bandCounts.get(numBands);
    }

    /**
     * @return a multi-line representation of the report.
     */
    public String formatted() {
        StringBuilder sb = new StringBuilder();
        final var numberFormatter = NumberFormat.getIntegerInstance(Locale.ITALIAN);
        final var formattedTotalFiles = numberFormatter.format(totalFiles());
        sb.append("Total files: ").append(formattedTotalFiles).append('\n');
        final double bandWidth = (double) maxFileSize / numBands;
        numberFormatter.setRoundingMode(RoundingMode.HALF_DOWN);
        for (int i = 0; i < numBands; i++) {
            final long lowerBound = Math.round(i * bandWidth);
            final long upperbound = (i == numBands - 1) ? maxFileSize : Math.round((i + 1) * bandWidth);
            final String closing = (i == numBands - 1) ? "]" : ")";
            final String formattedLower = numberFormatter.format(lowerBound);
            final String formattedUpper = numberFormatter.format(upperbound);
            final String formattedBytes = numberFormatter.format(bandCounts.get(i));
            sb.append(String.format(
                    "\tBand %d [%s, %s%s bytes: %s%n", i, formattedLower, formattedUpper, closing, formattedBytes));
        }
        final String formattedOverflow = numberFormatter.format(overflowCount());
        final String formattedMax = numberFormatter.format(maxFileSize);
        sb.append(String.format("\tOverflow (> %s bytes): %s", formattedMax, formattedOverflow));
        return sb.toString();
    }
}
