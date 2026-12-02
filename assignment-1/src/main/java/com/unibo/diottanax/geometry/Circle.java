package com.unibo.diottanax.geometry;

public record Circle(Point2D center, double radius) {

    public boolean contains(final Point2D point) {
        final var distance = center.sub(point).magnitude();
        return distance <= radius;
    }

    public boolean intersects(final Circle other) {
        final var distance = center.sub(other.center).magnitude();
        final var radiusSum = radius + other.radius;
        return distance * distance <= radiusSum * radiusSum;
    }
}
