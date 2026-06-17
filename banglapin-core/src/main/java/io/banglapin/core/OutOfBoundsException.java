package io.banglapin.core;

/**
 * Thrown when coordinates fall outside the BanglaPIN coverage area.
 */
public class OutOfBoundsException extends IllegalArgumentException {

    public OutOfBoundsException(double latitude, double longitude) {
        super(String.format(
                "Coordinates (%.6f, %.6f) are outside the BanglaPIN coverage area [%.2f-%.2f, %.2f-%.2f]",
                latitude, longitude,
                Constants.MIN_LAT, Constants.MAX_LAT,
                Constants.MIN_LNG, Constants.MAX_LNG));
    }
}
