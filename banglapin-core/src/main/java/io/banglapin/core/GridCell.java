package io.banglapin.core;

/**
 * Full information about a BanglaPIN grid cell.
 */
public record GridCell(
        String code,
        LatLng center,
        BoundingBox bounds,
        double cellWidthMeters,
        double cellHeightMeters
) {}
