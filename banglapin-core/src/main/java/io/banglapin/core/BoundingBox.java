package io.banglapin.core;

/**
 * An axis-aligned geographic bounding box defined by its SW and NE corners.
 */
public record BoundingBox(
        double southLat, double westLng,
        double northLat, double eastLng
) {

    public LatLng center() {
        return new LatLng(
                (southLat + northLat) / 2.0,
                (westLng + eastLng) / 2.0
        );
    }

    public double heightMeters() {
        return (northLat - southLat) * Constants.METERS_PER_DEG_LAT;
    }

    public double widthMeters() {
        double midLat = (southLat + northLat) / 2.0;
        double metersPerDegLng = Constants.METERS_PER_DEG_LAT * Math.cos(Math.toRadians(midLat));
        return (eastLng - westLng) * metersPerDegLng;
    }

    @Override
    public String toString() {
        return String.format("BoundingBox[SW=(%.6f, %.6f), NE=(%.6f, %.6f)]",
                southLat, westLng, northLat, eastLng);
    }
}
