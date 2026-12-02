package com.unibo.diottanax.geometry;

public record Point2D(double x, double y) {

    public Point2D sum(final Vector2D v) {
        return new Point2D(x + v.x(), y + v.y());
    }

    public Vector2D sub(final Point2D v) {
        return new Vector2D(x - v.x(), y - v.y());
    }

    @Override
    public String toString() {
        final var numberFormat = java.text.NumberFormat.getNumberInstance();
        numberFormat.setMaximumFractionDigits(2);
        return "P2D" + numberFormat.format(x) + ", " + numberFormat.format(y) + ")";
    }
}

