package com.unibo.diottanax.geometry;

/**
 * A 2D vector represented by its x and y coordinates.
 */
public record Vector2D(double x, double y) {

    /**
     * Returns the zero vector.
     */
    public static Vector2D zero() {
        return new Vector2D(0.0, 0.0);
    }

    /**
     * Returns a new vector that is the sum of this vector and the given vector.
     */
    public Vector2D sum(Vector2D v) {
        return new Vector2D(x + v.x, y + v.y);
    }

    /**
     * Returns the squared magnitude of this vector (avoids computing a square root).
     */
    public double magnitudeSquared() {
        return x * x + y * y;
    }

    /**
     * Returns the magnitude of this vector.
     */
    public double magnitude() {
        return Math.sqrt(magnitudeSquared());
    }

    /**
     * Returns the dot product of this vector and the given vector.
     */
    public double dot(final Vector2D v) {
        return x * v.x + y * v.y;
    }

    /**
     * Returns a normalized version of this vector, or the zero vector if its magnitude is zero.
     */
    public Vector2D getNormalized() {
        final double module = this.magnitude();
        if (Precision.equals(module, 0.0)) {
            return new Vector2D(0.0, 0.0);
        }
        return new Vector2D(x / module, y / module);
    }

    /**
     * Returns a new vector that is the result of multiplying this vector by a scalar.
     */
    public Vector2D mul(final double fact) {
        return new Vector2D(x * fact, y * fact);
    }

    /**
     * Returns a new vector with the x-coordinate swapped.
     */
    public Vector2D getWithSwappedX() {
        return new Vector2D(-x, y);
    }

    /**
     * Returns a new vector with the y-coordinate swapped.
     */
    public Vector2D getWithSwappedY() {
        return new Vector2D(x, -y);
    }

    @Override
    public String toString() {
        final var numberFormat = java.text.NumberFormat.getNumberInstance();
        numberFormat.setMaximumFractionDigits(2);
        return "V2D(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ")";
    }
}
