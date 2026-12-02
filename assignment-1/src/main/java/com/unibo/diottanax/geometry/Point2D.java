package com.unibo.diottanax.geometry;

public record Point2D(double x, double y) {

    /**
     * Returns the origin point (0, 0).
     */
    public static Point2D origin() {
        return new Point2D(0.0, 0.0);
    }

    /**
     * Returns a new point that is the sum of this point and the given vector.
     *
     * @param v the vector to add to this point
     * @return a new Point2D moved by the vector v
     */
    public Point2D sum(final Vector2D v) {
        return new Point2D(x + v.x(), y + v.y());
    }

    /**
     * Returns a vector representing the distance from this point to another point.
     *
     * @param p the other point
     * @return a Vector2D representing the distance from this point to point p
     */
    public Vector2D distance(final Point2D p) {
        return new Vector2D(x - p.x(), y - p.y());
    }

    @Override
    public String toString() {
        final var numberFormat = java.text.NumberFormat.getNumberInstance();
        numberFormat.setMaximumFractionDigits(2);
        return "P2D(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ")";
    }
}

