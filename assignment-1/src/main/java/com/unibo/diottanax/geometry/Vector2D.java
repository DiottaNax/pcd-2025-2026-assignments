package com.unibo.diottanax.geometry;

/**
 * A 2D vector represented by its x and y coordinates.
 */
public record Vector2D(double x, double y) {

    /**
     * Returns a new vector that is the sum of this vector and the given vector.
     */
    public Vector2D sum(Vector2D v) {
        return new Vector2D(x + v.x, y + v.y);
    }

    /**
     * Returns the magnitude of this vector.
     */
    public double magnitude() {
        return Math.sqrt(x * x + y * y);
    }

    /**
     * Returns a normalized version of this vector.
     */
    public Vector2D getNormalized() {
        final double module = this.magnitude();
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
