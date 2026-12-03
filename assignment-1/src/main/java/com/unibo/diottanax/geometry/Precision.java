package com.unibo.diottanax.geometry;

public final class Precision {
    /**
     * The tolerance for comparing double values.
     */
    public static final double EPSILON = 1e-6;

    /**
     * Compares two double values with a tolerance defined by EPSILON.
     *
     * @param a the first double value
     * @param b the second double value
     * @return 0 if the values are considered equal, -1 if a < b, and 1 if a > b
     */
    public static int compare(double a, double b) {
        return Math.abs(a - b) < EPSILON ? 0 : (a < b ? -1 : 1);
    }

    /**
     * Checks if two double values are considered equal within the tolerance defined by EPSILON.
     *
     * @param a the first double value
     * @param b the second double value
     * @return true if the values are considered equal, false otherwise
     */
    public static boolean equals(double a, double b) {
        return Math.abs(a - b) < EPSILON;
    }

    /**
     * Checks if a double value is considered significant (not close to zero) within the tolerance defined by EPSILON.
     *
     * @param value the double value to check
     * @return true if the value is considered significant, false otherwise
     */
    public static boolean isSignificant(double value) {
        return Math.abs(value) >= EPSILON;
    }
}
