package io.banglapin.core;

/**
 * An immutable latitude/longitude coordinate pair.
 */
public record LatLng(double latitude, double longitude) {

    @Override
    public String toString() {
        return String.format("%.6f, %.6f", latitude, longitude);
    }
}
