package com.unibo.diottanax.geometry;

public record Rectangle(double width, double height, Point2D center) {

    private double halfWidth() {
        return width / 2;
    }

    private double halfHeight() {
        return height / 2;
    }

    public Point2D getTopLeft() {
        return new Point2D(center.x() - halfWidth(), center.y() - halfHeight());
    }

    public Point2D getBottomRight() {
        return new Point2D(center.x() + halfWidth(), center.y() + halfHeight());
    }

    public Point2D getBottomLeft() {
        return new Point2D(center.x() - halfWidth(), center.y() + halfHeight());
    }

    public Point2D getTopRight() {
        return new Point2D(center.x() + halfWidth(), center.y() - halfHeight());
    }

    public boolean contains(Circle circle) {
        Point2D circleCenter = circle.center();
        double radius = circle.radius();
        Point2D topLeft = getTopLeft();
        Point2D bottomRight = getBottomRight();
        return (Precision.compare(circleCenter.x() - radius, topLeft.x()) >= 0
                && (Precision.compare(circleCenter.x() + radius, bottomRight.x()) <= 0))
                && Precision.compare(circleCenter.y() - radius, topLeft.y()) >= 0
                && Precision.compare(circleCenter.y() + radius, bottomRight.y()) <= 0;
    }
}
