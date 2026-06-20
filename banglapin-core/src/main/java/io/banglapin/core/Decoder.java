package io.banglapin.core;

/**
 * Decodes BanglaPIN codes back into geographic coordinates.
 */
final class Decoder {

    private Decoder() {}

    /**
     * Decode a BanglaPIN code to the center of its grid cell.
     */
    static LatLng decode(String code) {
        long index = parse(code);
        int latIdx = (int) (index / Constants.LNG_DIVISIONS);
        int lngIdx = (int) (index % Constants.LNG_DIVISIONS);

        double lat = Constants.MIN_LAT + (latIdx + 0.5) * Constants.LAT_RANGE / Constants.LAT_DIVISIONS;
        double lng = Constants.MIN_LNG + (lngIdx + 0.5) * Constants.LNG_RANGE / Constants.LNG_DIVISIONS;

        return new LatLng(lat, lng);
    }

    /**
     * Decode a BanglaPIN code to its grid cell bounding box.
     */
    static BoundingBox decodeBounds(String code) {
        long index = parse(code);
        int latIdx = (int) (index / Constants.LNG_DIVISIONS);
        int lngIdx = (int) (index % Constants.LNG_DIVISIONS);

        double latStep = Constants.LAT_RANGE / Constants.LAT_DIVISIONS;
        double lngStep = Constants.LNG_RANGE / Constants.LNG_DIVISIONS;

        double southLat = Constants.MIN_LAT + latIdx * latStep;
        double northLat = southLat + latStep;
        double westLng = Constants.MIN_LNG + lngIdx * lngStep;
        double eastLng = westLng + lngStep;

        return new BoundingBox(southLat, westLng, northLat, eastLng);
    }

    /**
     * Parse and normalize a BanglaPIN code string to its linear index.
     *
     * @throws ValidationException if the code is malformed or out of range
     */
    static long parse(String code) {
        String raw = normalize(code);

        if (raw.length() != Constants.CODE_LENGTH) {
            throw new ValidationException(
                    "BanglaPIN code must have " + Constants.CODE_LENGTH
                            + " encoding characters, got " + raw.length());
        }

        long index = 0;
        for (int i = 0; i < raw.length(); i++) {
            index = index * 32 + CharSet.decode(raw.charAt(i));
        }

        if (index > Constants.MAX_INDEX) {
            throw new ValidationException("BanglaPIN code is out of valid range");
        }

        return index;
    }

    /**
     * Normalize a code: strip prefix, dashes, spaces, and uppercase.
     */
    static String normalize(String code) {
        if (code == null || code.isBlank()) {
            throw new ValidationException("BanglaPIN code cannot be null or empty");
        }

        String raw = code.strip();

        // Strip "BD-" or "BD" prefix (case-insensitive)
        if (raw.length() >= 3 && raw.charAt(2) == '-'
                && (raw.charAt(0) == 'B' || raw.charAt(0) == 'b')
                && (raw.charAt(1) == 'D' || raw.charAt(1) == 'd')) {
            raw = raw.substring(3);
        } else if (raw.length() >= 2
                && (raw.charAt(0) == 'B' || raw.charAt(0) == 'b')
                && (raw.charAt(1) == 'D' || raw.charAt(1) == 'd')
                && raw.length() > 2 && !CharSet.isValid(raw.charAt(2))) {
            raw = raw.substring(2);
        }

        // Remove dashes and spaces
        raw = raw.replace("-", "").replace(" ", "");

        return raw;
    }
}
